package steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import utils.DriverFactory;

public class Hooks {

    private final TestContext ctx;

    public Hooks(TestContext ctx) {
        this.ctx = ctx;
    }

    // API-only and @unit scenarios do not need a browser.
    @Before("not @api and not @unit")
    public void startBrowser() {
        ctx.driver = DriverFactory.init();
    }

    @After
    public void tearDown(Scenario scenario) {
        WebDriver driver = ctx.driver;
        try {
            if (driver != null && scenario.isFailed()) {
                try {
                    byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                    scenario.attach(screenshot, "image/png", "failure screenshot");
                } catch (RuntimeException screenshotError) {
                    // A diagnostic attachment is best-effort; it must never prevent browser cleanup.
                    try {
                        scenario.attach(
                                ("Failure screenshot could not be captured: "
                                        + screenshotError.getClass().getSimpleName()
                                        + ": " + screenshotError.getMessage())
                                        .getBytes(java.nio.charset.StandardCharsets.UTF_8),
                                "text/plain",
                                "screenshot capture error");
                    } catch (RuntimeException attachmentError) {
                        System.err.println("Could not attach screenshot diagnostic: " + attachmentError);
                    }
                }
            }
        } finally {
            try {
                DriverFactory.quit();
            } finally {
                ctx.driver = null;
            }
        }
    }
}
