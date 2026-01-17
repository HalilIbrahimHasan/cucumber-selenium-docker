Alright cicim — let’s do it. ✅
Framework folder name: cucumber-selenium-docker

Here’s a clean starter structure + Docker setup for Java + Maven + Cucumber + Selenium (headless via Selenium Grid):

Folder structure
cucumber-selenium-docker/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── src
│   └── test
│       ├── java
│       │   ├── runners
│       │   │   └── TestRunner.java
│       │   ├── steps
│       │   │   └── LoginSteps.java
│       │   └── utils
│       │       └── DriverFactory.java
│       └── resources
│           └── features
│               └── login.feature
└── README.md

Dockerfile (runs Maven tests)
FROM maven:3.9.6-eclipse-temurin-17

WORKDIR /app
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline

COPY . .
CMD ["mvn", "test"]

docker-compose.yml (Selenium Grid + your tests)
services:
  selenium-hub:
    image: selenium/hub:4.18.1
    ports:
      - "4444:4444"

  chrome:
    image: selenium/node-chrome:4.18.1
    shm_size: 2gb
    depends_on:
      - selenium-hub
    environment:
      - SE_EVENT_BUS_HOST=selenium-hub
      - SE_EVENT_BUS_PUBLISH_PORT=4442
      - SE_EVENT_BUS_SUBSCRIBE_PORT=4443

  tests:
    build: .
    depends_on:
      - selenium-hub
      - chrome
    environment:
      - SELENIUM_REMOTE_URL=http://selenium-hub:4444/wd/hub







      // src/test/java/steps/LoginSteps.java
package steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.junit.Assert;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginSteps {
  private WebDriver driver;
  private WebDriverWait wait;

  // If you already have a DriverFactory/Hooks, replace this with injection from there.
  private void init(WebDriver driver) {
    this.driver = driver;
    this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
  }

  @Given("I open TalentifyLab English site")
  public void i_open_talentifylab_english_site() {
    // Replace with your DriverFactory usage:
    // driver = DriverFactory.getDriver();
    // wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    Assert.assertNotNull("WebDriver is not initialized. Wire in your DriverFactory/Hooks.", driver);
    driver.get("https://talentifylab.com/en");
  }

  @When("I click Login or Signup and login with {string} and {string}")
  public void i_click_login_or_signup_and_login(String email, String password) {
    String originalWindow = driver.getWindowHandle();

    // Click "Login or Signup"
    WebElement loginSignupBtn = wait.until(ExpectedConditions.elementToBeClickable(
        By.xpath("//button[normalize-space()='Login or Signup']")
    ));
    loginSignupBtn.click();

    // Wait for popup window and switch
    wait.until(d -> d.getWindowHandles().size() > 1);
    for (String handle : driver.getWindowHandles()) {
      if (!handle.equals(originalWindow)) {
        driver.switchTo().window(handle);
        break;
      }
    }

    // Fill email & password (Playwright used placeholder; in Selenium use CSS by placeholder)
    WebElement emailInput = wait.until(ExpectedConditions.elementToBeClickable(
        By.cssSelector("input[placeholder='hisetkal@gmail.com']")
    ));
    emailInput.clear();
    emailInput.sendKeys(email);

    WebElement passwordInput = wait.until(ExpectedConditions.elementToBeClickable(
        By.cssSelector("input[placeholder='Colombus1907.']")
    ));
    passwordInput.clear();
    passwordInput.sendKeys(password);

    // Click Login
    WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(
        By.xpath("//button[normalize-space()='Login']")
    ));
    loginBtn.click();
  }
}


# src/test/resources/features/login.feature
Feature: Login

  Scenario: Login popup
    Given I open TalentifyLab English site
    When I click Login or Signup and login with "hisetkal@gmail.com" and "Colombus1907."
