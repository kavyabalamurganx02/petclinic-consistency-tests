package com.portfolio.petclinic.pages;

import com.portfolio.petclinic.models.Owner;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * What the "New Owner" and "Edit Owner" forms have in common: the same fields, the same
 * error messages and one submit button that is disabled while the form is invalid.
 * Field ids are the same as in the page: firstName, lastName, address, city, telephone.
 */
public abstract class OwnerFormPage extends BasePage {

    protected static final By FIRST_NAME = By.id("firstName");
    private static final By LAST_NAME = By.id("lastName");
    private static final By ADDRESS = By.id("address");
    private static final By CITY = By.id("city");
    private static final By TELEPHONE = By.id("telephone");
    protected static final By SUBMIT_BUTTON = By.cssSelector("button[type='submit']");

    protected OwnerFormPage(WebDriver driver) {
        super(driver);
    }

    /** Fills all fields but does not save. */
    @Step("UI: fill the owner form")
    public void fillForm(Owner owner) {
        type(FIRST_NAME, owner.getFirstName());
        type(LAST_NAME, owner.getLastName());
        type(ADDRESS, owner.getAddress());
        type(CITY, owner.getCity());
        type(TELEPHONE, owner.getTelephone());
    }

    /** Replaces the text of one field. */
    @Step("UI: type \"{text}\" into {fieldId}")
    public void replaceField(String fieldId, String text) {
        type(By.id(fieldId), text);
    }

    /** The text a field holds right now. */
    @Step("UI: read the text in {fieldId}")
    public String valueOf(String fieldId) {
        return waitForVisible(By.id(fieldId)).getDomProperty("value");
    }

    /** Empties one field the way a user does: type something, then delete it again. */
    @Step("UI: empty {fieldId}")
    public void emptyField(String fieldId) {
        type(By.id(fieldId), "x" + Keys.BACK_SPACE);
    }

    /** Enter is the other way to submit a form, so a disabled button alone proves too little. */
    @Step("UI: press Enter in {fieldId}")
    public void pressEnterIn(String fieldId) {
        waitForVisible(By.id(fieldId)).sendKeys(Keys.ENTER);
    }

    /**
     * Waits for this error message under one field and returns the message shown. The message can
     * change with every typed character, so reading it once could catch an earlier one. If the
     * expected text never comes, the text that is there is returned and the test's check fails.
     */
    @Step("UI: read the error message of {fieldId}")
    public String errorOf(String fieldId, String expectedMessage) {
        try {
            wait.until(ExpectedConditions.textToBe(errorLocator(fieldId), expectedMessage));
        } catch (TimeoutException e) {
            // Not thrown on: comparing the texts in the test gives a clearer failure message.
        }
        return textOf(errorLocator(fieldId));
    }

    @Step("UI: is the submit button enabled?")
    public boolean isSubmitEnabled() {
        return waitForVisible(SUBMIT_BUTTON).isEnabled();
    }

    /** Waits until the app accepts the form: no error under the field and a usable button. */
    @Step("UI: wait until the form accepts {fieldId}")
    public void waitUntilAccepted(String fieldId) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(errorLocator(fieldId)));
        wait.until(ExpectedConditions.elementToBeClickable(SUBMIT_BUTTON));
    }

    private By errorLocator(String fieldId) {
        return By.cssSelector("#" + fieldId + " ~ .invalid-feedback");
    }
}
