package com.swaglabs.pages;

import com.swaglabs.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** LoginPage - Page Object for https://www.saucedemo.com login screen. */
public class LoginPage extends BasePage {

    private final By username = By.id("user-name");
    private final By password = By.id("password");
    private final By loginBtn = By.id("login-button");
    private final By errorMsg = By.cssSelector("h3[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /** Performs a full login and returns the next page (fluent POM style). */
    public ProductsPage login(String user, String pass) {
        type(username, user);
        type(password, pass);
        click(loginBtn);
        return new ProductsPage(driver);
    }

    /** Attempts login without expecting success (for negative tests). */
    public void loginExpectingFailure(String user, String pass) {
        type(username, user);
        type(password, pass);
        click(loginBtn);
    }

    /** Returns the red error banner text. */
    public String getErrorMessage() {
        return getText(errorMsg);
    }

    /** True when the login button is visible (i.e., we are on the login page). */
    public boolean isAt() {
        return isDisplayed(loginBtn);
    }
}
