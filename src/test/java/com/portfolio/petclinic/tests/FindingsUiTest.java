package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.api.OwnerApi;
import com.portfolio.petclinic.db.OwnerDb;
import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.models.Pet;
import com.portfolio.petclinic.pages.OwnerAddPage;
import com.portfolio.petclinic.pages.OwnerDetailPage;
import com.portfolio.petclinic.pages.OwnerListPage;
import com.portfolio.petclinic.pages.PetAddPage;
import com.portfolio.petclinic.utils.TestDataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Characterization tests for docs/FINDINGS.md: they describe what the UI does TODAY, not what
 * it should do. If one turns red, the app has changed and the finding must be looked at again.
 */
@Feature("Findings")
@Story("UI")
public class FindingsUiTest extends BaseTest {

    private final OwnerApi ownerApi = new OwnerApi();
    private final OwnerDb ownerDb = new OwnerDb();
    private Owner owner;

    @AfterMethod(alwaysRun = true)
    public void deleteTestOwner() {
        if (owner != null) {
            ownerApi.deleteOwnersByLastName(owner.getLastName());
            owner = null;
        }
    }

    @Test(groups = "findings")
    public void f5SearchTextAfterAnAmpersandIsLost() {
        owner = TestDataFactory.randomOwner();
        ownerApi.createOwner(owner);
        String searchText = owner.getLastName() + "&other";

        List<String> inUi = OwnerListPage.open(driver).search(searchText)
                .waitForNamesStartingWith(owner.getLastName());

        assertThat(inUi).as("UI searches only for the part before &").hasSize(1);
        assertThat(ownerApi.findByLastName(searchText)).as("API with the full, encoded text").isEmpty();
    }

    @Test(groups = "findings")
    public void f6TooLongPhoneNumberIsCutOffAndSavedWithoutWarning() {
        owner = TestDataFactory.randomOwner();
        String elevenDigits = "12345678901";
        owner.setTelephone(elevenDigits);
        OwnerAddPage page = new OwnerAddPage(driver).open();
        page.fillForm(owner);

        assertThat(page.valueOf("telephone")).as("Text left in the field").isEqualTo("1234567890");

        page.addOwner(owner);   // types the same values again and saves

        assertThat(ownerDb.findByLastName(owner.getLastName())).as("Database rows")
                .extracting(Owner::getTelephone).containsExactly("1234567890");
    }

    @Test(groups = "findings")
    public void f8SearchForPercentShowsNoOwnersInsteadOfAnError() {
        OwnerListPage ownerList = OwnerListPage.open(driver).search("%");

        assertThat(ownerList.getNoOwnersMessage()).contains("No owners with LastName starting with");
    }

    @Test(groups = "findings")
    public void f10PetFormAcceptsANameTheApiRejects() {
        owner = TestDataFactory.randomOwner();
        int id = ownerApi.createOwner(owner).getId();
        PetAddPage page = OwnerDetailPage.open(driver, id).openAddPet();

        page.submit(new Pet("Bruno2", "2020-05-17", "dog"));   // the API allows only letters

        assertThat(page.getServerError()).as("Message for the user").contains("400", "[object Object]");
        assertThat(ownerDb.findPets(id)).as("Pets in the database").isEmpty();
    }
}
