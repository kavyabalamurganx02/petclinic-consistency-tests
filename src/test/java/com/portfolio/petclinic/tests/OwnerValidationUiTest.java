package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.api.OwnerApi;
import com.portfolio.petclinic.db.OwnerDb;
import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.pages.OwnerAddPage;
import com.portfolio.petclinic.pages.OwnerEditPage;
import com.portfolio.petclinic.pages.OwnerFormPage;
import com.portfolio.petclinic.utils.FieldCase;
import com.portfolio.petclinic.utils.TestDataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static com.portfolio.petclinic.utils.TestDataFactory.randomDigits;
import static com.portfolio.petclinic.utils.TestDataFactory.randomLetters;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * UI validation of the owner forms: wrong input shows the right message, blocks saving
 * and never reaches the database.
 */
@Feature("Validation")
@Story("UI form rules")
public class OwnerValidationUiTest extends BaseTest {

    private static final String LETTERS_ONLY =
            " may only contain letters, optionally separated by spaces, hyphens or apostrophes";

    private final OwnerApi ownerApi = new OwnerApi();
    private final OwnerDb ownerDb = new OwnerDb();
    private Owner owner;

    /** Most tests here store nothing; this also cleans up if the app wrongly saves an owner. */
    @AfterMethod(alwaysRun = true)
    public void deleteTestOwner() {
        if (owner != null) {
            ownerApi.deleteOwnersByLastName(owner.getLastName());
            owner = null;
        }
    }

    @DataProvider
    public Object[] emptyFields() {
        return new Object[]{
                new FieldCase("firstName", "", "First name is required", "empty"),
                new FieldCase("lastName", "", "Last name is required", "empty"),
                new FieldCase("address", "", "Address is required", "empty"),
                new FieldCase("city", "", "City is required", "empty"),
                new FieldCase("telephone", "", "Phone number is required", "empty"),
        };
    }

    /** Too long values are missing here on purpose: the form cuts them off, see FindingsUiTest. */
    @DataProvider
    public Object[] invalidValues() {
        return new Object[]{
                new FieldCase("firstName", "J0hn", "First name" + LETTERS_ONLY, "digit inside"),
                new FieldCase("firstName", "   ", "First name" + LETTERS_ONLY, "only spaces"),
                new FieldCase("firstName", "Ann Bea Cat Dee", "First name" + LETTERS_ONLY, "4 parts"),
                new FieldCase("firstName", "John.", "First name" + LETTERS_ONLY, "period at the end"),
                new FieldCase("lastName", "Sm1th", "Last name" + LETTERS_ONLY, "digit inside"),
                new FieldCase("address", "   ", "Address is required", "only spaces"),
                new FieldCase("city", "   ", "City is required", "only spaces"),
                new FieldCase("telephone", randomDigits(9),
                        "Phone number must be exactly 10 digits", "one digit too short"),
                new FieldCase("telephone", "12345abcde", "Phone number only accepts digits", "letters"),
        };
    }

    @Test
    public void untouchedEmptyFormCannotBeSaved() {
        assertThat(new OwnerAddPage(driver).open().isSubmitEnabled())
                .as("Add Owner button enabled").isFalse();
    }

    @Test(dataProvider = "emptyFields")
    public void emptyFieldBlocksSaving(FieldCase row) {
        OwnerAddPage page = openValidAddForm(row.field());

        page.emptyField(row.field());

        assertBlocked(page, row);
        assertThat(ownerDb.findByLastName(owner.getLastName())).as("Database rows").isEmpty();
    }

    @Test(dataProvider = "invalidValues")
    public void invalidValueBlocksSaving(FieldCase row) {
        OwnerAddPage page = openValidAddForm(row.field());

        page.replaceField(row.field(), row.value());

        assertBlocked(page, row);
        assertThat(ownerDb.findByLastName(owner.getLastName())).as("Database rows").isEmpty();
        assertThat(ownerDb.findByLastName(row.value())).as("Database rows with the wrong value").isEmpty();
    }

    @Test
    public void longestAllowedValuesAreAccepted() {
        owner = new Owner(randomLetters(30), randomLetters(30), randomLetters(255),
                randomLetters(80), randomDigits(10));
        OwnerAddPage page = new OwnerAddPage(driver).open();

        page.addOwner(owner);

        assertThat(ownerDb.findByLastName(owner.getLastName())).as("Database rows")
                .singleElement().usingRecursiveComparison().ignoringFields("id").isEqualTo(owner);
    }

    @Test
    public void correctingTheValueAllowsSavingAgain() {
        OwnerAddPage page = openValidAddForm("telephone");
        page.replaceField("telephone", "12345");
        String tooShort = "Phone number must be exactly 10 digits";
        assertThat(page.errorOf("telephone", tooShort)).isEqualTo(tooShort);
        assertThat(page.isSubmitEnabled()).as("Submit button enabled").isFalse();

        page.replaceField("telephone", "1234567890");

        page.waitUntilAccepted("telephone");   // fails if the message or the block stays
    }

    /** The edit form has its own page template, so it is checked separately, once per field. */
    @Test(dataProvider = "emptyFields")
    public void emptyFieldBlocksUpdating(FieldCase row) {
        owner = TestDataFactory.randomOwner();
        Owner saved = ownerApi.createOwner(owner);
        OwnerEditPage page = OwnerEditPage.open(driver, saved.getId());

        page.emptyField(row.field());

        assertBlocked(page, row);
        assertThat(ownerDb.findById(saved.getId())).as("Database row must be unchanged")
                .get().usingRecursiveComparison().isEqualTo(saved);
    }

    /** Starts from a form the app accepts, so only the one field changed later can block it. */
    private OwnerAddPage openValidAddForm(String fieldId) {
        owner = TestDataFactory.randomOwner();
        OwnerAddPage page = new OwnerAddPage(driver).open();
        page.fillForm(owner);
        page.waitUntilAccepted(fieldId);
        return page;
    }

    private void assertBlocked(OwnerFormPage page, FieldCase row) {
        assertThat(page.errorOf(row.field(), row.expected()))
                .as("Message under " + row.field()).isEqualTo(row.expected());
        assertThat(page.isSubmitEnabled()).as("Submit button enabled").isFalse();
        page.pressEnterIn(row.field());
        // Still on the form with the same message: Enter did not submit it either.
        assertThat(page.errorOf(row.field(), row.expected()))
                .as("Message after pressing Enter").isEqualTo(row.expected());
    }
}
