package com.swaglabs.pages;

import com.swaglabs.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/** CartPage - Page Object for the shopping cart screen. */
public class CartPage extends BasePage {

    private final By itemNames = By.className("inventory_item_name");
    private final By checkoutBtn = By.id("checkout");
    private final By continueShoppingBtn = By.id("continue-shopping");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    /** Names of all items currently in the cart. */
    public List<String> getItemNames() {
        return getElements(itemNames).stream().map(e -> e.getText()).toList();
    }

    /** Removes an item from within the cart. */
    public CartPage removeItem(String productName) {
        String id = "remove-" + productName.toLowerCase().replace(" ", "-");
        click(By.id(id));
        return this;
    }

    /** True when the cart contains no items. */
    public boolean isEmpty() {
        return driver.findElements(itemNames).isEmpty();
    }

    /** Proceeds to the checkout information step. */
    public CheckoutPage checkout() {
        click(checkoutBtn);
        return new CheckoutPage(driver);
    }

    /** Returns to the product catalog. */
    public ProductsPage continueShopping() {
        click(continueShoppingBtn);
        return new ProductsPage(driver);
    }
}
