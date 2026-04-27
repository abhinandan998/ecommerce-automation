package com.ecommerce.tests;

import com.ecommerce.base.BaseTest;
import com.ecommerce.listeners.TestListener;
import com.ecommerce.pages.HomePage;
import com.ecommerce.pages.LoginPage;
import com.ecommerce.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Test class for Login functionality.
 * Demonstrates @DataProvider for data-driven testing.
 */
public class LoginTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod(dependsOnMethods = "setUp")
    public void navigateToLogin() {
        openApplication();
        loginPage = new LoginPage(driver);
    }

    // ==================== Data Providers ====================

    @DataProvider(name = "validCredentials")
    public Object[][] validCredentials() {
        return new Object[][] {
            { "standard_user", "secret_sauce" },
            { "visual_user", "secret_sauce" }
        };
    }

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][] {
            // SauceDemo error messages are prefixed with "Epic sadface: "
            { "invalid_user", "wrong_password", "do not match any user in this service" },
            { "locked_out_user", "secret_sauce", "this user has been locked out" }
        };
    }

    @DataProvider(name = "emptyFieldData")
    public Object[][] emptyFieldData() {
        return new Object[][] {
            { "", "some_password", "Username is required" },
            { "some_user", "", "Password is required" },
            { "", "", "Username is required" }
        };
    }

    // ==================== Tests ====================

    @Test(description = "Verify successful login with valid credentials",
          dataProvider = "validCredentials")
    public void testValidLogin(String username, String password) {
        TestListener.logStep("Login with valid credentials: " + username);
        HomePage homePage = loginPage.loginAs(username, password);
        Assert.assertTrue(homePage.isOnHomePage(),
                "User should land on the Products page after login with: " + username);
        TestListener.logPass("Successfully logged in as: " + username);
        TestListener.logScreenshot(driver, "After valid login");
    }

    @Test(description = "Verify error message with invalid credentials",
          dataProvider = "invalidCredentials")
    public void testInvalidLogin(String username, String password, String expectedError) {
        TestListener.logStep("Attempt login with invalid credentials: " + username);
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.clickLoginExpectingError();

        Assert.assertTrue(loginPage.isErrorDisplayed(), "Error message should be displayed");
        Assert.assertTrue(loginPage.getErrorMessage().contains(expectedError),
                "Expected error containing: " + expectedError
                + " but got: " + loginPage.getErrorMessage());
        TestListener.logPass("Correct error displayed: " + loginPage.getErrorMessage());
        TestListener.logScreenshot(driver, "Invalid login error");
    }

    @Test(description = "Verify error for empty fields",
          dataProvider = "emptyFieldData")
    public void testEmptyFields(String username, String password, String expectedError) {
        TestListener.logStep("Test empty field validation");
        if (!username.isEmpty()) {
            loginPage.enterUsername(username);
            TestListener.logInfo("Entered username: " + username);
        }
        if (!password.isEmpty()) {
            loginPage.enterPassword(password);
            TestListener.logInfo("Entered password: ****");
        }
        loginPage.clickLoginExpectingError();

        Assert.assertTrue(loginPage.isErrorDisplayed(), "Error message should be displayed");
        Assert.assertTrue(loginPage.getErrorMessage().contains(expectedError),
                "Expected error containing: " + expectedError
                + " but got: " + loginPage.getErrorMessage());
        TestListener.logPass("Validation error shown: " + loginPage.getErrorMessage());
        TestListener.logScreenshot(driver, "Empty field validation");
    }

    @Test(description = "Verify login using config file credentials")
    public void testLoginFromConfig() {
        TestListener.logStep("Login using config file credentials");
        HomePage homePage = loginPage.loginAs(
                ConfigReader.getUsername(),
                ConfigReader.getPassword()
        );
        Assert.assertTrue(homePage.isOnHomePage(),
                "User should land on the Products page after login");
        TestListener.logPass("Config-based login successful");
        TestListener.logScreenshot(driver, "Config login success");
    }
}
