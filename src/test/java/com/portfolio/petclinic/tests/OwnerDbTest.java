package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.api.OwnerApi;
import com.portfolio.petclinic.db.OwnerDb;
import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.utils.TestDataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * API versus database: the API creates or deletes an owner, then plain SQL shows what the
 * database really holds. No browser is needed, so this class does not extend BaseTest.
 */
@Feature("Consistency")
@Story("API and database agree")
public class OwnerDbTest {

    private final OwnerApi ownerApi = new OwnerApi();
    private final OwnerDb ownerDb = new OwnerDb();
    private final List<String> usedLastNames = new ArrayList<>();

    /**
     * Removes whatever a test left behind. Cleaning up by last name is safe even when the
     * owner was never saved or was already deleted: then nothing is found and nothing happens.
     */
    @AfterMethod(alwaysRun = true)
    public void deleteTestOwners() {
        usedLastNames.forEach(ownerApi::deleteOwnersByLastName);
        usedLastNames.clear();
    }

    @Test
    public void databaseIsReachableAndHoldsTheSampleOwners() {
        // The app adds 10 sample owners when it starts.
        assertThat(ownerDb.countAll()).isGreaterThanOrEqualTo(10);
    }

    @Test
    public void ownerCreatedThroughApiIsStoredInTheDatabase() {
        Owner created = ownerApi.createOwner(newTestOwner());

        Owner inDatabase = ownerMustExistInDatabase(created.getId());

        assertThat(inDatabase).usingRecursiveComparison().isEqualTo(created);
    }

    @Test
    public void ownerDeletedThroughApiIsRemovedFromTheDatabase() {
        Owner created = ownerApi.createOwner(newTestOwner());
        ownerMustExistInDatabase(created.getId());                 // before: the row is there

        ownerApi.deleteOwner(created.getId());

        assertThat(ownerDb.findById(created.getId())).isEmpty();   // after: the row is gone
    }

    @Test
    public void ownerRejectedByTheApiIsNotWrittenToTheDatabase() {
        Owner owner = newTestOwner();
        owner.setTelephone("12345");   // the API accepts exactly 10 digits

        int status = ownerApi.createOwnerRaw(owner).statusCode();

        assertThat(status).isEqualTo(400);
        assertThat(ownerDb.findByLastName(owner.getLastName())).isEmpty();
    }

    /** Makes a random owner and remembers its last name, so the clean-up can find it. */
    private Owner newTestOwner() {
        Owner owner = TestDataFactory.randomOwner();
        usedLastNames.add(owner.getLastName());
        return owner;
    }

    /** Reads the owner's row with SQL. Fails with a clear message when the row is missing. */
    private Owner ownerMustExistInDatabase(int id) {
        return ownerDb.findById(id)
                .orElseThrow(() -> new AssertionError("The owners table has no row with id " + id));
    }
}