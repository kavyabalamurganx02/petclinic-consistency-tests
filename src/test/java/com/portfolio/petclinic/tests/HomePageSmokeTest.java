package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.config.ConfigReader;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Smoke test: proves that config, browser start-up and the running app all work together.
 */
@Feature("Smoke")
@Story("The app is up")
public class HomePageSmokeTest extends BaseTest {

    @Test
    public void homePageShowsWelcomeHeading() {
        driver.get(ConfigReader.get("ui.base.url"));

        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(ConfigReader.getInt("ui.timeout.seconds")));
        String heading = wait
                .until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h1")))
                .getText();

        Assert.assertEquals(heading, "Welcome to Petclinic", "Home page heading");
    }
}