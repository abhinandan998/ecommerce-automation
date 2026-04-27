package com.ecommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for the individual Product detail page.
 */
public class ProductPage extends BasePage {

    // --- Locators ---

    @FindBy(css = "[data-test='inventory-item-name']")
    private WebElement productName;

    @FindBy(css = "[data-test='inventory-item-desc']")
    private WebElement productDescription;

    @FindBy(css = "[data-test='inventory-item-price']")
    private WebElement productPrice;

    @FindBy(css = "button[data-test^='add-to-cart']")
    private WebElement addToCartButton;

    @FindBy(css = "button[data-test^='remove']")
    private WebElement removeButton;

    @FindBy(id = "back-to-products")
    private WebElement backToProductsButton;

    @FindBy(className = "shopping_cart_link")
    private WebElement cartIcon;

    // --- Constructor ---

    public ProductPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='inventory-item-name'],.inventory_details_name")));
        handlePageLoad();
    }

    // --- Actions ---

    public String getProductName() {
        wait.until(ExpectedConditions.visibilityOf(productName));
        return productName.getText();
    }

    public String getProductDescription() {
        wait.until(ExpectedConditions.visibilityOf(productDescription));
        return productDescription.getText();
    }

    public String getProductPrice() {
        wait.until(ExpectedConditions.visibilityOf(productPrice));
        return productPrice.getText();
    }

    public ProductPage addToCart() {
        dismissAnyPopup();
        wait.until(ExpectedConditions.elementToBeClickable(addToCartButton)).click();
        return this;
    }

    public ProductPage removeFromCart() {
        dismissAnyPopup();
        wait.until(ExpectedConditions.elementToBeClickable(removeButton)).click();
        return this;
    }

    public HomePage goBackToProducts() {
        dismissAnyPopup();
        wait.until(ExpectedConditions.elementToBeClickable(backToProductsButton)).click();
        return new HomePage(driver);
    }

    public CartPage goToCart() {
        dismissAnyPopup();
        wait.until(ExpectedConditions.elementToBeClickable(cartIcon)).click();
        return new CartPage(driver);
    }
}
