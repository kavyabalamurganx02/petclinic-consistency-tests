package com.portfolio.petclinic.utils;

import com.portfolio.petclinic.config.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Starts the browser. Tests ask for "a driver" and never need to know
 * which browser it is or how it was configured.
 */
public final class DriverFactory {

    private DriverFactory() {
        // Utility class.
    }

    public static WebDriver createDriver() {
        String browser = ConfigReader.get("browser").toLowerCase();
        switch (browser) {
            case "chrome":
                return createChromeDriver();
            default:
                throw new IllegalArgumentException(
                        "Unsupported browser '" + browser + "'. Supported: chrome");
        }
    }

    private static WebDriver createChromeDriver() {
        ChromeOptions options = new ChromeOptions();
        if (ConfigReader.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1920,1080");
        if ("true".equals(System.getenv("CI"))) {
            // GitHub Actions sets CI=true. Chrome's sandbox and shared memory often do not work there.
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        }
        if (ConfigReader.getBoolean("keep.browser.open")) {
            // Chrome normally closes when the Java program ends; "detach" leaves it open.
            options.setExperimentalOption("detach", true);
        }
        return new ChromeDriver(options);
    }
}