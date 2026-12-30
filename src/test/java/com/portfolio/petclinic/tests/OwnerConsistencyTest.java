package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.api.OwnerApi;
import com.portfolio.petclinic.db.OwnerDb;
import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.pages.OwnerAddPage;
import com.portfolio.petclinic.pages.OwnerDetailPage;
import com.portfolio.petclinic.pages.OwnerEditPage;
import com.portfolio.petclinic.pages.OwnerListPage;
import com.portfolio.petclinic.utils.TestDataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The headline of this project. UI versus API versus database: whatever happens to an owner
 * in one layer must look the same in the other two.
 */
@Feature("Consistency")
@Story("UI, API and database agree")
public class OwnerConsistencyTest extends BaseTest {

    private final OwnerApi ownerApi = new OwnerApi();
    private final OwnerDb ownerDb = new OwnerDb();
    private final List<String> usedLastNames = new ArrayList<>();

    /** An update can change the last name, so every name a test used is cleaned up. */
    @AfterMethod(alwaysRun = true)
    public void deleteTestOwners() {
        usedLastNames.forEach(ownerApi::deleteOwnersByLastName);
        usedLastNames.clear();
    }

    @Test
    public void ownerCreatedInUiIsIdenticalInApiAndDatabase() {
        Owner input = newTestOwner();

        OwnerDetailPage detailPage = new OwnerAddPage(driver).open()
                .addOwner(input)
                .openOwner(input.getLastName());

        assertAllLayersAgree(input, detailPage);
    }

    @Test
    public void ownerCreatedInApiIsIdenticalInUiAndDatabase() {
        Owner input = newTestOwner();

        int id = ownerApi.createOwner(input).getId();

        assertAllLayersAgree(input, OwnerDetailPage.open(driver, id));
    }

    @Test
    public void ownerDeletedInApiDisappearsFromUiAndDatabase() {
        Owner created = ownerApi.createOwner(newTestOwner());
        // Before: the owner is there. Without this check the test could pass for the wrong reason.
        assertThat(OwnerListPage.open(driver).hasOwner(created.getLastName()))
                .as("Owner in the UI list before the delete").isTrue();
        assertThat(ownerDb.findById(created.getId())).as("Database row before the delete").isPresent();

        ownerApi.deleteOwner(created.getId());

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(OwnerListPage.open(driver).hasOwner(created.getLastName()))
                    .as("Owner in the UI list after the delete").isFalse();
            softly.assertThat(ownerDb.findById(created.getId()))
                    .as("Database row after the delete").isEmpty();
        });
    }

    @Test
    public void ownerEditedInUiIsUpdatedInApiAndDatabase() {
        Owner original = newTestOwner();
        int id = ownerApi.createOwner(original).getId();
        Owner changed = withNewContactDetails(original);

        OwnerDetailPage detailPage = OwnerEditPage.open(driver, id).updateOwner(changed);

        assertThat(detailPage.getOwnerId()).as("Owner id after the update").isEqualTo(id);
        assertAllLayersAgree(changed, detailPage);
        assertThat(ownerDb.findByLastName(original.getLastName()))
                .as("Rows with this last name: an update must not add a second one").hasSize(1);
    }

    @Test
    public void ownerEditedInApiIsShownInUiAndDatabase() {
        Owner original = newTestOwner();
        int id = ownerApi.createOwner(original).getId();
        Owner changed = withNewContactDetails(original);

        ownerApi.updateOwner(id, changed);

        assertAllLayersAgree(changed, OwnerDetailPage.open(driver, id));
        assertThat(ownerDb.findByLastName(original.getLastName()))
                .as("Rows with this last name: an update must not add a second one").hasSize(1);
    }

    @Test
    public void ownerRenamedInUiIsIdenticalInApiAndDatabase() {
        Owner original = newTestOwner();
        Owner changed = newTestOwner();
        changed.setAddress("77 Updated Avenue");
        changed.setCity("Changetown");   // every test owner has the same city, so pick another one
        int id = ownerApi.createOwner(original).getId();

        OwnerDetailPage detailPage = OwnerDetailPage.open(driver, id).editOwner().updateOwner(changed);

        assertThat(detailPage.getOwnerId()).as("Owner id after the update").isEqualTo(id);
        assertAllLayersAgree(changed, detailPage);
        assertThat(ownerDb.findByLastName(original.getLastName()))
                .as("Database rows that still have the old last name").isEmpty();
    }

    @DataProvider
    public Object[][] specialNames() {
        String unique = TestDataFactory.randomLetters(8);
        return new Object[][]{
                {"José", "Muñoz" + unique},           // accents: is UTF-8 handled everywhere?
                {"Mary Ann", unique + " Jr."},        // spaces and a period
                {"D'Arcy", "O'Neil-" + unique},       // apostrophes: a classic for broken SQL
        };
    }

    /** The UI shows both names as one text, so that text is compared, not the separate names. */
    @Test(dataProvider = "specialNames")
    public void specialCharactersInNamesSurviveAllLayers(String firstName, String lastName) {
        Owner input = newTestOwner();
        input.setFirstName(firstName);
        input.setLastName(lastName);
        usedLastNames.add(lastName);

        OwnerDetailPage detailPage = new OwnerAddPage(driver).open().addOwner(input).openOwner(lastName);
        input.setId(detailPage.getOwnerId());

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(detailPage.getFullName()).as("UI vs input").isEqualTo(firstName + " " + lastName);
            compare(softly, "API vs input", ownerApi.getOwner(input.getId()), input);
            compare(softly, "Database vs input", ownerDb.findById(input.getId()).orElse(null), input);
        });
    }

    /** Makes a random owner and remembers its last name, so the clean-up can find it. */
    private Owner newTestOwner() {
        Owner owner = TestDataFactory.randomOwner();
        usedLastNames.add(owner.getLastName());
        return owner;
    }

    /** The same person with a new address, city and telephone number. */
    private Owner withNewContactDetails(Owner owner) {
        return new Owner(owner.getFirstName(), owner.getLastName(),
                "77 Updated Avenue", "Changetown", TestDataFactory.randomOwner().getTelephone());
    }

    /** Reads the owner shown on the detail page from the API and the database too, and compares all. */
    private void assertAllLayersAgree(Owner input, OwnerDetailPage detailPage) {
        int id = detailPage.getOwnerId();
        Owner inUi = detailPage.readOwner();
        inUi.setId(id);   // the page shows the id only in its address, not in the table
        Owner inApi = ownerApi.getOwner(id);
        Owner inDatabase = ownerDb.findById(id).orElse(null);   // null makes the checks below fail
        input.setId(id);  // the input has no id of its own; the app chose it

        // Soft assertions run every check before failing, so one run lists every mismatch.
        SoftAssertions.assertSoftly(softly -> {
            compare(softly, "UI vs input", inUi, input);
            compare(softly, "API vs input", inApi, input);
            compare(softly, "Database vs input", inDatabase, input);
            compare(softly, "UI vs API", inUi, inApi);
            compare(softly, "API vs Database", inApi, inDatabase);
            compare(softly, "UI vs Database", inUi, inDatabase);
        });
    }

    private void compare(SoftAssertions softly, String pair, Owner actual, Owner expected) {
        softly.assertThat(actual).as(pair).usingRecursiveComparison().isEqualTo(expected);
    }
}
