package com.swaglabs.tests;

import com.swaglabs.base.BaseTest;
import com.swaglabs.pages.LoginPage;
import com.swaglabs.pages.ProductsPage;
import com.swaglabs.utils.ExcelUtils;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Login test cases: TC-001 .. TC-005 */
public class LoginTests extends BaseTest {

    @Test(description = "TC-001: Login with valid credentials", groups = {"smoke"})
    public void testValidLogin() {
        ProductsPage products = new LoginPage(driver).login("standard_user", "secret_sauce");
        Assert.assertTrue(products.isAt(), "Products page should load after valid login");
    }

    @Test(description = "TC-002: Login with invalid password")
    public void testInvalidPassword() {
        LoginPage login = new LoginPage(driver);
        login.loginExpectingFailure("standard_user", "wrong_pass");
        Assert.assertTrue(login.getErrorMessage()
                .contains("Username and password do not match"), "Error message should appear");
    }

    @Test(description = "TC-003: Login with locked-out user")
    public void testLockedOutUser() {
        LoginPage login = new LoginPage(driver);
        login.loginExpectingFailure("locked_out_user", "secret_sauce");
        Assert.assertTrue(login.getErrorMessage()
                .contains("Sorry, this user has been locked out"), "Locked-out message expected");
    }

    @Test(description = "TC-004: Login with empty credentials")
    public void testEmptyCredentials() {
        LoginPage login = new LoginPage(driver);
        login.loginExpectingFailure("", "");
        Assert.assertTrue(login.getErrorMessage().contains("Username is required"));
    }

    /** Data-driven: reads username/password/expected rows from Excel. */
    @DataProvider(name = "loginData", parallel = false)
    public Object[][] loginData() {
        return ExcelUtils.readSheet("src/test/resources/testdata/LoginData.xlsx", "Login");
    }

    @Test(description = "TC-005: Data-driven login validation", dataProvider = "loginData")
    public void testDataDrivenLogin(String user, String pass, String expected) {
        LoginPage login = new LoginPage(driver);
        if (expected.equalsIgnoreCase("success")) {
            Assert.assertTrue(login.login(user, pass).isAt());
        } else {
            login.loginExpectingFailure(user, pass);
            Assert.assertTrue(login.getErrorMessage().contains(expected));
        }
    }
}
