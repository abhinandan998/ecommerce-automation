package com.ecommerce.tests;

import com.ecommerce.base.BaseTest;
import com.ecommerce.listeners.TestListener;
import com.ecommerce.pages.CartPage;
import com.ecommerce.pages.HomePage;
import com.ecommerce.pages.LoginPage;
import com.ecommerce.pages.ProductPage;
import com.ecommerce.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Test class for Shopping Cart functionality.
 */
public class CartTest extends BaseTest {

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

    @Test(description = "Verify adding a product to cart from product detail page")
    public void testAddProductToCart() {
        TestListener.logStep("Add product to cart from detail page");
        ProductPage productPage = homePage.clickProduct(0);
        productPage.addToCart();
        TestListener.logInfo("Product added to cart");

        CartPage cartPage = productPage.goToCart();
        Assert.assertEquals(cartPage.getCartItemCount(), 1, "Cart should have 1 item");
        TestListener.logPass("Cart has 1 item");
        TestListener.logScreenshot(driver, "Product added to cart");
    }

    @Test(description = "Verify removing a product from the cart")
    public void testRemoveProductFromCart() {
        TestListener.logStep("Add then remove product from cart");
        ProductPage productPage = homePage.clickProduct(0);
        productPage.addToCart();
        CartPage cartPage = productPage.goToCart();
        TestListener.logInfo("Product in cart, now removing...");

        cartPage.removeItem(0);
        Assert.assertTrue(cartPage.isCartEmpty(), "Cart should be empty after removing the item");
        TestListener.logPass("Cart is empty after removal");
        TestListener.logScreenshot(driver, "Empty cart after removal");
    }

    @Test(description = "Verify cart badge updates when item is added")
    public void testCartBadgeCount() {
        TestListener.logStep("Verify cart badge count");
        ProductPage productPage = homePage.clickProduct(0);
        productPage.addToCart();
        HomePage returnedHome = productPage.goBackToProducts();

        Assert.assertEquals(returnedHome.getCartItemCount(), "1", "Cart badge should show 1");
        TestListener.logPass("Cart badge shows: " + returnedHome.getCartItemCount());
        TestListener.logScreenshot(driver, "Cart badge count");
    }

    @Test(description = "Verify continue shopping returns to products page")
    public void testContinueShopping() {
        TestListener.logStep("Continue shopping from cart");
        CartPage cartPage = homePage.goToCart();
        HomePage returnedHome = cartPage.continueShopping();

        Assert.assertTrue(returnedHome.isOnHomePage(), "Should return to Products page");
        TestListener.logPass("Returned to Products page");
        TestListener.logScreenshot(driver, "Continue shopping");
    }
}
