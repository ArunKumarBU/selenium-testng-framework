package com.swaglabs.pages;

import com.swaglabs.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** CheckoutPage - covers checkout step one (info), step two (overview) and completion. */
public class CheckoutPage extends BasePage {

    private final By firstName = By.id("first-name");
    private final By lastName = By.id("last-name");
    private final By postalCode = By.id("postal-code");
    private final By continueBtn = By.id("continue");
    private final By finishBtn = By.id("finish");
    private final By errorMsg = By.cssSelector("h3[data-test='error']");
    private final By itemTotal = By.className("summary_subtotal_label");
    private final By tax = By.className("summary_tax_label");
    private final By total = By.className("summary_total_label");
    private final By completeHeader = By.className("complete-header");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    /** Fills buyer information and continues to the overview step. */
    public CheckoutPage fillInformation(String first, String last, String zip) {
        type(firstName, first);
        type(lastName, last);
        type(postalCode, zip);
        click(continueBtn);
        return this;
    }

    /** Clicks Continue without filling (for validation tests). */
    public CheckoutPage continueWithoutInfo() {
        click(continueBtn);
        return this;
    }

    /** Validation error text on the info step. */
    public String getErrorMessage() {
        return getText(errorMsg);
    }

    /** Extracts a dollar amount from a summary label like "Item total: $39.98". */
    private double amountFrom(By locator) {
        String text = getText(locator);
        return Double.parseDouble(text.substring(text.indexOf('$') + 1));
    }

    public double getItemTotal() { return amountFrom(itemTotal); }
    public double getTax()       { return amountFrom(tax); }
    public double getTotal()     { return amountFrom(total); }

    /** Completes the order. */
    public CheckoutPage finish() {
        click(finishBtn);
        return this;
    }

    /** Confirmation header text, e.g. "Thank you for your order!". */
    public String getConfirmationMessage() {
        return getText(completeHeader);
    }
}
