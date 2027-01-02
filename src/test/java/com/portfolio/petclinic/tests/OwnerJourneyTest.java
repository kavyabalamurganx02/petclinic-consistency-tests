package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.api.OwnerApi;
import com.portfolio.petclinic.db.OwnerDb;
import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.pages.OwnerAddPage;
import com.portfolio.petclinic.pages.OwnerDetailPage;
import com.portfolio.petclinic.pages.OwnerEditPage;
import com.portfolio.petclinic.pages.OwnerListPage;
import com.portfolio.petclinic.utils.Screenshots;
import com.portfolio.petclinic.utils.TestDataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The whole project in one test, easy to watch and to show: add two owners, search for one,
 * edit it, delete the other one, and take a screenshot of the edited owner's page.
 * The other test classes check each of these steps in more depth.
 */
@Feature("Owner journey")
@Story("Add, search, edit, delete, screenshot")
public class OwnerJourneyTest extends BaseTest {

    private final OwnerApi ownerApi = new OwnerApi();
    private final OwnerDb ownerDb = new OwnerDb();
    private final List<Owner> owners = new ArrayList<>();

    @AfterMethod(alwaysRun = true)
    public void deleteTestOwners() {
        owners.forEach(owner -> ownerApi.deleteOwnersByLastName(owner.getLastName()));
        owners.clear();
    }

    @Test
    public void addSearchEditDeleteAndScreenshot() {
        // 1. Add two owners on the screen.
        Owner asha = addOwnerNamed("Asha");
        Owner ben = addOwnerNamed("Ben");

        // 2. Search for Asha: only she may be left in the list.
        OwnerListPage searchResult = OwnerListPage.open(driver).search(asha.getLastName());
        assertThat(searchResult.waitForNamesStartingWith(asha.getLastName()))
                .as("Search result").containsExactly("Asha " + asha.getLastName());
        assertThat(searchResult.readOwnerRow(asha.getLastName())).as("Asha's row in the list")
                .usingRecursiveComparison().isEqualTo(asha);

        // 3. Open her page and take a "before" picture. Then edit everything except the last name.
        OwnerDetailPage detailPage = searchResult.openOwner(asha.getLastName());
        int id = detailPage.getOwnerId();
        System.out.println("Before the edit: " + detailPage.readOwner());
        detailPage.holdForViewer();
        Screenshots.take(driver, "1-before-edit");

        asha.setFirstName("Ashwini");
        asha.setAddress("25 Lake View Road");
        asha.setCity("Chennai");
        asha.setTelephone("9876543210");
        OwnerEditPage editPage = detailPage.editOwner();
        editPage.replaceField("firstName", asha.getFirstName());
        editPage.replaceField("address", asha.getAddress());
        editPage.replaceField("city", asha.getCity());
        editPage.replaceField("telephone", asha.getTelephone());
        editPage.holdForViewer();   // time to read the new values before they are saved
        editPage.save();

        // 4. Delete Ben. The app has no delete button for owners, so the API does it.
        assertThat(OwnerListPage.open(driver).hasOwner(ben.getLastName())).as("Ben before").isTrue();
        ownerApi.deleteOwnersByLastName(ben.getLastName());
        OwnerListPage ownerList = OwnerListPage.open(driver);
        ownerList.scrollToOwner(asha.getLastName());   // the edited owner is in the list, Ben is not
        ownerList.holdForViewer();
        assertThat(ownerList.hasOwner(ben.getLastName())).as("Ben in the UI after the delete").isFalse();
        assertThat(ownerDb.findByLastName(ben.getLastName())).as("Ben in the database").isEmpty();

        // 5. Open the edited owner again and take the "after" picture. The demo ends on this page.
        OwnerDetailPage editedPage = ownerList.openOwner(asha.getLastName());
        Owner inUi = editedPage.readOwner();
        System.out.println("After the edit:  " + inUi);
        editedPage.holdForViewer();
        Path screenshot = Screenshots.take(driver, "2-after-edit");
        assertThat(screenshot).as("Screenshot file").isNotEmptyFile();

        // The edit counts only if the screen, the API and the database all show the new values.
        assertThat(inUi).as("Edited owner in the UI")
                .usingRecursiveComparison().isEqualTo(asha);
        assertThat(ownerApi.getOwner(id)).as("Edited owner in the API")
                .usingRecursiveComparison().ignoringFields("id").isEqualTo(asha);
        assertThat(ownerDb.findById(id)).as("Edited owner in the database")
                .get().usingRecursiveComparison().ignoringFields("id").isEqualTo(asha);
    }

    private Owner addOwnerNamed(String firstName) {
        Owner owner = TestDataFactory.randomOwner();
        owner.setFirstName(firstName);
        owners.add(owner);   // remembered before saving, so the clean-up always finds it
        new OwnerAddPage(driver).open().addOwner(owner);
        return owner;
    }
}
