package com.portfolio.petclinic.pages;

import com.portfolio.petclinic.config.ConfigReader;
import com.portfolio.petclinic.models.Owner;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * The "New Owner" form.
 */
public class OwnerAddPage extends BasePage {

    private static final By FIRST_NAME = By.id("firstName");
    private static final By LAST_NAME = By.id("lastName");
    private static final By ADDRESS = By.id("address");
    private static final By CITY = By.id("city");
    private static final By TELEPHONE = By.id("telephone");
    private static final By ADD_OWNER_BUTTON = By.cssSelector("button[type='submit']");

    public OwnerAddPage(WebDriver driver) {
        super(driver);
    }

    public OwnerAddPage open() {
        driver.get(ConfigReader.get("ui.base.url") + "/owners/add");
        waitForVisible(FIRST_NAME);
        return this;
    }

    /**
     * Fills the form and saves. After saving, the app shows the owner list.
     */
    public OwnerListPage addOwner(Owner owner) {
        fillForm(owner);
        click(ADD_OWNER_BUTTON);
        return new OwnerListPage(driver);
    }

    /** Fills all fields but does not save. */
    public OwnerAddPage fillForm(Owner owner) {
        type(FIRST_NAME, owner.getFirstName());
        type(LAST_NAME, owner.getLastName());
        type(ADDRESS, owner.getAddress());
        type(CITY, owner.getCity());
        type(TELEPHONE, owner.getTelephone());
        return this;
    }

    /** Replaces the text of one field. The field id is the same as in the page, e.g. "lastName". */
    public OwnerAddPage replaceField(String fieldId, String text) {
        type(By.id(fieldId), text);
        return this;
    }

    /** Empties one field the way a user does: type something, then delete it again. */
    public OwnerAddPage emptyField(String fieldId) {
        type(By.id(fieldId), "x" + Keys.BACK_SPACE);
        return this;
    }

    /** The error message under one field. Fails if no message appears. */
    public String errorOf(String fieldId) {
        return textOf(errorLocator(fieldId));
    }

    public boolean isAddButtonEnabled() {
        return waitForVisible(ADD_OWNER_BUTTON).isEnabled();
    }

    /** Waits until the app accepts the form: no error under the field and a usable button. */
    public OwnerAddPage waitUntilAccepted(String fieldId) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(errorLocator(fieldId)));
        wait.until(ExpectedConditions.elementToBeClickable(ADD_OWNER_BUTTON));
        return this;
    }

    private By errorLocator(String fieldId) {
        return By.cssSelector("#" + fieldId + " ~ .invalid-feedback");
    }
}