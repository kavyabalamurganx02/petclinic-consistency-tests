package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.api.OwnerApi;
import com.portfolio.petclinic.db.OwnerDb;
import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.models.Pet;
import com.portfolio.petclinic.models.Visit;
import com.portfolio.petclinic.pages.OwnerAddPage;
import com.portfolio.petclinic.pages.OwnerDetailPage;
import com.portfolio.petclinic.pages.OwnerEditPage;
import com.portfolio.petclinic.pages.OwnerListPage;
import com.portfolio.petclinic.pages.VisitAddPage;
import com.portfolio.petclinic.utils.Screenshots;
import com.portfolio.petclinic.utils.TestDataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The whole project in two short stories, easy to watch and to show.
 * Owner: add two, search for one, edit it, delete the other one, take a screenshot.
 * Pet: add a pet and a visit to the vet, show the appointment, take screenshots, delete the pet.
 * The other test classes check each of these steps in more depth.
 */
@Feature("Owner journey")
@Story("The demo: owners, pets and visits")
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
    public void ownerJourney() {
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

        // 5. Open the edited owner again and take the "after" picture. This story ends here.
        OwnerDetailPage finalPage = ownerList.openOwner(asha.getLastName());
        Owner inUi = finalPage.readOwner();
        System.out.println("After the edit:  " + inUi);
        finalPage.holdForViewer();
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

    @Test
    public void petAndVisitJourney() {
        Pet bruno = new Pet("Bruno", "2020-05-17", "dog");
        // The appointment is always today: LocalDate.now() gives the date of the run, like 2027-01-02.
        Visit checkUp = new Visit(LocalDate.now().toString(), "Yearly check-up");

        // 1. Add an owner on the screen and open her page.
        Owner meera = addOwnerNamed("Meera");
        OwnerDetailPage detailPage = OwnerListPage.open(driver).openOwner(meera.getLastName());
        int ownerId = detailPage.getOwnerId();

        // 2. Give her a dog, and give the dog a visit to the vet.
        detailPage = detailPage.openAddPet().addPet(bruno).openAddVisit().addVisit(checkUp);
        detailPage.holdForViewer();
        Screenshots.take(driver, "3-pet-and-visit");

        // 3. The screen, the API and the database must all show the same pet and the same visit.
        int petId = ownerApi.getPetIds(ownerId).get(0);
        assertThat(detailPage.readPets()).as("Pets in the UI").containsExactly(bruno);
        assertThat(ownerApi.getPets(ownerId)).as("Pets in the API").containsExactly(bruno);
        assertThat(ownerDb.findPets(ownerId)).as("Pets in the database").containsExactly(bruno);
        assertThat(detailPage.readVisits()).as("Visits in the UI").containsExactly(checkUp);
        assertThat(ownerApi.getVisits(ownerId)).as("Visits in the API").containsExactly(checkUp);
        assertThat(ownerDb.findVisitsOfPet(petId)).as("Visits in the database").containsExactly(checkUp);

        // 4. Show the whole appointment on one page: owner, pet, date and reason.
        VisitAddPage appointment = detailPage.openAppointment();
        assertThat(appointment.readVisit()).as("Appointment details in the UI").isEqualTo(checkUp);
        appointment.holdForViewer();
        appointment.holdForViewer();   // twice, so there is time to read everything
        Screenshots.take(driver, "4-appointment");
        detailPage = appointment.goBack();

        // 5. Delete the dog on the screen. Its visit must disappear too.
        detailPage.deletePet();
        detailPage.holdForViewer();
        assertThat(detailPage.readPets()).as("Pets in the UI after the delete").isEmpty();
        assertThat(ownerDb.findPets(ownerId)).as("Pets in the database after the delete").isEmpty();
        assertThat(ownerDb.findVisitsOfPet(petId)).as("Visits in the database after the delete").isEmpty();
    }

    private Owner addOwnerNamed(String firstName) {
        Owner owner = TestDataFactory.randomOwner();
        owner.setFirstName(firstName);
        owners.add(owner);   // remembered before saving, so the clean-up always finds it
        new OwnerAddPage(driver).open().addOwner(owner);
        return owner;
    }
}
