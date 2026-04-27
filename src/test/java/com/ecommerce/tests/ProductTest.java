package com.ecommerce.tests;

import com.ecommerce.base.BaseTest;
import com.ecommerce.listeners.TestListener;
import com.ecommerce.pages.HomePage;
import com.ecommerce.pages.LoginPage;
import com.ecommerce.pages.ProductPage;
import com.ecommerce.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Test class for Product browsing functionality.
 */
public class ProductTest extends BaseTest {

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

    @Test(description = "Verify products are displayed on the home page")
    public void testProductsAreDisplayed() {
        TestListener.logStep("Verify products are listed");
        int count = homePage.getProductCount();
        Assert.assertTrue(count > 0, "Products should be listed on the page");
        TestListener.logPass("Found " + count + " products on the page");
        TestListener.logScreenshot(driver, "Products listing");
    }

    @Test(description = "Verify clicking a product opens its detail page")
    public void testProductDetailNavigation() {
        TestListener.logStep("Navigate to product detail");
        ProductPage productPage = homePage.clickProduct(0);

        String productName = productPage.getProductName();
        Assert.assertNotNull(productName, "Product name should be visible");
        Assert.assertFalse(productName.isEmpty(), "Product name should not be empty");
        TestListener.logPass("Product detail opened: " + productName);
        TestListener.logScreenshot(driver, "Product detail page");
    }

    @Test(description = "Verify product detail page shows price and description")
    public void testProductDetailContent() {
        TestListener.logStep("Verify product detail content");
        ProductPage productPage = homePage.clickProduct(0);

        Assert.assertFalse(productPage.getProductDescription().isEmpty(), "Description should be present");
        Assert.assertTrue(productPage.getProductPrice().contains("$"), "Price should contain dollar sign");
        TestListener.logPass("Product has description and price: " + productPage.getProductPrice());
        TestListener.logScreenshot(driver, "Product detail content");
    }

    @Test(description = "Verify navigating back from product detail to products list")
    public void testBackToProducts() {
        TestListener.logStep("Navigate back from product detail");
        ProductPage productPage = homePage.clickProduct(0);
        HomePage returnedHome = productPage.goBackToProducts();

        Assert.assertTrue(returnedHome.isOnHomePage(), "Should return to the Products page");
        TestListener.logPass("Successfully navigated back to Products page");
        TestListener.logScreenshot(driver, "Back to products");
    }
}
