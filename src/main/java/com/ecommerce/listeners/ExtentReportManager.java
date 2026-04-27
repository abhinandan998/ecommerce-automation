package com.ecommerce.listeners;

import java.io.File;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

/**
 * Manages the Extent Reports instance (thread-safe singleton).
 * Safe for parallel test execution — synchronized initialization.
 */
public class ExtentReportManager {

    private static volatile ExtentReports extent = null;

    private ExtentReportManager() {
        // Private constructor to prevent instantiation
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            String reportPath = "reports" + File.separator + "ExtentReport.html";

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setDocumentTitle("SauceDemo E-Commerce | Test Report");
            sparkReporter.config().setReportName(
                    "<img src='https://www.saucedemo.com/static/media/sauce-backpack-1200x1500.0a0b85a3.jpg' "
                    + "style='height:40px;vertical-align:middle;margin-right:10px;border-radius:6px;'>"
                    + "SauceDemo Automation Report");
            sparkReporter.config().setTheme(Theme.DARK);
            sparkReporter.config().setEncoding("utf-8");
            sparkReporter.config().setTimelineEnabled(true);
            sparkReporter.config().setTimeStampFormat("MMM dd, yyyy hh:mm:ss a");

            // Custom CSS for a polished, modern look
            sparkReporter.config().setCss(
                    // Header gradient
                    ".header { background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%) !important; }"
                    + ".nav-logo .logo { background-image: none !important; }"

                    // Sidebar
                    + ".side-nav { background: #1a1a2e !important; }"
                    + ".side-nav .side-nav-menu li a { color: #e0e0e0 !important; }"
                    + ".side-nav .side-nav-menu li a:hover { color: #00d2ff !important; }"

                    // Test list
                    + ".test-list-item .test-item { border-left: 4px solid transparent; transition: all 0.3s ease; }"
                    + ".test-list-item .test-item:hover { border-left-color: #00d2ff; background: rgba(0,210,255,0.05); }"
                    + ".test-list-item .test-item.active { border-left-color: #00d2ff; }"

                    // Status badges
                    + ".badge.pass-bg, .badge.badge-success { background-color: #00c853 !important; }"
                    + ".badge.fail-bg, .badge.badge-danger { background-color: #ff1744 !important; }"
                    + ".badge.skip-bg { background-color: #ff9100 !important; }"
                    + ".badge.info-bg { background-color: #00b0ff !important; }"
                    + ".badge.warning-bg { background-color: #ffd600 !important; color: #000 !important; }"

                    // Category badges
                    + ".badge-pill { border-radius: 20px !important; padding: 4px 12px !important; "
                    + "  font-weight: 500 !important; letter-spacing: 0.5px; }"

                    // Screenshots in report
                    + ".r-img { border-radius: 8px; box-shadow: 0 4px 15px rgba(0,0,0,0.4); "
                    + "  max-width: 100%; transition: transform 0.3s ease; cursor: pointer; }"
                    + ".r-img:hover { transform: scale(1.02); }"

                    // Dashboard cards
                    + ".card { border-radius: 12px !important; box-shadow: 0 4px 20px rgba(0,0,0,0.3) !important; }"

                    // Table styling
                    + ".table { border-radius: 8px; overflow: hidden; }"
                    + ".table thead th { background: #16213e !important; color: #e0e0e0 !important; "
                    + "  border-bottom: 2px solid #00d2ff !important; font-weight: 600; text-transform: uppercase; "
                    + "  font-size: 11px; letter-spacing: 1px; }"

                    // Step rows
                    + ".event-row { transition: background 0.2s ease; }"
                    + ".event-row:hover { background: rgba(0,210,255,0.05) !important; }"

                    // Scrollbar
                    + "::-webkit-scrollbar { width: 8px; }"
                    + "::-webkit-scrollbar-track { background: #1a1a2e; }"
                    + "::-webkit-scrollbar-thumb { background: #0f3460; border-radius: 4px; }"
                    + "::-webkit-scrollbar-thumb:hover { background: #00d2ff; }"
            );

            // Custom JS for interactivity
            sparkReporter.config().setJs(
                    // Click screenshot to open full-size in new tab
                    "document.addEventListener('click', function(e) {"
                    + "  if (e.target.classList.contains('r-img')) {"
                    + "    window.open(e.target.src, '_blank');"
                    + "  }"
                    + "});"
            );

            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);

            // System info panel
            extent.setSystemInfo("🖥️ OS", System.getProperty("os.name") + " " + System.getProperty("os.version"));
            extent.setSystemInfo("☕ Java", System.getProperty("java.version"));
            extent.setSystemInfo("🌐 Browser", "Chrome (Headful)");
            extent.setSystemInfo("🏗️ Framework", "Selenium 4 + TestNG 7");
            extent.setSystemInfo("📦 Application", "SauceDemo E-Commerce");
            extent.setSystemInfo("⚡ Parallel Mode", "5 threads (by test block)");
            extent.setSystemInfo("🔄 Retry", "Up to 1 retry on failure");
            extent.setSystemInfo("👤 Executed By", System.getProperty("user.name"));
        }
        return extent;
    }
}
