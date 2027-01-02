package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.api.OwnerApi;
import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.pages.OwnerAddPage;
import com.portfolio.petclinic.pages.OwnerDetailPage;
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
 * UI-only checks: create an owner on the screen and see what the screen shows afterwards.
 */
@Feature("Owners in one layer")
@Story("UI")
public class OwnerUiTest extends BaseTest {

    private final OwnerApi ownerApi = new OwnerApi();
    private final List<String> usedLastNames = new ArrayList<>();

    /** The UI creates the owners, so the API is used to remove them again afterwards. */
    @AfterMethod(alwaysRun = true)
    public void deleteTestOwners() {
        usedLastNames.forEach(ownerApi::deleteOwnersByLastName);
        usedLastNames.clear();
    }

    @Test
    public void newOwnerAppearsInOwnerList() {
        Owner owner = TestDataFactory.randomOwner();
        usedLastNames.add(owner.getLastName());

        OwnerListPage ownerList = new OwnerAddPage(driver).open().addOwner(owner);
        Owner shownInList = ownerList.readOwnerRow(owner.getLastName());

        assertThat(shownInList).usingRecursiveComparison().isEqualTo(owner);
    }

    /** Five of the people PetClinic starts with: first name, last name, address, city, telephone. */
    @DataProvider
    public Object[][] fivePeople() {
        return new Object[][]{
                {"George", "Franklin", "110 W. Liberty St.", "Madison", "6085551023"},
                {"Betty", "Davis", "638 Cardinal Ave.", "Sun Prairie", "6085551749"},
                {"Eduardo", "Rodriquez", "2693 Commerce St.", "McFarland", "6085558763"},
                {"Harold", "Davis", "563 Friendly St.", "Windsor", "6085553198"},
                {"Peter", "McTavish", "2387 S. Fair Way", "Madison", "6085552765"},
        };
    }

    /** Runs once per person, each time in a fresh browser. */
    @Test(dataProvider = "fivePeople")
    public void eachPersonCanBeAddedInTheUi(
            String firstName, String lastName, String address, String city, String telephone) {
        Owner owner = personWithUniqueLastName(firstName, lastName, address, city, telephone);

        OwnerListPage ownerList = new OwnerAddPage(driver).open().addOwner(owner);

        assertThat(ownerList.readOwnerRow(owner.getLastName())).usingRecursiveComparison().isEqualTo(owner);
    }

    /** Adds all five in one browser window. The last page is the list that shows them together. */
    @Test
    public void allFivePeopleAreVisibleInTheListTogether() {
        List<Owner> people = new ArrayList<>();
        for (Object[] row : fivePeople()) {
            Owner person = personWithUniqueLastName((String) row[0], (String) row[1],
                    (String) row[2], (String) row[3], (String) row[4]);
            new OwnerAddPage(driver).open().addOwner(person);
            people.add(person);
        }

        OwnerListPage ownerList = OwnerListPage.open(driver);
        ownerList.scrollToOwner(people.get(people.size() - 1).getLastName());   // new owners are at the end

        SoftAssertions.assertSoftly(softly -> {
            for (Owner person : people) {
                softly.assertThat(ownerList.hasOwner(person.getLastName()))
                        .as(person.getFirstName() + " " + person.getLastName() + " is in the list").isTrue();
            }
        });
    }

    @Test
    public void ownerDetailPageShowsTheSavedValues() {
        Owner owner = TestDataFactory.randomOwner();
        usedLastNames.add(owner.getLastName());

        OwnerDetailPage detailPage = new OwnerAddPage(driver).open()
                .addOwner(owner)
                .openOwner(owner.getLastName());

        assertThat(detailPage.readOwner()).usingRecursiveComparison().isEqualTo(owner);
        assertThat(detailPage.getOwnerId()).isPositive();
    }

    /**
     * The clean-up deletes by last name. The random ending makes sure that it removes only
     * this test's owners and never the app's own sample owners.
     */
    private Owner personWithUniqueLastName(
            String firstName, String lastName, String address, String city, String telephone) {
        String uniqueLastName = lastName + "-" + TestDataFactory.randomLetters(6);
        usedLastNames.add(uniqueLastName);
        return new Owner(firstName, uniqueLastName, address, city, telephone);
    }
}
