package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.api.OwnerApi;
import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.pages.OwnerAddPage;
import com.portfolio.petclinic.pages.OwnerDetailPage;
import com.portfolio.petclinic.pages.OwnerListPage;
import com.portfolio.petclinic.utils.TestDataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * UI-only checks: create an owner on the screen and see what the screen shows afterwards.
 */
@Feature("Owners in one layer")
@Story("UI")
public class OwnerUiTest extends BaseTest {

    private final OwnerApi ownerApi = new OwnerApi();
    private Owner owner;

    /** The UI creates the owner, so the API is used to remove it again afterwards. */
    @AfterMethod(alwaysRun = true)
    public void deleteTestOwner() {
        if (owner != null) {
            ownerApi.deleteOwnersByLastName(owner.getLastName());
            owner = null;
        }
    }

    @Test
    public void newOwnerAppearsInOwnerList() {
        owner = TestDataFactory.randomOwner();

        OwnerListPage ownerList = new OwnerAddPage(driver).open().addOwner(owner);
        Owner shownInList = ownerList.readOwnerRow(owner.getLastName());

        assertThat(shownInList).usingRecursiveComparison().isEqualTo(owner);
    }

    /** The 10 people PetClinic starts with: first name, last name, address, city, telephone. */
    @DataProvider
    public Object[][] tenPeople() {
        return new Object[][]{
                {"George", "Franklin", "110 W. Liberty St.", "Madison", "6085551023"},
                {"Betty", "Davis", "638 Cardinal Ave.", "Sun Prairie", "6085551749"},
                {"Eduardo", "Rodriquez", "2693 Commerce St.", "McFarland", "6085558763"},
                {"Harold", "Davis", "563 Friendly St.", "Windsor", "6085553198"},
                {"Peter", "McTavish", "2387 S. Fair Way", "Madison", "6085552765"},
                {"Jean", "Coleman", "105 N. Lake St.", "Monona", "6085552654"},
                {"Jeff", "Black", "1450 Oak Blvd.", "Monona", "6085555387"},
                {"Maria", "Escobito", "345 Maple St.", "Madison", "6085557683"},
                {"David", "Schroeder", "2749 Blackhawk Trail", "Madison", "6085559435"},
                {"Carlos", "Estaban", "2335 Independence La.", "Waunakee", "6085555487"},
        };
    }

    /** Runs once per person, each time in a fresh browser. */
    @Test(dataProvider = "tenPeople")
    public void eachPersonCanBeAddedInTheUi(
            String firstName, String lastName, String address, String city, String telephone) {
        // The clean-up deletes by last name. The random ending makes sure that it removes
        // only this test's owner and never the app's own sample owner.
        String uniqueLastName = lastName + "-" + TestDataFactory.randomLetters(6);
        owner = new Owner(firstName, uniqueLastName, address, city, telephone);

        OwnerListPage ownerList = new OwnerAddPage(driver).open().addOwner(owner);

        assertThat(ownerList.readOwnerRow(uniqueLastName)).usingRecursiveComparison().isEqualTo(owner);
    }

    @Test
    public void ownerDetailPageShowsTheSavedValues() {
        owner = TestDataFactory.randomOwner();

        OwnerDetailPage detailPage = new OwnerAddPage(driver).open()
                .addOwner(owner)
                .openOwner(owner.getLastName());

        assertThat(detailPage.readOwner()).usingRecursiveComparison().isEqualTo(owner);
        assertThat(detailPage.getOwnerId()).isPositive();
    }
}