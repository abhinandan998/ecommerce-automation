package com.ecommerce.tests;

import com.ecommerce.base.BaseTest;
import com.ecommerce.listeners.TestListener;
import com.ecommerce.pages.*;
import com.ecommerce.utils.ConfigReader;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Set;

/**
 * Full End-to-End test covering:
 * 1. Login and store session in cookies
 * 2. Browse products in a new tab (reusing cookies)
 * 3. Add to cart in a new tab (reusing cookies)
 * 4. Checkout in a new tab (reusing cookies)
 * 5. Verify order completion
 * 6. Close all tabs and quit browser
 *
 * Each step is logged into the Extent Report with embedded screenshots.
 */
public class E2EFullFlowTest extends BaseTest {

    @Test(description = "Full E2E: Login → Cookies → New Tabs → Cart → Checkout → Close All")
    public void testFullE2EFlowWithCookiesAndTabs() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // ============================================================
        // STEP 1: Login and capture cookies
        // ============================================================
        TestListener.logStep("STEP 1: Login and store session cookies");
        openApplication();
        LoginPage loginPage = new LoginPage(driver);
        HomePage homePage = loginPage.loginAs(
                ConfigReader.getUsername(),
                ConfigReader.getPassword()
        );
        Assert.assertTrue(homePage.isOnHomePage(), "Should be on Products page after login");
        TestListener.logPass("Login successful — landed on Products page");
        TestListener.logScreenshot(driver, "After Login — Products Page");

        // Capture all cookies after login
        Set<Cookie> loginCookies = driver.manage().getCookies();
        TestListener.logInfo("Cookies captured after login: " + loginCookies.size());
        for (Cookie cookie : loginCookies) {
            TestListener.logInfo("  Cookie: " + cookie.getName() + " = " + cookie.getValue());
        }

        // Store login tab handle (used implicitly — it's tabs.get(0) when closing all tabs)
        driver.getWindowHandle();

        // ============================================================
        // STEP 2: Open Product page in a NEW TAB with cookies
        // ============================================================
        TestListener.logStep("STEP 2: Open Product page in a new tab (cookies carry session)");
        openNewTab();
        ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
        String productTab = tabs.get(tabs.size() - 1);
        driver.switchTo().window(productTab);

