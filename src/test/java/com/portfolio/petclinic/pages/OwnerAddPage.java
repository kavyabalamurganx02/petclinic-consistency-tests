package com.portfolio.petclinic.pages;

import com.portfolio.petclinic.config.ConfigReader;
import com.portfolio.petclinic.models.Owner;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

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
        type(FIRST_NAME, owner.getFirstName());
        type(LAST_NAME, owner.getLastName());
        type(ADDRESS, owner.getAddress());
        type(CITY, owner.getCity());
        type(TELEPHONE, owner.getTelephone());
        click(ADD_OWNER_BUTTON);
        return new OwnerListPage(driver);
    }
}