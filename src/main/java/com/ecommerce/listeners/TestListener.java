package com.ecommerce.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.ecommerce.base.BaseTest;
import com.ecommerce.utils.ScreenshotUtils;
import org.openqa.selenium.WebDriver;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG Listener that integrates:
 * - Step-by-step logging with screenshots embedded in Extent Report
 * - Screenshots on failure AND on success
 * - Retry-aware reporting (skips intermediate retry failures)
 * - Suite-level flush
 *
 * Tests can call TestListener.logStep(), logPass(), logInfo(), logScreenshot()
 * to add rich detail to the report.
 */
public class TestListener implements ITestListener, ISuiteListener {

    private static final ExtentReports extent = ExtentReportManager.getInstance();
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    // ==================== Public API for Tests ====================

    /**
     * Get the current thread's ExtentTest (for direct logging from test methods).
     */
    public static ExtentTest getTest() {
        return extentTest.get();
    }

    /**
     * Log a step header (highlighted label in the report).
     */
    public static void logStep(String message) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.info(MarkupHelper.createLabel("📋 " + message, ExtentColor.BLUE));
        }
        System.out.println("\n=== " + message + " ===");
    }

    /**
     * Log a PASS entry with green highlight.
     */
    public static void logPass(String message) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.pass("✅ " + message);
        }
        System.out.println("[PASS] " + message);
    }

    /**
     * Log an INFO entry.
     */
    public static void logInfo(String message) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.info(message);
        }
        System.out.println("[INFO] " + message);
    }

    /**
     * Log a WARNING entry.
     */
    public static void logWarning(String message) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.warning("⚠️ " + message);
        }
        System.out.println("[WARN] " + message);
    }

    /**
     * Capture and embed a screenshot in the Extent Report with a description.
     */
    public static void logScreenshot(WebDriver driver, String description) {
        ExtentTest test = extentTest.get();
        if (test != null && driver != null) {
            String base64 = ScreenshotUtils.captureScreenshotAsBase64(driver);
            if (base64 != null) {
                test.info("📸 " + description,
                        MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
            }
        }
        // Also save to file
        String path = ScreenshotUtils.captureScreenshot(driver,
                description.replaceAll("[^a-zA-Z0-9_]", "_"));
        if (path != null) {
            System.out.println("[SCREENSHOT] " + description + " → " + path);
        }
    }

    // ==================== Suite-Level Events ====================

    @Override
    public void onStart(ISuite suite) {
        System.out.println("========== SUITE STARTED: " + suite.getName() + " ==========");
    }

    @Override
    public void onFinish(ISuite suite) {
        extent.flush();
        System.out.println("========== SUITE FINISHED: " + suite.getName() + " ==========");
        System.out.println("Extent Report generated at: reports/ExtentReport.html");
    }

    // ==================== Test-Level Events ====================

    @Override
    public void onStart(ITestContext context) {
        System.out.println("===== Test Block Started: " + context.getName() + " =====");
    }

    @Override
    public void onFinish(ITestContext context) {
        // Remove retried (duplicate) test results
        context.getFailedTests().getAllResults().removeIf(result ->
                context.getPassedTests().getAllMethods().contains(result.getMethod()));
        System.out.println("===== Test Block Finished: " + context.getName() + " =====");
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = getTestName(result);
        String description = result.getMethod().getDescription();

        ExtentTest test = extent.createTest(testName, description);

        // Assign category from <test> block name
        test.assignCategory(result.getTestContext().getName());

        // Assign author
        test.assignAuthor(System.getProperty("user.name", "QA Team"));

        // Assign device/browser info
        test.assignDevice("Chrome / " + System.getProperty("os.name"));

        extentTest.set(test);
        System.out.println(">>> Starting test: " + testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = getTestName(result);
        ExtentTest test = extentTest.get();
        long duration = result.getEndMillis() - result.getStartMillis();

        // Embed screenshot on success
        WebDriver driver = getDriverFromResult(result);
        if (driver != null) {
            String base64 = ScreenshotUtils.captureScreenshotAsBase64(driver);
            if (base64 != null) {
                test.pass("✅ Test PASSED — Final state screenshot:",
                        MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
            }
        }

        test.info(MarkupHelper.createLabel(
                "⏱️ Duration: " + formatDuration(duration), ExtentColor.TEAL));

        System.out.println("<<< PASSED: " + testName + " (" + formatDuration(duration) + ")");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = getTestName(result);
        ExtentTest test = extentTest.get();
        long duration = result.getEndMillis() - result.getStartMillis();

        // Log failure details
        test.fail(MarkupHelper.createLabel("❌ FAILED: " + testName, ExtentColor.RED));
        test.fail(result.getThrowable());

        // Embed screenshot on failure
        WebDriver driver = getDriverFromResult(result);
        if (driver != null) {
            String screenshotPath = ScreenshotUtils.captureScreenshot(driver, testName);
            if (screenshotPath != null) {
                System.out.println("Screenshot saved: " + screenshotPath);
            }
            String base64 = ScreenshotUtils.captureScreenshotAsBase64(driver);
            if (base64 != null) {
                test.fail("📸 Screenshot at failure:",
                        MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
            }
        }

        test.info(MarkupHelper.createLabel(
                "⏱️ Duration: " + formatDuration(duration), ExtentColor.TEAL));

        System.out.println("<<< FAILED: " + testName);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = getTestName(result);
        ExtentTest test = extentTest.get();

        test.skip(MarkupHelper.createLabel("⏭️ SKIPPED: " + testName, ExtentColor.ORANGE));
        if (result.getThrowable() != null) {
            test.skip(result.getThrowable());
        }
        System.out.println("<<< SKIPPED: " + testName);
    }

    // ==================== Helper Methods ====================

    private String getTestName(ITestResult result) {
        String name = result.getMethod().getMethodName();
        Object[] params = result.getParameters();
        if (params != null && params.length > 0) {
            StringBuilder sb = new StringBuilder(name).append(" [");
            for (int i = 0; i < params.length; i++) {
                if (i > 0) sb.append(", ");
                sb.append(params[i]);
            }
            sb.append("]");
            return sb.toString();
        }
        return name;
    }

    private WebDriver getDriverFromResult(ITestResult result) {
        Object testInstance = result.getInstance();
        if (testInstance instanceof BaseTest) {
            return ((BaseTest) testInstance).getDriver();
        }
        return null;
    }

    private String formatDuration(long millis) {
        long seconds = millis / 1000;
        long ms = millis % 1000;
        if (seconds >= 60) {
            long minutes = seconds / 60;
            seconds = seconds % 60;
            return String.format("%dm %ds %dms", minutes, seconds, ms);
        }
        return String.format("%d.%03ds", seconds, ms);
    }
}
