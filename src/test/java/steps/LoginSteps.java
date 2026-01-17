package steps;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import utils.DriverFactory;

public class LoginSteps {
  private WebDriver driver;
  private WebDriverWait wait;

  @Given("I open TalentifyLab English site")
public void i_open_talentifylab_english_site() {
  System.out.println(">>> BEFORE GET");

  driver = DriverFactory.getDriver();

  // ✅ guard (driver null ise hemen net hata ver)
  if (driver == null) {
    throw new RuntimeException("DriverFactory.getDriver() returned null. Check SELENIUM_REMOTE_URL / container network.");
  }

  wait = new WebDriverWait(driver, Duration.ofSeconds(20));

  driver.get("https://www.amazon.com/");

  System.out.println(">>> AFTER GET url=" + driver.getCurrentUrl());
  System.out.println(">>> title=" + driver.getTitle());
}


  @When("I click Login or Signup and login with {string} and {string}")
  public void i_click_login_or_signup_and_login(String email, String password) {
    // Click "Best Sellers" link on Amazon
    // Try multiple selectors for reliability
   

  
  }
}

