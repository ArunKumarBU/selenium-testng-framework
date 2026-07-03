package com.swaglabs.tests;

import com.swaglabs.base.BaseTest;
import com.swaglabs.pages.CheckoutPage;
import com.swaglabs.pages.LoginPage;
import com.swaglabs.pages.ProductsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/** End-to-end journeys and session tests: TC-018 .. TC-020 */
public class E2ETests extends BaseTest {

    @Test(description = "TC-018: Full purchase journey - login to order confirmation",
          groups = {"smoke"})
    public void testFullPurchaseJourney() {
        CheckoutPage checkout = new LoginPage(driver)
                .login("standard_user", "secret_sauce")
                .sortBy("Price (low to high)")
                .addToCart("Sauce Labs Onesie")
                .addToCart("Sauce Labs Bike Light")
                .goToCart()
                .checkout()
                .fillInformation("End", "ToEnd", "560003")
                .finish();
        Assert.assertEquals(checkout.getConfirmationMessage(), "Thank you for your order!");
    }

    @Test(description = "TC-019: Logout returns the user to the login page")
    public void testLogout() {
        LoginPage login = new LoginPage(driver)
                .login("standard_user", "secret_sauce")
                .logout();
        Assert.assertTrue(login.isAt(), "Login page should be shown after logout");
    }

    @Test(description = "TC-020: Direct URL access without login is blocked")
    public void testDirectUrlAccessBlocked() {
        driver.get("https://www.saucedemo.com/inventory.html");
        LoginPage login = new LoginPage(driver);
        Assert.assertTrue(login.isAt(), "User must be redirected to login");
        Assert.assertTrue(login.getErrorMessage().contains("You can only access"),
                "An access-denied error should be shown");
    }
}
