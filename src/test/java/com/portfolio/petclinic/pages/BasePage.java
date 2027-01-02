package com.portfolio.petclinic.pages;

import com.portfolio.petclinic.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Shared helpers for all page objects. Every action waits for the element first,
 * so the tests never depend on Thread.sleep(). The only sleep is slowDown(), a viewing aid
 * that can be switched off with slowmo.ms=0.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver, Duration.ofSeconds(ConfigReader.getInt("ui.timeout.seconds")));
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void type(By locator, String text) {
        WebElement field = waitForVisible(locator);
        field.clear();
        field.sendKeys(text);
        slowDown();
    }

    /**
     * Picks an option of a drop-down list by typing its text, like a keyboard user.
     * Selenium's own Select class does not work here: it sends only a "change" event, but this
     * Angular app listens for "input", so the form would stay invalid.
     */
    protected void select(By locator, String optionText) {
        // The options come from the API, so wait until the wanted one is there.
        wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, optionText));
        driver.findElement(locator).sendKeys(optionText);
        slowDown();
    }

    protected void click(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        scrollTo(element);
        element.click();
        slowDown();
    }

    /**
     * Jumps to the element at once. The app scrolls smoothly, so without this a click on
     * something far down the page can come before the scrolling has finished.
     */
    protected void scrollTo(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', behavior: 'instant'});", element);
    }

    protected String textOf(By locator) {
        return waitForVisible(locator).getText();
    }

    /** Viewing aid only: stays on the page five times as long as a normal pause. */
    public void holdForViewer() {
        for (int i = 0; i < 5; i++) {
            slowDown();
        }
    }

    /** Viewing aid only: pauses so you can follow along. 0 means no pause. */
    private void slowDown() {
        try {
            Thread.sleep(ConfigReader.getInt("slowmo.ms"));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}