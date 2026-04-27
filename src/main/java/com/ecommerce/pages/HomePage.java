package com.ecommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object for the Products / Home page (after login).
 * Target: https://www.saucedemo.com/inventory.html
 */
public class HomePage extends BasePage {

    // --- Locators ---

    @FindBy(css = "[data-test='title']")
    private WebElement pageTitle;

    @FindBy(css = "[data-test='inventory-item']")
    private List<WebElement> productItems;

    @FindBy(className = "shopping_cart_link")
    private WebElement cartIcon;

    @FindBy(className = "shopping_cart_badge")
    private WebElement cartBadge;

    @FindBy(id = "react-burger-menu-btn")
    private WebElement menuButton;

    @FindBy(id = "logout_sidebar_link")
    private WebElement logoutLink;

    @FindBy(className = "product_sort_container")
    private WebElement sortDropdown;

    // --- Constructor ---

    public HomePage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='inventory-container'],.inventory_list,[data-test='title']")));
        handlePageLoad();
    }

    // --- Actions ---

    public String getPageTitle() {
        wait.until(ExpectedConditions.visibilityOf(pageTitle));
        return pageTitle.getText();
    }

    public int getProductCount() {
        wait.until(ExpectedConditions.visibilityOfAllElements(productItems));
        return productItems.size();
    }

    public ProductPage clickProduct(int index) {
        wait.until(ExpectedConditions.visibilityOfAllElements(productItems));
        dismissAnyPopup();
        productItems.get(index).findElement(
                By.className("inventory_item_name")).click();
        return new ProductPage(driver);
    }

    public CartPage goToCart() {
        dismissAnyPopup();
        wait.until(ExpectedConditions.elementToBeClickable(cartIcon)).click();
        return new CartPage(driver);
    }

    public String getCartItemCount() {
        try {
            return cartBadge.getText();
        } catch (org.openqa.selenium.NoSuchElementException e) {
            return "0";
        }
    }

    public void logout() {
        dismissAnyPopup();
        wait.until(ExpectedConditions.elementToBeClickable(menuButton)).click();
        wait.until(ExpectedConditions.elementToBeClickable(logoutLink)).click();
    }

    // --- Verifications ---

    public boolean isOnHomePage() {
        try {
            wait.until(ExpectedConditions.visibilityOf(pageTitle));
            return pageTitle.getText().equalsIgnoreCase("Products");
        } catch (Exception e) {
            return false;
        }
    }
}