        driver.get(ConfigReader.getBaseUrl() + "/inventory.html");
        waitForPageLoad(wait);
        dismissPopups();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='title'],.title")));
        String pageTitle = driver.findElement(By.cssSelector("[data-test='title'],.title")).getText();
        Assert.assertEquals(pageTitle, "Products", "Should see Products page in new tab (session via cookies)");
        TestListener.logPass("Products page loaded in new tab — session preserved via cookies");

        // Get product info and save to cookies
        WebElement firstProduct = driver.findElements(By.cssSelector("[data-test='inventory-item'],.inventory_item")).get(0);
        String productName = firstProduct.findElement(By.className("inventory_item_name")).getText();
        String productPrice = firstProduct.findElement(By.cssSelector("[data-test='inventory-item-price'],.inventory_item_price")).getText();

        driver.manage().addCookie(new Cookie("selected_product_name", productName.replaceAll("[^a-zA-Z0-9]", "_")));
        driver.manage().addCookie(new Cookie("selected_product_price", productPrice.replaceAll("[^0-9.]", "")));
        TestListener.logInfo("Product selected: " + productName + " | Price: " + productPrice);
        TestListener.logInfo("Product data saved to cookies");

        // Add to cart
        firstProduct.findElement(By.cssSelector("button[data-test^='add-to-cart']")).click();
        String cartBadge = driver.findElement(By.className("shopping_cart_badge")).getText();
        Assert.assertEquals(cartBadge, "1", "Cart badge should show 1 item");
        TestListener.logPass("Product added to cart — badge shows: " + cartBadge);
        TestListener.logScreenshot(driver, "After adding product to cart");

        // ============================================================
        // STEP 3: Open Cart page in ANOTHER NEW TAB
        // ============================================================
        TestListener.logStep("STEP 3: Open Cart page in a new tab");
        openNewTab();
        tabs = new ArrayList<>(driver.getWindowHandles());
        String cartTab = tabs.get(tabs.size() - 1);
        driver.switchTo().window(cartTab);

        driver.get(ConfigReader.getBaseUrl() + "/cart.html");
        waitForPageLoad(wait);
        dismissPopups();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='title'],.title")));
        String cartTitle = driver.findElement(By.cssSelector("[data-test='title'],.title")).getText();
        Assert.assertEquals(cartTitle, "Your Cart", "Should be on Cart page in new tab");

        int cartItemCount = driver.findElements(By.className("cart_item")).size();
        Assert.assertEquals(cartItemCount, 1, "Cart should have 1 item");
        TestListener.logPass("Cart page loaded in new tab — items: " + cartItemCount);

        // Verify cookie persistence
        Cookie savedProduct = driver.manage().getCookieNamed("selected_product_name");
        Assert.assertNotNull(savedProduct, "Product name cookie should exist");
        TestListener.logInfo("Cookie verified — selected_product_name: " + savedProduct.getValue());

        // Save cart state
        driver.manage().addCookie(new Cookie("cart_item_count", String.valueOf(cartItemCount)));
        driver.manage().addCookie(new Cookie("cart_verified", "true"));
        TestListener.logInfo("Cart state saved to cookies");
        TestListener.logScreenshot(driver, "Cart page with item");

        // Proceed to checkout
        wait.until(ExpectedConditions.elementToBeClickable(By.id("checkout"))).click();

        // ============================================================
        // STEP 4: Checkout in ANOTHER NEW TAB
        // ============================================================
        TestListener.logStep("STEP 4: Complete Checkout in a new tab");
        openNewTab();
        tabs = new ArrayList<>(driver.getWindowHandles());
        String checkoutTab = tabs.get(tabs.size() - 1);
        driver.switchTo().window(checkoutTab);

        driver.get(ConfigReader.getBaseUrl() + "/checkout-step-one.html");
        waitForPageLoad(wait);
        dismissPopups();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("first-name")));

        // Fill checkout info
        driver.findElement(By.id("first-name")).sendKeys("Test");
        driver.findElement(By.id("last-name")).sendKeys("User");
        driver.findElement(By.id("postal-code")).sendKeys("12345");

        driver.manage().addCookie(new Cookie("checkout_firstname", "Test"));
        driver.manage().addCookie(new Cookie("checkout_lastname", "User"));
        driver.manage().addCookie(new Cookie("checkout_postal", "12345"));
        TestListener.logInfo("Checkout info filled: Test User, 12345");
        TestListener.logInfo("Checkout data saved to cookies");
        TestListener.logScreenshot(driver, "Checkout Step 1 — Info filled");

        // Continue to overview
        wait.until(ExpectedConditions.elementToBeClickable(By.id("continue"))).click();
        waitForPageLoad(wait);
        dismissPopups();

        wait.until(ExpectedConditions.urlContains("checkout-step-two"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='title'],.title")));
        String overviewTitle = driver.findElement(By.cssSelector("[data-test='title'],.title")).getText();
        Assert.assertEquals(overviewTitle, "Checkout: Overview", "Should be on Checkout Overview");
        TestListener.logPass("Checkout Overview page loaded");

        String totalText = driver.findElement(By.cssSelector("[data-test='total-label'],.summary_total_label")).getText();
        driver.manage().addCookie(new Cookie("order_total", totalText.replaceAll("[^0-9.]", "")));
        TestListener.logInfo("Order total: " + totalText);
        TestListener.logScreenshot(driver, "Checkout Step 2 — Overview");

        // Finish order
        wait.until(ExpectedConditions.elementToBeClickable(By.id("finish"))).click();
        waitForPageLoad(wait);
        dismissPopups();

        // ============================================================
        // STEP 5: Verify order completion
        // ============================================================
        TestListener.logStep("STEP 5: Verify order completion");
        wait.until(ExpectedConditions.urlContains("checkout-complete"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("complete-header")));

        String completeHeader = driver.findElement(By.className("complete-header")).getText();
        Assert.assertTrue(completeHeader.contains("Thank you for your order"),
                "Should show order confirmation. Got: " + completeHeader);
        TestListener.logPass("Order confirmed: " + completeHeader);

        driver.manage().addCookie(new Cookie("order_status", "completed"));
        driver.manage().addCookie(new Cookie("order_timestamp", String.valueOf(System.currentTimeMillis())));
        TestListener.logInfo("Order status and timestamp saved to cookies");
        TestListener.logScreenshot(driver, "Order Complete — Confirmation Page");

        // ============================================================
        // STEP 6: Print all cookies
        // ============================================================
        TestListener.logStep("STEP 6: All stored cookies (session data)");
        Set<Cookie> allCookies = driver.manage().getCookies();
        TestListener.logInfo("Total cookies stored: " + allCookies.size());
        StringBuilder cookieLog = new StringBuilder();
        for (Cookie cookie : allCookies) {
            cookieLog.append(cookie.getName()).append(" = ").append(cookie.getValue()).append("<br>");
        }
        TestListener.logInfo(cookieLog.toString());

        // ============================================================
        // STEP 7: Close all tabs
        // ============================================================
        TestListener.logStep("STEP 7: Closing all tabs and quitting browser");
        tabs = new ArrayList<>(driver.getWindowHandles());
        TestListener.logInfo("Open tabs before closing: " + tabs.size());

        for (int i = tabs.size() - 1; i >= 0; i--) {
            driver.switchTo().window(tabs.get(i));
            String tabTitle = driver.getTitle();
            if (i > 0) {
                driver.close();
                TestListener.logInfo("Closed tab " + (i + 1) + ": " + tabTitle);
            }
        }

        tabs = new ArrayList<>(driver.getWindowHandles());
        if (!tabs.isEmpty()) {
            driver.switchTo().window(tabs.get(0));
        }

        TestListener.logPass("All tabs closed. Browser will quit via tearDown().");
        TestListener.logInfo("E2E Flow: Login → Product (new tab) → Cart (new tab) → Checkout (new tab) → Order Complete → Close All");
    }

    // ==================== Helper Methods ====================

    private void openNewTab() {
        ((JavascriptExecutor) driver).executeScript("window.open('about:blank','_blank');");
        try { Thread.sleep(500); } catch (InterruptedException ignored) {}
    }

    private void waitForPageLoad(WebDriverWait wait) {
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
        wait.until(webDriver ->
                ((JavascriptExecutor) webDriver).executeScript("return document.readyState").equals("complete"));
    }

    private void dismissPopups() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(1));
            shortWait.until(ExpectedConditions.alertIsPresent());
            driver.switchTo().alert().accept();
        } catch (Exception e) { /* no alert */ }

        String[] buttonTexts = {"OK", "Got it", "Accept", "No thanks", "Dismiss", "Close"};
        for (String text : buttonTexts) {
            try {
                driver.manage().timeouts().implicitlyWait(Duration.ofMillis(300));
                WebElement btn = driver.findElement(By.xpath("//button[normalize-space()='" + text + "']"));
                if (btn.isDisplayed()) btn.click();
            } catch (Exception e) { /* not found */ }
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }
}
