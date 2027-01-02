package com.portfolio.petclinic.pages;

import com.portfolio.petclinic.models.Pet;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * The "Add Pet" form of one owner.
 */
public class PetAddPage extends BasePage {

    private static final By OWNER_NAME = By.id("owner_name");
    private static final By NAME = By.id("name");
    private static final By BIRTH_DATE = By.id("birthDate");
    private static final By TYPE = By.id("typeId");
    private static final By SAVE_PET_BUTTON = By.cssSelector("button[type='submit']");
    private static final By SERVER_ERROR = By.cssSelector(".alert-danger");

    public PetAddPage(WebDriver driver) {
        super(driver);
        // The app needs the owner to save the pet, so wait until the owner has been loaded.
        wait.until(d -> !d.findElement(OWNER_NAME).getDomProperty("value").isBlank());
    }

    /** Fills the form and presses "Save Pet", without expecting that it works. */
    @Step("UI: fill and submit the pet form")
    public void submit(Pet pet) {
        type(NAME, pet.name());
        type(BIRTH_DATE, pet.birthDate().replace("-", "/"));   // the form wants 2020/05/17
        select(TYPE, pet.type());
        click(SAVE_PET_BUTTON);
    }

    /** Saves the pet. After saving, the app shows the owner's detail page. */
    @Step("UI: add a pet")
    public OwnerDetailPage addPet(Pet pet) {
        submit(pet);
        return new OwnerDetailPage(driver);
    }

    /** The message shown when the server refuses the pet. Fails if it does not appear. */
    @Step("UI: read the server error")
    public String getServerError() {
        return textOf(SERVER_ERROR);
    }
}
