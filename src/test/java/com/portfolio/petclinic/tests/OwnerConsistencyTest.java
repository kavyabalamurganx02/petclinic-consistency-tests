package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.api.OwnerApi;
import com.portfolio.petclinic.db.OwnerDb;
import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.pages.OwnerAddPage;
import com.portfolio.petclinic.pages.OwnerDetailPage;
import com.portfolio.petclinic.utils.TestDataFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * UI versus API versus database: an owner created on the screen must have the same
 * values in all three layers.
 */
public class OwnerConsistencyTest extends BaseTest {

    private final OwnerApi ownerApi = new OwnerApi();
    private final OwnerDb ownerDb = new OwnerDb();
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
    public void ownerCreatedInUiIsTheSameInUiApiAndDatabase() {
        owner = TestDataFactory.randomOwner();

        OwnerDetailPage detailPage = new OwnerAddPage(driver).open()
                .addOwner(owner)
                .openOwner(owner.getLastName());
        Owner inUi = detailPage.readOwner();
        int id = detailPage.getOwnerId();
        inUi.setId(id);   // the page shows the id only in its address, not in the table

        // First make sure the UI shows what was typed; then the other layers must match the UI.
        assertThat(inUi).as("UI compared with the typed values")
                .usingRecursiveComparison().ignoringFields("id").isEqualTo(owner);
        assertThat(ownerApi.getOwner(id)).as("API compared with UI")
                .usingRecursiveComparison().isEqualTo(inUi);
        assertThat(ownerDb.findById(id)).as("Database row with id %d", id)
                .get().usingRecursiveComparison().isEqualTo(inUi);
    }
}
