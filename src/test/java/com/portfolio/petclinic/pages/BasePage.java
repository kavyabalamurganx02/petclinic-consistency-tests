package com.portfolio.petclinic.pages;

import com.portfolio.petclinic.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Shared helpers for all page objects. Every action waits for the element first,
 * so the tests never depend on Thread.sleep(). The only sleep is slowDown(), a viewing aid
 * that is off by default.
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

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        slowDown();
    }

    protected String textOf(By locator) {
        return waitForVisible(locator).getText();
    }

    /** Viewing aid only: pauses so you can follow along. 0 (the default) means no pause. */
    private void slowDown() {
        try {
            Thread.sleep(ConfigReader.getInt("slowmo.ms"));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}