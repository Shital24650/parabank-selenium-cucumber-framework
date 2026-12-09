package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class DriverFactoryTest {

    @Test
    public void quitWithoutAnInitializedDriverIsSafe() {
        DriverFactory.quit();
    }

    @Test
    public void repeatedQuitCallsAreSafe() {
        DriverFactory.quit();
        DriverFactory.quit();
    }

    @Test
    public void threadStateIsRemovedWhenDriverQuitThrows() {
        WebDriver driver = mock(WebDriver.class);
        doThrow(new WebDriverException("simulated quit failure")).when(driver).quit();
        DriverFactory.setDriver(driver);

        Assert.expectThrows(WebDriverException.class, DriverFactory::quit);

        // A second call must be safe: the failed quit must not leave stale thread state.
        DriverFactory.quit();
        verify(driver, times(1)).quit();
    }
}
