package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.api.OwnerApi;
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
 * API-only checks. No browser is needed, so this class does not extend BaseTest.
 */
@Feature("Owners in one layer")
@Story("API")
public class OwnerApiTest {

    private final OwnerApi ownerApi = new OwnerApi();
    private final List<Integer> createdOwnerIds = new ArrayList<>();

    /** Removes every owner the test created, so the database does not fill up with test data. */
    @AfterMethod(alwaysRun = true)
    public void deleteTestOwners() {
        createdOwnerIds.forEach(ownerApi::deleteOwner);
        createdOwnerIds.clear();
    }

    @Test
    public void createdOwnerComesBackWithAnId() {
        Owner owner = TestDataFactory.randomOwner();

        Owner created = ownerApi.createOwner(owner);
        createdOwnerIds.add(created.getId());

        assertThat(created.getId()).isPositive();
        assertThat(created).usingRecursiveComparison().ignoringFields("id").isEqualTo(owner);
    }

    @Test
    public void createdOwnerCanBeReadBackById() {
        Owner created = ownerApi.createOwner(TestDataFactory.randomOwner());
        createdOwnerIds.add(created.getId());

        Owner fetched = ownerApi.getOwner(created.getId());

        assertThat(fetched).usingRecursiveComparison().isEqualTo(created);
    }

    @Test
    public void createdOwnerCanBeFoundByLastName() {
        Owner created = ownerApi.createOwner(TestDataFactory.randomOwner());
        createdOwnerIds.add(created.getId());

        List<Owner> found = ownerApi.findByLastName(created.getLastName());

        assertThat(found).hasSize(1);
        assertThat(found.get(0)).usingRecursiveComparison().isEqualTo(created);
    }

    @Test
    public void deletedOwnerIsGone() {
        Owner created = ownerApi.createOwner(TestDataFactory.randomOwner());

        ownerApi.deleteOwner(created.getId());

        assertThat(ownerApi.getOwnerRaw(created.getId()).statusCode()).isEqualTo(404);
    }

    @Test
    public void updatingAnUnknownOwnerReturns404() {
        assertThat(ownerApi.updateOwnerRaw(999_999, TestDataFactory.randomOwner()).statusCode())
                .isEqualTo(404);
    }

    @Test
    public void invalidUpdateIsRejectedAndChangesNothing() {
        Owner created = ownerApi.createOwner(TestDataFactory.randomOwner());
        createdOwnerIds.add(created.getId());
        Owner invalid = TestDataFactory.randomOwner();
        invalid.setTelephone("12345");   // the API accepts exactly 10 digits

        int status = ownerApi.updateOwnerRaw(created.getId(), invalid).statusCode();

        assertThat(status).isEqualTo(400);
        assertThat(ownerApi.getOwner(created.getId())).usingRecursiveComparison().isEqualTo(created);
    }

    @Test
    public void unknownOwnerIdReturns404() {
        assertThat(ownerApi.getOwnerRaw(999_999).statusCode()).isEqualTo(404);
    }

    @Test
    public void ownerWithInvalidTelephoneIsRejectedAndNotSaved() {
        Owner owner = TestDataFactory.randomOwner();
        owner.setTelephone("12345");   // the API accepts exactly 10 digits

        int status = ownerApi.createOwnerRaw(owner).statusCode();

        assertThat(status).isEqualTo(400);
        assertThat(ownerApi.findByLastName(owner.getLastName())).isEmpty();
    }
}