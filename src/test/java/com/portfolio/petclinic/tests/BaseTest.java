package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.config.ConfigReader;
import com.portfolio.petclinic.utils.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;

/**
 * Parent class for UI tests: gives every test a browser.
 * reuse.browser=true: all tests share one window, which is easy to watch.
 * reuse.browser=false: every test gets a fresh window, so tests cannot influence each other.
 * Either way, each test starts by loading its own page.
 */
public abstract class BaseTest {

    /** static: there is one shared window for all test classes, not one per class. */
    private static WebDriver sharedDriver;

    protected WebDriver driver;

    /** For the TestListener, which needs the browser to take a screenshot. */
    public WebDriver getDriver() {
        return driver;
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        if (!ConfigReader.getBoolean("reuse.browser")) {
            driver = DriverFactory.createDriver();
            return;
        }
        if (sharedDriver == null) {
            sharedDriver = DriverFactory.createDriver();   // only the first test opens the window
        }
        driver = sharedDriver;
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (!ConfigReader.getBoolean("reuse.browser")) {
            close(driver);
        }
    }

    /** Closes the shared window once, after the last test of the whole run. */
    @AfterSuite(alwaysRun = true)
    public void closeSharedBrowser() {
        close(sharedDriver);
        sharedDriver = null;
    }

    private void close(WebDriver browser) {
        if (browser != null && !ConfigReader.getBoolean("keep.browser.open")) {
            browser.quit();
        }
    }
}
