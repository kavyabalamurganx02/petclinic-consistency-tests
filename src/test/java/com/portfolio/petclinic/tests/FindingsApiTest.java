package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.api.OwnerApi;
import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.models.Pet;
import com.portfolio.petclinic.utils.TestDataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Characterization tests for docs/FINDINGS.md: they describe what the API does TODAY, not what
 * it should do. If one turns red, the app has changed and the finding must be looked at again.
 */
@Feature("Findings")
@Story("API and its documentation")
public class FindingsApiTest {

    private final OwnerApi ownerApi = new OwnerApi();
    private Owner owner;

    @AfterMethod(alwaysRun = true)
    public void deleteTestOwner() {
        if (owner != null) {
            ownerApi.deleteOwnersByLastName(owner.getLastName());
            owner = null;
        }
    }

    @Test(groups = "findings")
    public void f1SearchWithoutMatchAnswers404() {
        String unknownName = TestDataFactory.randomOwner().getLastName();

        assertThat(ownerApi.findByLastNameRaw(unknownName).statusCode()).isEqualTo(404);
    }

    @Test(groups = "findings")
    public void f2DocsDoNotListThe404OfTheSearch() {
        assertThat(ownerApi.getDocumentedStatusCodes("/api/owners", "get"))
                .contains("200").doesNotContain("404");
    }

    @Test(groups = "findings")
    public void f3SearchIsCaseSensitive() {
        owner = TestDataFactory.randomOwner();
        ownerApi.createOwner(owner);

        assertThat(ownerApi.findByLastName(owner.getLastName())).as("Same case").hasSize(1);
        assertThat(ownerApi.findByLastName(owner.getLastName().toLowerCase())).as("Lower case").isEmpty();
    }

    @Test(groups = "findings")
    public void f4UnderscoreAndPercentAreWildcards() {
        owner = TestDataFactory.randomOwner();
        ownerApi.createOwner(owner);

        // No last name can contain _ or %, so a literal search would find nobody.
        assertThat(ownerApi.findByLastName("_")).extracting(Owner::getLastName)
                .contains(owner.getLastName(), "Franklin");
        assertThat(ownerApi.findByLastName("%")).extracting(Owner::getLastName)
                .contains(owner.getLastName(), "Franklin");
    }

    @Test(groups = "findings")
    public void f7DocsListTheWrongSuccessCodeForUpdateAndDelete() {
        owner = TestDataFactory.randomOwner();
        int id = ownerApi.createOwner(owner).getId();
        ownerApi.updateOwner(id, owner);   // fails if the answer is not 204
        ownerApi.deleteOwner(id);          // fails if the answer is not 204

        assertThat(ownerApi.getDocumentedStatusCodes("/api/owners/{ownerId}", "put"))
                .contains("200").doesNotContain("204");
        assertThat(ownerApi.getDocumentedStatusCodes("/api/owners/{ownerId}", "delete"))
                .contains("200").doesNotContain("204");
    }

    @Test(groups = "findings")
    public void f9DeletingAnOwnerWithAPetAnswers404AlthoughTheOwnerExists() {
        owner = TestDataFactory.randomOwner();
        int id = ownerApi.createOwner(owner).getId();
        ownerApi.addPet(id, new Pet("Bruno", "2020-05-17", "dog"));

        assertThat(ownerApi.deleteOwnerRaw(id).statusCode()).as("Answer to the delete").isEqualTo(404);
        assertThat(ownerApi.getOwnerRaw(id).statusCode()).as("The owner is still there").isEqualTo(200);
    }
}
