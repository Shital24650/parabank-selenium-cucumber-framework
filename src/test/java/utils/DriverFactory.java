package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    public static WebDriver init() {
        // Clear any driver left on this thread by an earlier scenario before creating a new one.
        quit();

        ChromeOptions options = new ChromeOptions();
        // Headless by default (needed on CI). Run locally with -Dheadless=false.
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080");
        WebDriver driver = new ChromeDriver(options);
        setDriver(driver);
        return driver;
    }

    // Package-private so lifecycle tests can inject a mock without launching a browser.
    static void setDriver(WebDriver driver) {
        DRIVER.set(driver);
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            // Remove thread state even when WebDriver.quit() itself throws.
            DRIVER.remove();
        }
    }
}
