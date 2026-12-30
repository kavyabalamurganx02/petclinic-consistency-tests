package com.portfolio.petclinic.listeners;

import com.portfolio.petclinic.tests.BaseTest;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Takes a screenshot when a UI test fails. TestNG calls this right after the test method and
 * before @AfterMethod, so the browser is still open. Registered in testng.xml.
 */
public class TestListener implements ITestListener {

    private static final Path SCREENSHOT_FOLDER = Path.of("target", "screenshots");

    @Override
    public void onTestFailure(ITestResult result) {
        // API and database tests do not extend BaseTest: they have no browser to photograph.
        if (!(result.getInstance() instanceof BaseTest test) || test.getDriver() == null) {
            return;
        }
        try {
            byte[] png = takeScreenshot(test.getDriver());
            Files.createDirectories(SCREENSHOT_FOLDER);
            // The time keeps the rows of a data-driven test from overwriting each other.
            String fileName = result.getName() + "-" + System.currentTimeMillis() + ".png";
            Files.write(SCREENSHOT_FOLDER.resolve(fileName), png);
            Allure.attachment("Screenshot", "image/png", new ByteArrayInputStream(png),
                    AttachmentOptions.withFileExtension(".png"));
        } catch (IOException | RuntimeException e) {
            // A failed screenshot must never hide the real reason why the test failed.
            System.err.println("Could not save a screenshot: " + e.getMessage());
        }
    }

    private byte[] takeScreenshot(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }
}
