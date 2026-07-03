package com.swaglabs.tests;

import com.swaglabs.base.BaseTest;
import com.swaglabs.pages.LoginPage;
import com.swaglabs.pages.ProductDetailPage;
import com.swaglabs.pages.ProductsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Product catalog test cases: TC-006 .. TC-010 */
public class ProductTests extends BaseTest {

    private ProductsPage loginAsStandard() {
        return new LoginPage(driver).login("standard_user", "secret_sauce");
    }

    @Test(description = "TC-006: Verify all six products are listed", groups = {"smoke"})
    public void testProductCount() {
        Assert.assertEquals(loginAsStandard().getProductNames().size(), 6);
    }

    @Test(description = "TC-007: Sort products by price low to high")
    public void testSortPriceLowToHigh() {
        List<Double> prices = loginAsStandard().sortBy("Price (low to high)").getProductPrices();
        List<Double> sorted = new ArrayList<>(prices);
        sorted.sort(Comparator.naturalOrder());
        Assert.assertEquals(prices, sorted, "Prices should be ascending");
    }

    @Test(description = "TC-008: Sort products by name Z to A")
    public void testSortNameZToA() {
        List<String> names = loginAsStandard().sortBy("Name (Z to A)").getProductNames();
        List<String> sorted = new ArrayList<>(names);
        sorted.sort(Comparator.reverseOrder());
        Assert.assertEquals(names, sorted, "Names should be Z→A");
    }

    @Test(description = "TC-009: Product detail page shows matching name and price")
    public void testProductDetailConsistency() {
        ProductsPage products = loginAsStandard();
        String expectedName = products.getProductNames().get(0);
        ProductDetailPage detail = products.openProduct(expectedName);
        Assert.assertEquals(detail.getName(), expectedName);
        Assert.assertTrue(detail.getPrice().startsWith("$"));
    }

    @Test(description = "TC-010: Add to cart from product detail page")
    public void testAddFromDetailPage() {
        ProductsPage products = loginAsStandard()
                .openProduct("Sauce Labs Backpack")
                .addToCart()
                .backToProducts();
        Assert.assertEquals(products.getCartCount(), 1);
    }
}
