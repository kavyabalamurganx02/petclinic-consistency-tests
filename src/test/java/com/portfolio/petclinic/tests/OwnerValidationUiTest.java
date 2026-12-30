package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.pages.OwnerAddPage;
import com.portfolio.petclinic.utils.TestDataFactory;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * UI validation of the "New Owner" form: wrong input shows a message and blocks saving.
 * No test here saves an owner, so there is nothing to clean up.
 */
public class OwnerValidationUiTest extends BaseTest {

    /** field id, expected message */
    @DataProvider
    public Object[][] requiredFields() {
        return new Object[][]{
                {"firstName", "First name is required"},
                {"lastName", "Last name is required"},
                {"address", "Address is required"},
                {"city", "City is required"},
                {"telephone", "Phone number is required"},
        };
    }

    /** field id, wrong value, expected message */
    @DataProvider
    public Object[][] invalidValues() {
        return new Object[][]{
                {"firstName", "J0hn", "First name may only contain letters, "
                        + "optionally separated by spaces, hyphens or apostrophes"},
                {"lastName", "Sm1th", "Last name may only contain letters, "
                        + "optionally separated by spaces, hyphens or apostrophes"},
                {"telephone", "123456789", "Phone number must be exactly 10 digits"},
                {"telephone", "12345abcde", "Phone number only accepts digits"},
        };
    }

    @Test
    public void emptyFormCannotBeSaved() {
        OwnerAddPage page = new OwnerAddPage(driver).open();

        assertThat(page.isAddButtonEnabled()).as("Add Owner button enabled").isFalse();
    }

    @Test(dataProvider = "requiredFields")
    public void emptyFieldShowsMessageAndBlocksSaving(String fieldId, String expectedMessage) {
        OwnerAddPage page = openValidForm(fieldId);

        page.emptyField(fieldId);

        assertBlocked(page, fieldId, expectedMessage);
    }

    @Test(dataProvider = "invalidValues")
    public void invalidValueShowsMessageAndBlocksSaving(
            String fieldId, String wrongValue, String expectedMessage) {
        OwnerAddPage page = openValidForm(fieldId);

        page.replaceField(fieldId, wrongValue);

        assertBlocked(page, fieldId, expectedMessage);
    }

    @Test
    public void correctingTheValueAllowsSavingAgain() {
        OwnerAddPage page = openValidForm("telephone");
        page.replaceField("telephone", "12345");
        assertBlocked(page, "telephone", "Phone number must be exactly 10 digits");

        page.replaceField("telephone", "1234567890");

        page.waitUntilAccepted("telephone");   // fails if the message or the block stays
    }

    /** Starts from a form the app accepts, so only the one field changed later can block it. */
    private OwnerAddPage openValidForm(String fieldId) {
        return new OwnerAddPage(driver).open()
                .fillForm(TestDataFactory.randomOwner())
                .waitUntilAccepted(fieldId);
    }

    private void assertBlocked(OwnerAddPage page, String fieldId, String expectedMessage) {
        assertThat(page.errorOf(fieldId)).as("Message under " + fieldId).isEqualTo(expectedMessage);
        assertThat(page.isAddButtonEnabled()).as("Add Owner button enabled").isFalse();
    }
}
