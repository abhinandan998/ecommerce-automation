# E-Commerce Automation Framework — Project Conventions

## Architecture
- **Pattern**: Page Object Model (POM) with Selenium 4 + TestNG 7
- **Parallel Execution**: 5 threads via `testng.xml` (`parallel="tests"`)
- **Thread Safety**: All WebDriver instances use `ThreadLocal` in `BaseTest`
- **Reporting**: Extent Reports 5 with dark theme, step-level logging, embedded screenshots

## Project Structure
```
src/main/java/com/ecommerce/
├── base/          → BaseTest (browser setup/teardown, ThreadLocal driver)
├── pages/         → Page Objects (LoginPage, HomePage, ProductPage, CartPage, CheckoutPage)
├── listeners/     → TestNG listeners (TestListener, ExtentReportManager, RetryAnalyzer)
├── utils/         → Utilities (ConfigReader, ScreenshotUtils, WaitUtils)

src/test/java/com/ecommerce/tests/
├── LoginTest, ProductTest, CartTest, CheckoutTest, E2EFullFlowTest
```

## Coding Rules

### Page Objects
- Constructor MUST accept `WebDriver` as parameter
- Use `By` locators as `private static final` fields
- Public methods return either a Page Object or a value (String, boolean, int)
- NEVER put assertions in page objects
- NEVER use `Thread.sleep()` — use `WaitUtils` instead

### Test Classes
- Extend `BaseTest`
- Use `@DataProvider` for data-driven tests
- Use `TestListener.logStep()`, `TestListener.logPass()`, `TestListener.logInfo()`, `TestListener.logScreenshot(driver, description)` for Extent Report logging
- Every test should have a `description` in the `@Test` annotation
- Screenshots should be captured at key verification points

### Reporting
- Use `TestListener` static methods for all report logging
- Screenshots are embedded as base64 in the Extent Report
- Screenshots are also saved to `screenshots/` directory
- Report is generated at `reports/ExtentReport.html`

### Configuration
- Browser, URL, and credentials are in `src/test/resources/config.properties`
- Access via `ConfigReader.getBaseUrl()`, `ConfigReader.getUsername()`, etc.
- NEVER hardcode credentials in test files

### Waits
- Implicit wait: 10 seconds (set in BaseTest)
- Page load timeout: 30 seconds (set in BaseTest)
- Explicit waits: use `WebDriverWait` or `WaitUtils` class
- `Thread.sleep()` is acceptable ONLY in helper methods for tab switching (500ms)

## TestNG Configuration
- Suite file: `testng.xml`
- Listeners: `TestListener` (reporting), `RetryTransformer` (auto-retry)
- Retry: up to 1 retry on failure (configured in `RetryAnalyzer`)
