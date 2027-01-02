package com.portfolio.petclinic.utils;

import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Takes a picture of the browser. It is saved in the screenshots folder of the project
 * (not in target, which "mvn clean" deletes) and added to the Allure report.
 */
public final class Screenshots {

    private static final Path FOLDER = Path.of("screenshots");

    private Screenshots() {
        // Utility class.
    }

    /** Returns the saved file, e.g. screenshots/owner-details-1798609974173.png */
    public static Path take(WebDriver driver, String name) {
        byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        // The time in the name keeps screenshots from overwriting each other.
        Path file = FOLDER.resolve(name + "-" + System.currentTimeMillis() + ".png");
        try {
            Files.createDirectories(FOLDER);
            Files.write(file, png);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save " + file, e);
        }
        Allure.attachment("Screenshot", "image/png", new ByteArrayInputStream(png),
                AttachmentOptions.withFileExtension(".png"));
        System.out.println("Screenshot saved: " + file.toAbsolutePath());
        return file;
    }
}
