package com.portfolio.petclinic.pages;

import com.portfolio.petclinic.config.ConfigReader;
import com.portfolio.petclinic.models.Owner;
import org.openqa.selenium.WebDriver;

/**
 * The "New Owner" form.
 */
public class OwnerAddPage extends OwnerFormPage {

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
        click(SUBMIT_BUTTON);
        return new OwnerListPage(driver);
    }
}
