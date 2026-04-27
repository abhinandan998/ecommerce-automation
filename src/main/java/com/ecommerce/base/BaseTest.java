package com.ecommerce.base;

import com.ecommerce.utils.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Base test class that handles browser setup and teardown.
 * Uses ThreadLocal for thread-safe parallel execution.
 * All test classes should extend this.
 */
public class BaseTest {

    /** Page wait time in seconds between actions (configurable). */
    protected static final int PAGE_WAIT_SECONDS = 2;

    /**
     * ThreadLocal ensures each parallel thread gets its own WebDriver instance.
     */
    private static ThreadLocal<WebDriver> threadDriver = new ThreadLocal<>();

    /**
     * Convenience accessor — use this in test classes and page objects.
     */
    protected WebDriver driver;

    /**
     * Returns the WebDriver instance (used by TestListener for screenshots).
     */
    public WebDriver getDriver() {
        return threadDriver.get();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        String browser = ConfigReader.getBrowser().toLowerCase();

        WebDriver webDriver;

        switch (browser) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--start-maximized");
                chromeOptions.addArguments("--disable-notifications");
                chromeOptions.addArguments("--disable-popup-blocking");

                // Disable Chrome Password Manager & "Change your password" popup
                chromeOptions.addArguments("--disable-save-password-bubble");
                Map<String, Object> prefs = new HashMap<>();
                prefs.put("credentials_enable_service", false);
                prefs.put("profile.password_manager_enabled", false);
                prefs.put("profile.password_manager_leak_detection", false);
                prefs.put("autofill.profile_enabled", false);
                chromeOptions.setExperimentalOption("prefs", prefs);

                // Exclude "enable-automation" info bar
                chromeOptions.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});

                webDriver = new ChromeDriver(chromeOptions);
                break;

            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                webDriver = new FirefoxDriver(firefoxOptions);
                webDriver.manage().window().maximize();
                break;

            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                edgeOptions.addArguments("--start-maximized");
                edgeOptions.addArguments("--disable-notifications");
                edgeOptions.addArguments("--disable-popup-blocking");
                edgeOptions.addArguments("--disable-save-password-bubble");

                Map<String, Object> edgePrefs = new HashMap<>();
                edgePrefs.put("credentials_enable_service", false);
                edgePrefs.put("profile.password_manager_enabled", false);
                edgePrefs.put("profile.password_manager_leak_detection", false);
                edgePrefs.put("autofill.profile_enabled", false);
                edgeOptions.setExperimentalOption("prefs", edgePrefs);
                edgeOptions.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});

                webDriver = new EdgeDriver(edgeOptions);
                break;

            default:
                throw new RuntimeException("Unsupported browser: " + browser);
        }

        // Implicit wait for element lookups
        webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        // Page load timeout
        webDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));

        // Store in ThreadLocal and local field
        threadDriver.set(webDriver);
        driver = webDriver;
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        WebDriver webDriver = threadDriver.get();
        if (webDriver != null) {
            try {
                webDriver.quit();
            } catch (Exception e) {
                // Ignore quit errors
            }
            threadDriver.remove();
        }
        driver = null;
    }

    /**
     * Navigate to the application base URL.
     */
    protected void openApplication() {
        driver.get(ConfigReader.getBaseUrl());
        dismissAnyPopup();
        waitBetweenPages();
    }

    /**
     * Dismiss any browser alert if present.
     */
    protected void dismissAnyPopup() {
        // 1. Try native browser alert
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(2));
            wait.until(ExpectedConditions.alertIsPresent());
            Alert alert = driver.switchTo().alert();
            alert.accept();
            System.out.println("[INFO] Dismissed browser alert.");
        } catch (Exception e) {
            // No native alert
        }

        // 2. Try clicking any visible "OK" / "Got it" / "Accept" button
        //    (covers Chrome Password Manager, cookie banners, etc.)
        tryClickButton(By.xpath("//button[normalize-space()='OK']"));
        tryClickButton(By.xpath("//button[normalize-space()='Got it']"));
        tryClickButton(By.xpath("//button[normalize-space()='Accept']"));
        tryClickButton(By.xpath("//button[normalize-space()='No thanks']"));
        tryClickButton(By.xpath("//button[normalize-space()='Dismiss']"));
    }

    /**
     * Try to click a button if it exists and is visible. Silently ignores if not found.
     */
    private void tryClickButton(By locator) {
        try {
            // Use a very short implicit wait so we don't slow down
            driver.manage().timeouts().implicitlyWait(Duration.ofMillis(500));
            WebElement button = driver.findElement(locator);
            if (button.isDisplayed()) {
                button.click();
                System.out.println("[INFO] Clicked popup button: " + locator);
            }
        } catch (Exception e) {
            // Button not found — that's fine
        } finally {
            // Restore normal implicit wait
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }
    }

    /**
     * Small wait between page transitions to let the page settle.
     */
    protected void waitBetweenPages() {
        try {
            Thread.sleep(PAGE_WAIT_SECONDS * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
