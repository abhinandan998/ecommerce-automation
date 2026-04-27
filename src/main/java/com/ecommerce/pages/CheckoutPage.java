package com.ecommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for the Checkout pages (Step One, Step Two, Complete).
 * Target: https://www.saucedemo.com/checkout-step-one.html
 */
public class CheckoutPage extends BasePage {

    // --- Step One: Your Information ---

    @FindBy(id = "first-name")
    private WebElement firstNameField;

    @FindBy(id = "last-name")
    private WebElement lastNameField;

    @FindBy(id = "postal-code")
    private WebElement postalCodeField;

    @FindBy(id = "continue")
    private WebElement continueButton;

    @FindBy(id = "cancel")
    private WebElement cancelButton;

    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;

    // --- Step Two: Overview ---

    @FindBy(css = "[data-test='title']")
    private WebElement pageTitle;

    @FindBy(className = "summary_subtotal_label")
    private WebElement subtotalLabel;

    @FindBy(className = "summary_tax_label")
    private WebElement taxLabel;

    @FindBy(css = "[data-test='total-label']")
    private WebElement totalLabel;

    @FindBy(id = "finish")
    private WebElement finishButton;

    // --- Complete ---

    @FindBy(className = "complete-header")
    private WebElement completeHeader;

    @FindBy(className = "complete-text")
    private WebElement completeText;

    @FindBy(id = "back-to-products")
    private WebElement backHomeButton;

    // --- Constructor ---

    public CheckoutPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='title'],.title")));
        handlePageLoad();
    }

    // --- Step One Actions ---

    public CheckoutPage enterFirstName(String firstName) {
        dismissAnyPopup();
        wait.until(ExpectedConditions.visibilityOf(firstNameField));
        firstNameField.clear();
        firstNameField.sendKeys(firstName);
        return this;
    }

    public CheckoutPage enterLastName(String lastName) {
        dismissAnyPopup();
        wait.until(ExpectedConditions.visibilityOf(lastNameField));
        lastNameField.clear();
        lastNameField.sendKeys(lastName);
        return this;
    }

    public CheckoutPage enterPostalCode(String postalCode) {
        dismissAnyPopup();
        wait.until(ExpectedConditions.visibilityOf(postalCodeField));
        postalCodeField.clear();
        postalCodeField.sendKeys(postalCode);
        return this;
    }

    /**
     * Fill all checkout info fields and continue to overview.
     */
    public CheckoutPage fillInfoAndContinue(String firstName, String lastName, String postalCode) {
        enterFirstName(firstName);
        enterLastName(lastName);
        enterPostalCode(postalCode);
        dismissAnyPopup();
        wait.until(ExpectedConditions.elementToBeClickable(continueButton)).click();
        wait.until(ExpectedConditions.urlContains("checkout-step-two"));
        return new CheckoutPage(driver);
    }

    public CheckoutPage clickContinue() {
        dismissAnyPopup();
        wait.until(ExpectedConditions.elementToBeClickable(continueButton)).click();
        return new CheckoutPage(driver);
    }

    public CheckoutPage clickContinueExpectingError() {
        dismissAnyPopup();
        wait.until(ExpectedConditions.elementToBeClickable(continueButton)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='error']")));
        return this;
    }

    public CartPage clickCancel() {
        dismissAnyPopup();
        wait.until(ExpectedConditions.elementToBeClickable(cancelButton)).click();
        return new CartPage(driver);
    }

    // --- Step Two Actions ---

    public String getPageTitle() {
        wait.until(ExpectedConditions.visibilityOf(pageTitle));
        return pageTitle.getText();
    }

    public String getSubtotal() {
        wait.until(ExpectedConditions.visibilityOf(subtotalLabel));
        return subtotalLabel.getText();
    }

    public String getTax() {
        wait.until(ExpectedConditions.visibilityOf(taxLabel));
        return taxLabel.getText();
    }

    public String getTotal() {
        wait.until(ExpectedConditions.visibilityOf(totalLabel));
        return totalLabel.getText();
    }

    public CheckoutPage clickFinish() {
        dismissAnyPopup();
        wait.until(ExpectedConditions.elementToBeClickable(finishButton)).click();
        wait.until(ExpectedConditions.urlContains("checkout-complete"));
        return new CheckoutPage(driver);
    }

    // --- Complete Actions ---

    public String getCompleteHeader() {
        wait.until(ExpectedConditions.visibilityOf(completeHeader));
        return completeHeader.getText();
    }

    public String getCompleteText() {
        wait.until(ExpectedConditions.visibilityOf(completeText));
        return completeText.getText();
    }

    public HomePage clickBackHome() {
        dismissAnyPopup();
        wait.until(ExpectedConditions.elementToBeClickable(backHomeButton)).click();
        return new HomePage(driver);
    }

    // --- Verifications ---

    public boolean isOnCheckoutStepOne() {
        try {
            wait.until(ExpectedConditions.urlContains("checkout-step-one"));
            return getPageTitle().equalsIgnoreCase("Checkout: Your Information");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isOnCheckoutStepTwo() {
        try {
            wait.until(ExpectedConditions.urlContains("checkout-step-two"));
            return getPageTitle().equalsIgnoreCase("Checkout: Overview");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isOnCheckoutComplete() {
        try {
            wait.until(ExpectedConditions.urlContains("checkout-complete"));
            return getPageTitle().equalsIgnoreCase("Checkout: Complete!");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isErrorDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(errorMessage));
            return errorMessage.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getErrorMessage() {
        wait.until(ExpectedConditions.visibilityOf(errorMessage));
        return errorMessage.getText();
    }
}
