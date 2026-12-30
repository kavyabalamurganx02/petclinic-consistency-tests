package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.api.OwnerApi;
import com.portfolio.petclinic.db.OwnerDb;
import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.pages.OwnerAddPage;
import com.portfolio.petclinic.pages.OwnerDetailPage;
import com.portfolio.petclinic.utils.TestDataFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * UI versus API versus database: an owner created or changed on the screen must have
 * the same values in all three layers.
 */
public class OwnerConsistencyTest extends BaseTest {

    private final OwnerApi ownerApi = new OwnerApi();
    private final OwnerDb ownerDb = new OwnerDb();
    private final List<String> usedLastNames = new ArrayList<>();

    /**
     * The UI creates the owner, so the API is used to remove it again afterwards.
     * An update can change the last name, so both the old and the new one are cleaned up.
     */
    @AfterMethod(alwaysRun = true)
    public void deleteTestOwners() {
        usedLastNames.forEach(ownerApi::deleteOwnersByLastName);
        usedLastNames.clear();
    }

    @Test
    public void ownerCreatedInUiIsTheSameInUiApiAndDatabase() {
        Owner owner = newTestOwner();

        OwnerDetailPage detailPage = new OwnerAddPage(driver).open()
                .addOwner(owner)
                .openOwner(owner.getLastName());

        assertAllLayersHold(owner, detailPage);
    }

    @Test
    public void ownerUpdatedInUiIsTheSameInUiApiAndDatabase() {
        Owner original = newTestOwner();
        Owner changed = newTestOwner();
        changed.setAddress("77 Updated Avenue");
        changed.setCity("Changetown");   // every test owner has the same city, so pick another one

        OwnerDetailPage detailPage = new OwnerAddPage(driver).open()
                .addOwner(original)
                .openOwner(original.getLastName());
        int idBefore = detailPage.getOwnerId();

        detailPage = detailPage.editOwner().updateOwner(changed);

        assertThat(detailPage.getOwnerId()).as("Owner id after the update").isEqualTo(idBefore);
        assertAllLayersHold(changed, detailPage);
        assertThat(ownerDb.findByLastName(original.getLastName()))
                .as("Database rows that still have the old last name").isEmpty();
    }

    /** Makes a random owner and remembers its last name, so the clean-up can find it. */
    private Owner newTestOwner() {
        Owner owner = TestDataFactory.randomOwner();
        usedLastNames.add(owner.getLastName());
        return owner;
    }

    /** Checks that the detail page, the API and the database all show the expected values. */
    private void assertAllLayersHold(Owner expected, OwnerDetailPage detailPage) {
        Owner inUi = detailPage.readOwner();
        int id = detailPage.getOwnerId();
        inUi.setId(id);   // the page shows the id only in its address, not in the table

        // First make sure the UI shows what was typed; then the other layers must match the UI.
        assertThat(inUi).as("UI compared with the typed values")
                .usingRecursiveComparison().ignoringFields("id").isEqualTo(expected);
        assertThat(ownerApi.getOwner(id)).as("API compared with UI")
                .usingRecursiveComparison().isEqualTo(inUi);
        assertThat(ownerDb.findById(id)).as("Database row with id %d", id)
                .get().usingRecursiveComparison().isEqualTo(inUi);
    }
}
