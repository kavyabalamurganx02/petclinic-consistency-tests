package com.portfolio.petclinic.pages;

import com.portfolio.petclinic.config.ConfigReader;
import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.models.Pet;
import com.portfolio.petclinic.models.Visit;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The "Owner Information" page of a single owner.
 */
public class OwnerDetailPage extends BasePage {

    private static final By FULL_NAME = By.cssSelector(".ownerFullName");
    private static final By EDIT_OWNER_BUTTON = By.xpath("//button[normalize-space()='Edit Owner']");
    private static final By ADD_PET_BUTTON = By.xpath("//button[normalize-space()='Add New Pet']");
    private static final By DELETE_PET_BUTTON = By.xpath("//button[normalize-space()='Delete Pet']");
    private static final By ADD_VISIT_BUTTON = By.xpath("//button[normalize-space()='Add Visit']");
    private static final By EDIT_VISIT_BUTTON = By.xpath("//button[normalize-space()='Edit Visit']");
    private static final By PET_TABLES = By.cssSelector("app-pet-list .col-lg-5 table");
    private static final By VISIT_ROWS = By.cssSelector("app-visit-list tbody tr");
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

    @Step("UI: click Add New Pet")
    public PetAddPage openAddPet() {
        click(ADD_PET_BUTTON);
        return new PetAddPage(driver);
    }

    /** For an owner with one pet: opens the visit form of that pet. */
    @Step("UI: click Add Visit")
    public VisitAddPage openAddVisit() {
        click(ADD_VISIT_BUTTON);
        return new VisitAddPage(driver);
    }

    /** For an owner with one visit: opens the page with all details of that appointment. */
    @Step("UI: open the appointment details")
    public VisitAddPage openAppointment() {
        click(EDIT_VISIT_BUTTON);
        return new VisitAddPage(driver);
    }

    /** For an owner with one pet: deletes it and waits until it has left the page. */
    @Step("UI: click Delete Pet")
    public void deletePet() {
        click(DELETE_PET_BUTTON);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(DELETE_PET_BUTTON));
    }

    /** The pets on the page. They arrive together with the owner, so no extra wait is needed. */
    @Step("UI: read the pets")
    public List<Pet> readPets() {
        return driver.findElements(PET_TABLES).stream()
                .filter(WebElement::isDisplayed)   // the app only hides a deleted pet
                .map(table -> table.findElements(By.tagName("td")))
                .map(cells -> new Pet(cells.get(0).getText(), cells.get(1).getText(), cells.get(2).getText()))
                .toList();
    }

    @Step("UI: read the visits")
    public List<Visit> readVisits() {
        return driver.findElements(VISIT_ROWS).stream()
                .filter(WebElement::isDisplayed)
                .map(row -> row.findElements(By.tagName("td")))
                .map(cells -> new Visit(cells.get(0).getText(), cells.get(1).getText()))
                .toList();
    }

    private String valueOf(String label) {
        return textOf(By.xpath("//th[normalize-space()='" + label + "']/following-sibling::td"));
    }
}