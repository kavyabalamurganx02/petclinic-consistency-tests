package com.portfolio.petclinic.pages;

import com.portfolio.petclinic.config.ConfigReader;
import com.portfolio.petclinic.models.Owner;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * The "Edit Owner" form.
 */
public class OwnerEditPage extends OwnerFormPage {

    private static final By HEADING = By.xpath("//h2[normalize-space()='Edit Owner']");

    public OwnerEditPage(WebDriver driver) {
        super(driver);
        waitForVisible(HEADING);
        // The form is empty at first; Angular fills it in once the API has answered.
        // Typing before that would be overwritten by the loaded values.
        wait.until(d -> !d.findElement(FIRST_NAME).getDomProperty("value").isBlank());
    }

    /** Goes straight to the edit form of the owner with this id. */
    public static OwnerEditPage open(WebDriver driver, int id) {
        driver.get(ConfigReader.get("ui.base.url") + "/owners/" + id + "/edit");
        return new OwnerEditPage(driver);
    }

    /**
     * Replaces all values and saves. After saving, the app shows the owner's detail page.
     */
    public OwnerDetailPage updateOwner(Owner owner) {
        fillForm(owner);
        click(SUBMIT_BUTTON);
        return new OwnerDetailPage(driver);
    }
}
