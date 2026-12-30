package com.portfolio.petclinic.pages;

import com.portfolio.petclinic.config.ConfigReader;
import com.portfolio.petclinic.models.Owner;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The "Owner Information" page of a single owner.
 */
public class OwnerDetailPage extends BasePage {

    private static final By FULL_NAME = By.cssSelector(".ownerFullName");
    private static final By EDIT_OWNER_BUTTON = By.xpath("//button[normalize-space()='Edit Owner']");
    private static final Pattern OWNER_ID_IN_URL = Pattern.compile("/owners/(\\d+)");

    public OwnerDetailPage(WebDriver driver) {
        super(driver);
        // The page first shows an empty name; Angular fills it in once the API has answered.
        wait.until(d -> !d.findElement(FULL_NAME).getText().isBlank());
    }

    /** Goes straight to the page of the owner with this id. */
    @Step("UI: open the detail page of owner {id}")
    public static OwnerDetailPage open(WebDriver driver, int id) {
        driver.get(ConfigReader.get("ui.base.url") + "/owners/" + id);
        return new OwnerDetailPage(driver);
    }

    /** First and last name exactly as shown. */
    @Step("UI: read the full name")
    public String getFullName() {
        return textOf(FULL_NAME);
    }

    /** Splits the name at the first space, so it only works for first names without a space. */
    @Step("UI: read the owner details")
    public Owner readOwner() {
        String[] fullName = getFullName().split(" ", 2);
        Owner owner = new Owner();
        owner.setFirstName(fullName[0]);
        owner.setLastName(fullName[1]);
        owner.setAddress(valueOf("Address"));
        owner.setCity(valueOf("City"));
        owner.setTelephone(valueOf("Telephone"));
        return owner;
    }

    /**
     * The owner's id is part of the page address, e.g. .../owners/12
     */
    @Step("UI: read the owner id from the address")
    public int getOwnerId() {
        Matcher matcher = OWNER_ID_IN_URL.matcher(driver.getCurrentUrl());
        if (!matcher.find()) {
            throw new IllegalStateException("No owner id in URL: " + driver.getCurrentUrl());
        }
        return Integer.parseInt(matcher.group(1));
    }

    @Step("UI: click Edit Owner")
    public OwnerEditPage editOwner() {
        click(EDIT_OWNER_BUTTON);
        return new OwnerEditPage(driver);
    }

    private String valueOf(String label) {
        return textOf(By.xpath("//th[normalize-space()='" + label + "']/following-sibling::td"));
    }
}