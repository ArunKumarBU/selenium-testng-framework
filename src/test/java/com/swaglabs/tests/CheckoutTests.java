package com.swaglabs.tests;

import com.swaglabs.base.BaseTest;
import com.swaglabs.pages.CheckoutPage;
import com.swaglabs.pages.LoginPage;
import com.swaglabs.pages.ProductsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Checkout test cases: TC-015 .. TC-017 */
public class CheckoutTests extends BaseTest {

    private ProductsPage loginAsStandard() {
        return new LoginPage(driver).login("standard_user", "secret_sauce");
    }

    @Test(description = "TC-015: Checkout blocked when buyer info is empty")
    public void testCheckoutValidation() {
        CheckoutPage checkout = loginAsStandard()
                .addToCart("Sauce Labs Backpack")
                .goToCart()
                .checkout()
                .continueWithoutInfo();
        Assert.assertTrue(checkout.getErrorMessage().contains("First Name is required"));
    }

    @Test(description = "TC-016: Order overview totals are mathematically correct")
    public void testOrderTotals() {
        CheckoutPage checkout = loginAsStandard()
                .addToCart("Sauce Labs Backpack")     // $29.99
                .addToCart("Sauce Labs Bike Light")   // $9.99
                .goToCart()
                .checkout()
                .fillInformation("John", "Doe", "560001");
        Assert.assertEquals(checkout.getItemTotal(), 39.98, 0.01);
        Assert.assertEquals(checkout.getTotal(),
                checkout.getItemTotal() + checkout.getTax(), 0.01,
                "Total must equal item total plus tax");
    }

    @Test(description = "TC-017: Complete checkout shows confirmation", groups = {"smoke"})
    public void testSuccessfulCheckout() {
        CheckoutPage checkout = loginAsStandard()
                .addToCart("Sauce Labs Onesie")
                .goToCart()
                .checkout()
                .fillInformation("Jane", "Smith", "560002")
                .finish();
        Assert.assertEquals(checkout.getConfirmationMessage(), "Thank you for your order!");
    }
}
