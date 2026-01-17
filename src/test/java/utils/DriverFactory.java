package utils;

import java.net.URL;
import java.time.Duration;

import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

public class DriverFactory {

    private static WebDriver driver;

    private static final String SELENIUM_REMOTE_URL =
            System.getenv("SELENIUM_REMOTE_URL") != null
                    ? System.getenv("SELENIUM_REMOTE_URL")
                    : "http://localhost:4444/wd/hub";

    private static final boolean HEADLESS =
            Boolean.parseBoolean(System.getenv().getOrDefault("HEADLESS", "true"));

    public static WebDriver getDriver() {
        if (driver == null) {

            ChromeOptions options = new ChromeOptions();

            // ✅ Headless toggle (Docker / CI = true, local debug = false)
            if (HEADLESS) {
                options.addArguments("--headless=new");
            }

            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
            options.addArguments("--window-size=1920,1080");

            // ✅ Prevent Cloudflare / bot detection issues
            options.addArguments("--disable-blink-features=AutomationControlled");
            options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
            options.setExperimentalOption("useAutomationExtension", false);

            // ✅ Critical: don't wait forever on driver.get()
            options.setPageLoadStrategy(PageLoadStrategy.EAGER);

            driver = createRemoteDriverWithFallback(options);

            // ✅ Timeouts (explicit waits preferred)
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
            driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
        }
        System.out.println(">>> SELENIUM_REMOTE_URL=" + SELENIUM_REMOTE_URL);
System.out.println(">>> HEADLESS=" + HEADLESS);
System.out.println(">>> driver=" + driver);
        return driver;
    }

    private static WebDriver createRemoteDriverWithFallback(ChromeOptions options) {
        try {
            System.out.println(">>> Attempting to connect to: " + SELENIUM_REMOTE_URL);
            return new RemoteWebDriver(new URL(SELENIUM_REMOTE_URL), options);
        } catch (Exception first) {
            System.err.println(">>> Failed to connect to " + SELENIUM_REMOTE_URL + ": " + first.getMessage());
            // fallback: try /wd/hub if base URL doesn't have it
            if (!SELENIUM_REMOTE_URL.endsWith("/wd/hub")) {
                String fallback = SELENIUM_REMOTE_URL.endsWith("/") 
                    ? SELENIUM_REMOTE_URL + "wd/hub" 
                    : SELENIUM_REMOTE_URL + "/wd/hub";
                try {
                    System.out.println(">>> Trying fallback URL: " + fallback);
                    return new RemoteWebDriver(new URL(fallback), options);
                } catch (Exception second) {
                    System.err.println(">>> Fallback URL also failed: " + second.getMessage());
                    throw new RuntimeException("Could not connect to Selenium at " + SELENIUM_REMOTE_URL + " or " + fallback + ". Check if Selenium Grid is running and accessible.", second);
                }
            }
            throw new RuntimeException("Could not connect to Selenium at " + SELENIUM_REMOTE_URL + ". Check if Selenium Grid is running and accessible.", first);
        }
    }

    public static void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
