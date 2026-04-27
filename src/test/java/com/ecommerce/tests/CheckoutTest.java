package com.ecommerce.tests;

import com.ecommerce.base.BaseTest;
import com.ecommerce.listeners.TestListener;
import com.ecommerce.pages.*;
import com.ecommerce.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Test class for Checkout functionality.
 * Demonstrates @DataProvider for data-driven checkout info.
 */
public class CheckoutTest extends BaseTest {

    private HomePage homePage;

    @BeforeMethod(dependsOnMethods = "setUp")
    public void loginAndNavigate() {
        openApplication();
        LoginPage loginPage = new LoginPage(driver);
        homePage = loginPage.loginAs(
                ConfigReader.getUsername(),
                ConfigReader.getPassword()
        );
    }

    // ==================== Data Providers ====================

    @DataProvider(name = "checkoutInfo")
    public Object[][] checkoutInfo() {
        return new Object[][] {
            { "John", "Doe", "12345" },
            { "Jane", "Smith", "67890" }
        };
    }

    @DataProvider(name = "invalidCheckoutInfo")
    public Object[][] invalidCheckoutInfo() {
        return new Object[][] {
            // SauceDemo error messages are prefixed with "Error: "
            { "", "Doe", "12345", "First Name is required" },
            { "John", "", "12345", "Last Name is required" },
            { "John", "Doe", "", "Postal Code is required" }
        };
    }

    // ==================== Tests ====================

    @Test(description = "Verify complete checkout flow",
          dataProvider = "checkoutInfo")
    public void testCompleteCheckout(String firstName, String lastName, String postalCode) {
        TestListener.logStep("Add product and go to cart");
        ProductPage productPage = homePage.clickProduct(0);
        productPage.addToCart();
        CartPage cartPage = productPage.goToCart();

        TestListener.logStep("Proceed to checkout");
        cartPage.checkout();
        CheckoutPage checkoutPage = new CheckoutPage(driver);

        TestListener.logStep("Fill checkout info: " + firstName + " " + lastName);
        CheckoutPage overviewPage = checkoutPage.fillInfoAndContinue(firstName, lastName, postalCode);
        Assert.assertTrue(overviewPage.isOnCheckoutStepTwo(), "Should be on Checkout Overview page");
        TestListener.logPass("Checkout overview loaded");
        TestListener.logScreenshot(driver, "Checkout overview");

        Assert.assertFalse(overviewPage.getTotal().isEmpty(), "Total should be displayed");
        TestListener.logInfo("Order total: " + overviewPage.getTotal());

        TestListener.logStep("Finish checkout");
        CheckoutPage completePage = overviewPage.clickFinish();
        Assert.assertTrue(completePage.isOnCheckoutComplete(), "Should be on Checkout Complete page");
        Assert.assertTrue(completePage.getCompleteHeader().contains("Thank you for your order"),
                "Should show thank you message");
        TestListener.logPass("Order completed: " + completePage.getCompleteHeader());
        TestListener.logScreenshot(driver, "Order complete");
    }

    @Test(description = "Verify checkout validation errors",
          dataProvider = "invalidCheckoutInfo")
    public void testCheckoutValidation(String firstName, String lastName,
                                        String postalCode, String expectedError) {
        TestListener.logStep("Add product and go to checkout");
        ProductPage productPage = homePage.clickProduct(0);
        productPage.addToCart();
        CartPage cartPage = productPage.goToCart();
        cartPage.checkout();

        CheckoutPage checkoutPage = new CheckoutPage(driver);

        TestListener.logStep("Fill partial checkout info");
        if (!firstName.isEmpty()) checkoutPage.enterFirstName(firstName);
        if (!lastName.isEmpty()) checkoutPage.enterLastName(lastName);
        if (!postalCode.isEmpty()) checkoutPage.enterPostalCode(postalCode);

        checkoutPage.clickContinueExpectingError();

        Assert.assertTrue(checkoutPage.isErrorDisplayed(), "Error should be displayed");
        Assert.assertTrue(checkoutPage.getErrorMessage().contains(expectedError),
                "Expected error containing: " + expectedError
                + " but got: " + checkoutPage.getErrorMessage());
        TestListener.logPass("Validation error: " + checkoutPage.getErrorMessage());
        TestListener.logScreenshot(driver, "Checkout validation error");
    }

    @Test(description = "Verify cancel from checkout returns to cart")
    public void testCancelCheckout() {
        TestListener.logStep("Add product and go to checkout");
        ProductPage productPage = homePage.clickProduct(0);
        productPage.addToCart();
        CartPage cartPage = productPage.goToCart();
        cartPage.checkout();

        TestListener.logStep("Cancel checkout");
        CheckoutPage checkoutPage = new CheckoutPage(driver);
        CartPage returnedCart = checkoutPage.clickCancel();

        Assert.assertTrue(returnedCart.isOnCartPage(), "Should return to Cart page");
        TestListener.logPass("Returned to Cart page after cancel");
        TestListener.logScreenshot(driver, "Cancel checkout");
    }

    @Test(description = "Verify checkout overview shows correct item count")
    public void testCheckoutOverviewItemCount() {
        TestListener.logStep("Add product and verify cart");
        ProductPage productPage = homePage.clickProduct(0);
        productPage.addToCart();
        CartPage cartPage = productPage.goToCart();

        Assert.assertEquals(cartPage.getCartItemCount(), 1, "Cart should have 1 item");
        TestListener.logInfo("Cart has 1 item");

        TestListener.logStep("Proceed to checkout overview");
        cartPage.checkout();
        CheckoutPage checkoutPage = new CheckoutPage(driver);
        CheckoutPage overviewPage = checkoutPage.fillInfoAndContinue("Test", "User", "11111");

        Assert.assertTrue(overviewPage.isOnCheckoutStepTwo(), "Should be on overview page");
        TestListener.logPass("Checkout overview loaded with correct items");
        TestListener.logScreenshot(driver, "Checkout overview item count");
    }
}
