package com.ecommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object for the Shopping Cart page.
 */
public class CartPage extends BasePage {

    // --- Locators ---

    @FindBy(css = "[data-test='title']")
    private WebElement pageTitle;

    @FindBy(className = "cart_item")
    private List<WebElement> cartItems;

    @FindBy(id = "continue-shopping")
    private WebElement continueShoppingButton;

    @FindBy(id = "checkout")
    private WebElement checkoutButton;

    // --- Constructor ---

    public CartPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='title'],.title")));
        handlePageLoad();
    }

    // --- Actions ---

    public String getPageTitle() {
        wait.until(ExpectedConditions.visibilityOf(pageTitle));
        return pageTitle.getText();
    }

    public int getCartItemCount() {
        try { Thread.sleep(500); } catch (InterruptedException ignored) {}
        return cartItems.size();
    }

    public String getItemName(int index) {
        return cartItems.get(index)
                .findElement(By.className("inventory_item_name"))
                .getText();
    }

    public CartPage removeItem(int index) {
        dismissAnyPopup();
        cartItems.get(index)
                .findElement(By.cssSelector("button[id^='remove']"))
                .click();
        try { Thread.sleep(500); } catch (InterruptedException ignored) {}
        PageFactory.initElements(driver, this);
        return this;
    }

    public HomePage continueShopping() {
        dismissAnyPopup();
        wait.until(ExpectedConditions.elementToBeClickable(continueShoppingButton)).click();
        return new HomePage(driver);
    }

    public void checkout() {
        dismissAnyPopup();
        wait.until(ExpectedConditions.elementToBeClickable(checkoutButton)).click();
    }

    // --- Verifications ---

    public boolean isCartEmpty() {
        PageFactory.initElements(driver, this);
        return cartItems.isEmpty();
    }

    public boolean isOnCartPage() {
        try {
            wait.until(ExpectedConditions.visibilityOf(pageTitle));
            return pageTitle.getText().equalsIgnoreCase("Your Cart");
        } catch (Exception e) {
            return false;
        }
    }
}
