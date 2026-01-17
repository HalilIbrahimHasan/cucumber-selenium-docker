package runners;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import utils.DriverFactory;

public class Hooks {

    @Before
    public void setUp() {
        // Driver will be initialized when first accessed via DriverFactory.getDriver()
        System.out.println(">>> Hooks: Before scenario");
    }

    @After
    public void tearDown(Scenario scenario) {
        WebDriver driver = DriverFactory.getDriver();
        
        // Capture screenshot if scenario failed or always (for debugging)
        if (driver != null) {
            try {
                // Take screenshot
                TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
                byte[] screenshot = takesScreenshot.getScreenshotAs(OutputType.BYTES);
                
                // Attach screenshot to report
                scenario.attach(screenshot, "image/png", "Screenshot");
                
                // Also attach screenshot on failure with a different name
                if (scenario.isFailed()) {
                    scenario.attach(screenshot, "image/png", "Failure Screenshot");
                    System.out.println(">>> Screenshot captured for failed scenario: " + scenario.getName());
                } else {
                    System.out.println(">>> Screenshot captured for scenario: " + scenario.getName());
                }
            } catch (Exception e) {
                System.err.println(">>> Failed to capture screenshot: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        System.out.println(">>> Hooks: After scenario - cleaning up driver");
        DriverFactory.quitDriver();
    }
}

