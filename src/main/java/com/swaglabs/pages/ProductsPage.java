package com.swaglabs.pages;

import com.swaglabs.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** ProductsPage - Page Object for the inventory/catalog screen. */
public class ProductsPage extends BasePage {

    private final By title = By.className("title");
    private final By productNames = By.className("inventory_item_name");
    private final By productPrices = By.className("inventory_item_price");
    private final By sortDropdown = By.className("product_sort_container");
    private final By cartBadge = By.className("shopping_cart_badge");
    private final By cartLink = By.className("shopping_cart_link");
    private final By burgerMenu = By.id("react-burger-menu-btn");
    private final By logoutLink = By.id("logout_sidebar_link");

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    /** True when the "Products" title is visible. */
    public boolean isAt() {
        return isDisplayed(title) && getText(title).equals("Products");
    }

    /** Adds a product to the cart by its display name (locator built dynamically). */
    public ProductsPage addToCart(String productName) {
        String id = "add-to-cart-" + productName.toLowerCase().replace(" ", "-");
        click(By.id(id));
        return this;
    }

    /** Removes a product from the cart from the catalog screen. */
    public ProductsPage removeFromCart(String productName) {
        String id = "remove-" + productName.toLowerCase().replace(" ", "-");
        click(By.id(id));
        return this;
    }

    /** Returns the number shown on the cart badge; 0 if badge absent. */
    public int getCartCount() {
        return isDisplayed(cartBadge) ? Integer.parseInt(getText(cartBadge)) : 0;
    }

    /** Selects a sort option, e.g. "Price (low to high)". */
    public ProductsPage sortBy(String visibleText) {
        new Select(driver.findElement(sortDropdown)).selectByVisibleText(visibleText);
        return this;
    }

    /** Returns all product names currently displayed, in order. */
    public List<String> getProductNames() {
        return getElements(productNames).stream().map(e -> e.getText()).toList();
    }

    /** Returns all prices as doubles, in display order. */
    public List<Double> getProductPrices() {
        return getElements(productPrices).stream()
                .map(e -> Double.parseDouble(e.getText().replace("$", ""))).toList();
    }

    /** Opens a product's detail page by clicking its name. */
    public ProductDetailPage openProduct(String productName) {
        getElements(productNames).stream()
                .filter(e -> e.getText().equals(productName))
                .findFirst().orElseThrow().click();
        return new ProductDetailPage(driver);
    }

    /** Navigates to the cart. */
    public CartPage goToCart() {
        click(cartLink);
        return new CartPage(driver);
    }

    /** Logs out via the burger menu and returns the LoginPage. */
    public LoginPage logout() {
        click(burgerMenu);
        click(logoutLink);
        return new LoginPage(driver);
    }
}
