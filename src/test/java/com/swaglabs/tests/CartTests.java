package com.swaglabs.tests;

import com.swaglabs.base.BaseTest;
import com.swaglabs.pages.CartPage;
import com.swaglabs.pages.LoginPage;
import com.swaglabs.pages.ProductsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Cart test cases: TC-011 .. TC-014 */
public class CartTests extends BaseTest {

    private ProductsPage loginAsStandard() {
        return new LoginPage(driver).login("standard_user", "secret_sauce");
    }

    @Test(description = "TC-011: Add a single product to the cart", groups = {"smoke"})
    public void testAddSingleItem() {
        ProductsPage products = loginAsStandard().addToCart("Sauce Labs Backpack");
        Assert.assertEquals(products.getCartCount(), 1);
        Assert.assertTrue(products.goToCart().getItemNames().contains("Sauce Labs Backpack"));
    }

    @Test(description = "TC-012: Add multiple products to the cart")
    public void testAddMultipleItems() {
        ProductsPage products = loginAsStandard()
                .addToCart("Sauce Labs Backpack")
                .addToCart("Sauce Labs Bike Light")
                .addToCart("Sauce Labs Onesie");
        Assert.assertEquals(products.getCartCount(), 3);
        Assert.assertEquals(products.goToCart().getItemNames().size(), 3);
    }

    @Test(description = "TC-013: Remove an item from the cart")
    public void testRemoveItemFromCart() {
        CartPage cart = loginAsStandard()
                .addToCart("Sauce Labs Backpack")
                .addToCart("Sauce Labs Bike Light")
                .goToCart()
                .removeItem("Sauce Labs Backpack");
        Assert.assertEquals(cart.getItemNames().size(), 1);
        Assert.assertFalse(cart.getItemNames().contains("Sauce Labs Backpack"));
    }

    @Test(description = "TC-014: Cart contents persist when continuing shopping")
    public void testCartPersistence() {
        ProductsPage products = loginAsStandard()
                .addToCart("Sauce Labs Fleece Jacket")
                .goToCart()
                .continueShopping();
        Assert.assertEquals(products.getCartCount(), 1, "Badge should persist after navigating back");
    }
}
