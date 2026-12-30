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