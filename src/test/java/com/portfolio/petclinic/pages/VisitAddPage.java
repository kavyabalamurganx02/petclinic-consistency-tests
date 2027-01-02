package com.portfolio.petclinic.pages;

import com.portfolio.petclinic.models.Visit;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * The form of one visit. "New Visit" and "Edit Visit" look the same: the pet and its owner
 * at the top, the date and the description below.
 */
public class VisitAddPage extends BasePage {

    private static final By OWNER_NAME = By.xpath("(//table)[1]//td[4]");
    private static final By DATE = By.id("date");
    private static final By DESCRIPTION = By.id("description");
    private static final By BACK_BUTTON = By.xpath("//button[normalize-space()='Back']");
    private static final By ADD_VISIT_BUTTON = By.cssSelector("button[type='submit']");

    public VisitAddPage(WebDriver driver) {
        super(driver);
        // The app needs the pet and its owner to save the visit, so wait until both have been loaded.
        wait.until(d -> !d.findElement(OWNER_NAME).getText().isBlank());
    }

    /** Saves the visit. After saving, the app shows the owner's detail page. */
    @Step("UI: add a visit")
    public OwnerDetailPage addVisit(Visit visit) {
        type(DATE, visit.date().replace("-", "/"));   // the form wants 2026/11/03
        type(DESCRIPTION, visit.description());
        click(ADD_VISIT_BUTTON);
        return new OwnerDetailPage(driver);
    }

    /** Reads the appointment from the "Edit Visit" page, where the app fills in the saved values. */
    @Step("UI: read the appointment details")
    public Visit readVisit() {
        wait.until(d -> !d.findElement(DESCRIPTION).getDomProperty("value").isBlank());
        return new Visit(driver.findElement(DATE).getDomProperty("value").replace("/", "-"),
                driver.findElement(DESCRIPTION).getDomProperty("value"));
    }

    /** Leaves the page without saving anything. */
    @Step("UI: click Back")
    public OwnerDetailPage goBack() {
        click(BACK_BUTTON);
        return new OwnerDetailPage(driver);
    }
}
