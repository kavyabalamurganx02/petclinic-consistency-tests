package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.config.ConfigReader;
import com.portfolio.petclinic.utils.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Parent class for UI tests: opens a fresh browser before every test
 * and closes it afterwards, unless keep.browser.open is switched on.
 */
public abstract class BaseTest {

    protected WebDriver driver;

    /** For the TestListener, which needs the browser to take a screenshot. */
    public WebDriver getDriver() {
        return driver;
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverFactory.createDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null && !ConfigReader.getBoolean("keep.browser.open")) {
            driver.quit();
        }
    }
}