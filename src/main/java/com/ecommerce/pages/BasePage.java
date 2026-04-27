package com.ecommerce.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Base class for all Page Objects.
 * Provides common popup dismissal and wait-between-pages logic.
 */
public abstract class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;

    /** Wait time in seconds between page transitions. */
    private static final int PAGE_WAIT_SECONDS = 2;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    /**
     * Call this after every page navigation to dismiss popups and wait.
     */
    protected void handlePageLoad() {
        waitBetweenPages();
        dismissAnyPopup();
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

    /**
     * Dismiss any browser alert or overlay popup if present.
     */
    protected void dismissAnyPopup() {
        // 1. Native browser alert
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(1));
            shortWait.until(ExpectedConditions.alertIsPresent());
            Alert alert = driver.switchTo().alert();
            alert.accept();
        } catch (Exception e) {
            // No native alert
        }

        // 2. Chrome Password Manager / cookie banners / any overlay "OK" button
        tryClickButton(By.xpath("//button[normalize-space()='OK']"));
        tryClickButton(By.xpath("//button[normalize-space()='Got it']"));
        tryClickButton(By.xpath("//button[normalize-space()='Accept']"));
        tryClickButton(By.xpath("//button[normalize-space()='No thanks']"));
        tryClickButton(By.xpath("//button[normalize-space()='Dismiss']"));
        tryClickButton(By.xpath("//button[normalize-space()='Close']"));
    }

    /**
     * Try to click a button if it exists and is visible. Silently ignores if not found.
     */
    private void tryClickButton(By locator) {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofMillis(300));
            WebElement button = driver.findElement(locator);
            if (button.isDisplayed()) {
                button.click();
            }
        } catch (Exception e) {
            // Not found — fine
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }
    }
}
