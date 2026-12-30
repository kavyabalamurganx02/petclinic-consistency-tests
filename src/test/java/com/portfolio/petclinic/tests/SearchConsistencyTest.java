package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.api.OwnerApi;
import com.portfolio.petclinic.db.OwnerDb;
import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.pages.OwnerListPage;
import com.portfolio.petclinic.utils.TestDataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The same search in three places: the UI search box, the API and SQL must find the same owners.
 */
@Feature("Consistency")
@Story("Search finds the same owners everywhere")
public class SearchConsistencyTest extends BaseTest {

    private final OwnerApi ownerApi = new OwnerApi();
    private final OwnerDb ownerDb = new OwnerDb();
    private final List<String> usedLastNames = new ArrayList<>();

    @AfterMethod(alwaysRun = true)
    public void deleteTestOwners() {
        usedLastNames.forEach(ownerApi::deleteOwnersByLastName);
        usedLastNames.clear();
    }

    @Test
    public void searchByPrefixFindsTheSameOwnersInUiApiAndDatabase() {
        String prefix = "Find" + TestDataFactory.randomLetters(6);
        Owner first = createOwnerWithLastName(prefix + "one");
        Owner second = createOwnerWithLastName(prefix + "two");
        String[] expected = {fullName(first), fullName(second)};

        List<String> inUi = OwnerListPage.open(driver).search(prefix).waitForNamesStartingWith(prefix);

        // "InAnyOrder" because the API does not promise an order.
        assertThat(inUi).as("UI search").containsExactlyInAnyOrder(expected);
        assertThat(ownerApi.findByLastName(prefix)).as("API search")
                .extracting(this::fullName).containsExactlyInAnyOrder(expected);
        assertThat(ownerDb.findByLastNameStartingWith(prefix)).as("SQL search")
                .extracting(this::fullName).containsExactlyInAnyOrder(expected);
    }

    private Owner createOwnerWithLastName(String lastName) {
        Owner owner = TestDataFactory.randomOwner();
        owner.setLastName(lastName);
        usedLastNames.add(lastName);
        return ownerApi.createOwner(owner);
    }

    private String fullName(Owner owner) {
        return owner.getFirstName() + " " + owner.getLastName();
    }
}
