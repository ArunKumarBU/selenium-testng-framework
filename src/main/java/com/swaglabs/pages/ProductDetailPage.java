package com.swaglabs.pages;

import com.swaglabs.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** ProductDetailPage - Page Object for a single product's detail view. */
public class ProductDetailPage extends BasePage {

    private final By name = By.className("inventory_details_name");
    private final By price = By.className("inventory_details_price");
    private final By addBtn = By.cssSelector("button[id^='add-to-cart']");
    private final By backBtn = By.id("back-to-products");

    public ProductDetailPage(WebDriver driver) {
        super(driver);
    }

    /** Product name shown on the detail page. */
    public String getName() {
        return getText(name);
    }

    /** Product price shown on the detail page. */
    public String getPrice() {
        return getText(price);
    }

    /** Adds the product to cart from the detail page. */
    public ProductDetailPage addToCart() {
        click(addBtn);
        return this;
    }

    /** Returns to the catalog. */
    public ProductsPage backToProducts() {
        click(backBtn);
        return new ProductsPage(driver);
    }
}
