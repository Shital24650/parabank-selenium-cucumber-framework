package unit;

import org.testng.annotations.Test;
import utils.DriverFactory;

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
}
