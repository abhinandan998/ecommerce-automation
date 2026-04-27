# E-Commerce Automation Framework

A production-grade **Selenium + TestNG** test automation framework built using the **Page Object Model (POM)** design pattern for the [SauceDemo](https://www.saucedemo.com) e-commerce application.

---

## Table of Contents

- [Project Structure](#project-structure)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Setup & Installation](#setup--installation)
- [How to Run Tests](#how-to-run-tests)
- [Framework Architecture](#framework-architecture)
- [OOPs Concepts Used](#oops-concepts-used)
- [Page Object Model (POM)](#page-object-model-pom)
- [Key Features](#key-features)
- [Test Suites & Coverage](#test-suites--coverage)
- [Reports & Screenshots](#reports--screenshots)
- [Configuration](#configuration)
- [Extending the Framework](#extending-the-framework)

---

## Project Structure

```
ecommerce-automation/
├── pom.xml                                          # Maven config (dependencies, plugins)
├── testng.xml                                       # TestNG suite configuration
├── README.md                                        # This file
│
├── src/main/java/com/ecommerce/
│   ├── base/
│   │   └── BaseTest.java                            # Browser setup/teardown, ThreadLocal driver
│   │
│   ├── pages/
│   │   ├── BasePage.java                            # Abstract base for all page objects
│   │   ├── LoginPage.java                           # Login page actions & locators
│   │   ├── HomePage.java                            # Products/inventory page
│   │   ├── ProductPage.java                         # Product detail page
│   │   ├── CartPage.java                            # Shopping cart page
│   │   └── CheckoutPage.java                        # Checkout (step 1, 2, complete)
│   │
│   ├── listeners/
│   │   ├── TestListener.java                        # Screenshots on failure + Extent Reports
│   │   ├── ExtentReportManager.java                 # Singleton report manager
│   │   ├── RetryAnalyzer.java                       # Auto-retry failed tests
│   │   └── RetryTransformer.java                    # Applies retry to all @Test methods
│   │
│   └── utils/
│       ├── ConfigReader.java                        # Reads config.properties
│       ├── WaitUtils.java                           # Explicit wait utility methods
│       └── ScreenshotUtils.java                     # Screenshot capture (file + Base64)
│
├── src/test/java/com/ecommerce/tests/
│   ├── LoginTest.java                               # Login tests (data-driven)
│   ├── ProductTest.java                             # Product browsing tests
│   ├── CartTest.java                                # Shopping cart tests
│   ├── CheckoutTest.java                            # Checkout flow tests (data-driven)
│   └── E2EFullFlowTest.java                         # Full E2E: cookies, new tabs, checkout
│
├── src/test/resources/
│   └── config.properties                            # URL, browser, credentials
│
├── reports/
│   └── ExtentReport.html                            # Generated HTML report
│
└── screenshots/                                     # Failure screenshots (auto-captured)
```

---

## Tech Stack

| Technology         | Version  | Purpose                                    |
|--------------------|----------|--------------------------------------------|
| Java               | 21       | Programming language                       |
| Selenium WebDriver | 4.27.0   | Browser automation                         |
| TestNG             | 7.10.2   | Test framework, assertions, data providers |
| WebDriverManager   | 5.9.2    | Auto-manages browser drivers               |
| Extent Reports     | 5.1.2    | Rich HTML test reports                     |
| Commons IO         | 2.17.0   | File operations for screenshots            |
| Maven              | 3.9+     | Build tool & dependency management         |

---

## Prerequisites

1. **Java 21** (Amazon Corretto or any JDK 21)
2. **Maven 3.9+**
3. **Chrome / Firefox / Edge** browser installed
4. Internet connection (to access https://www.saucedemo.com)

Verify installation:
```bash
java -version
mvn -version
```

---

## Setup & Installation

```bash
# 1. Clone or navigate to the project
cd ecommerce-automation

# 2. Download all dependencies
mvn clean compile

# 3. Compile test classes
mvn test-compile
```

Maven will automatically download Selenium, TestNG, WebDriverManager, and all other dependencies.

---

## How to Run Tests

```bash
# Run ALL tests (full suite)
mvn test

# Run a specific test class
mvn test -Dtest=LoginTest
mvn test -Dtest=CartTest
mvn test -Dtest=CheckoutTest
mvn test -Dtest=ProductTest
mvn test -Dtest=E2EFullFlowTest

# Run a specific test method
mvn test -Dtest=LoginTest#testLoginFromConfig

# Run with a different browser (edit config.properties)
# browser=firefox
mvn test

# Clean and run fresh
mvn clean test
```

---

## Framework Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        testng.xml                               │
│              (Suite config, listeners, parallel)                │
└──────────────────────────┬──────────────────────────────────────┘
                           │
              ┌────────────▼────────────┐
              │      Test Classes       │
              │  LoginTest, CartTest,   │
              │  ProductTest, etc.      │
              └────────────┬────────────┘
                           │ extends
              ┌────────────▼────────────┐
              │       BaseTest          │  ← Browser setup/teardown
              │  (ThreadLocal driver)   │  ← Popup dismissal
              └────────────┬────────────┘
                           │ uses
              ┌────────────▼────────────┐
              │     Page Objects        │  ← LoginPage, HomePage, etc.
              │   (extends BasePage)    │  ← Locators + Actions
              └────────────┬────────────┘
                           │ extends
              ┌────────────▼────────────┐
              │       BasePage          │  ← Explicit waits
              │  (abstract base class)  │  ← Popup handling
              └────────────┬────────────┘
                           │ uses
         ┌─────────────────┼─────────────────┐
         │                 │                 │
   ┌─────▼─────┐   ┌──────▼──────┐   ┌─────▼──────┐
   │ ConfigReader│   │ WaitUtils   │   │ Screenshot │
   │ (properties)│   │ (explicit   │   │   Utils    │
   │            │   │  waits)     │   │            │
   └────────────┘   └─────────────┘   └────────────┘
```

---

## OOPs Concepts Used

This framework extensively uses all four pillars of Object-Oriented Programming. Here is how each concept is applied:

### 1. Encapsulation

**What:** Bundling data (fields) and methods that operate on that data into a single class, and restricting direct access to internal state.

**Where in the framework:**

```java
// LoginPage.java — locators are PRIVATE, accessed only through PUBLIC methods
public class LoginPage extends BasePage {

    @FindBy(id = "user-name")
    private WebElement usernameField;       // ← PRIVATE: hidden from outside

    @FindBy(id = "password")
    private WebElement passwordField;       // ← PRIVATE: hidden from outside

    public LoginPage enterUsername(String username) {   // ← PUBLIC: controlled access
        usernameField.clear();
        usernameField.sendKeys(username);
        return this;
    }
}
```

```java
// BaseTest.java — driver is stored in ThreadLocal, exposed via getter
private static ThreadLocal<WebDriver> threadDriver = new ThreadLocal<>();  // ← PRIVATE
protected WebDriver driver;                                                 // ← PROTECTED

public WebDriver getDriver() {     // ← PUBLIC getter for controlled access
    return threadDriver.get();
}
```

**Why it matters:**
- Test classes never touch raw locators — they call `loginPage.enterUsername("user")` instead of `driver.findElement(By.id("user-name")).sendKeys("user")`
- If a locator changes, you update ONE place (the page class), not every test
- Internal state (ThreadLocal driver) is protected from accidental modification

---

### 2. Inheritance

**What:** A class (child) inherits fields and methods from another class (parent), promoting code reuse.

**Where in the framework:**

```
                    BasePage (abstract)
                   /    |    \      \
            LoginPage  HomePage  CartPage  CheckoutPage  ProductPage
                                    
                    BaseTest
                   /    |    \      \        \
            LoginTest  CartTest  ProductTest  CheckoutTest  E2EFullFlowTest
```

```java
// BasePage.java — parent class for ALL page objects
public abstract class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;

    protected void handlePageLoad() { ... }     // Inherited by all pages
    protected void dismissAnyPopup() { ... }    // Inherited by all pages
    protected void waitBetweenPages() { ... }   // Inherited by all pages
}

// HomePage.java — INHERITS from BasePage
public class HomePage extends BasePage {
    public HomePage(WebDriver driver) {
        super(driver);                          // ← Calls parent constructor
        // HomePage-specific initialization
    }
}
```

```java
// BaseTest.java — parent class for ALL test classes
public class BaseTest {
    protected WebDriver driver;

    @BeforeMethod
    public void setUp() { ... }                 // Inherited by all tests

    @AfterMethod
    public void tearDown() { ... }              // Inherited by all tests

    protected void openApplication() { ... }    // Inherited by all tests
}

// LoginTest.java — INHERITS from BaseTest
public class LoginTest extends BaseTest {
    // Automatically gets setUp(), tearDown(), driver, openApplication()
}
```

**Why it matters:**
- `setUp()` and `tearDown()` are written ONCE in `BaseTest`, shared by 5 test classes
- `dismissAnyPopup()` and `waitBetweenPages()` are written ONCE in `BasePage`, shared by 5 page classes
- Adding a new page or test class requires zero boilerplate — just extend the base

---

### 3. Polymorphism

**What:** Objects of different classes can be treated through a common interface. Same method name, different behavior depending on the object.

**Where in the framework:**

#### Method Overriding (Runtime Polymorphism)
```java
// TestNG's ITestListener interface — we OVERRIDE its methods
public class TestListener implements ITestListener {

    @Override
    public void onTestSuccess(ITestResult result) { ... }   // Our implementation

    @Override
    public void onTestFailure(ITestResult result) { ... }   // Our implementation

    @Override
    public void onTestSkipped(ITestResult result) { ... }   // Our implementation
}
```

#### Method Overloading (Compile-time Polymorphism)
```java
// WaitUtils.java — same method name, different parameter types
public class WaitUtils {

    public WebElement waitForVisibility(WebElement element) { ... }  // Takes WebElement
    public WebElement waitForVisibility(By locator) { ... }          // Takes By locator

    public WebElement waitForClickable(WebElement element) { ... }   // Takes WebElement
    public WebElement waitForClickable(By locator) { ... }           // Takes By locator
}
```

```java
// WaitUtils.java — constructor overloading
public WaitUtils(WebDriver driver) {                        // Default timeout
    this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
}

public WaitUtils(WebDriver driver, int timeoutInSeconds) {  // Custom timeout
    this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
}
```

#### Page Navigation Polymorphism (Return Type)
```java
// Each page action returns the NEXT page object — different types
public class LoginPage {
    public HomePage clickLogin() { ... }              // Returns HomePage
    public LoginPage clickLoginExpectingError() { ... } // Returns LoginPage
}

public class ProductPage {
    public HomePage goBackToProducts() { ... }        // Returns HomePage
    public CartPage goToCart() { ... }                // Returns CartPage
}
```

**Why it matters:**
- `ITestListener` lets TestNG call our custom reporting code without knowing our class
- Method overloading gives callers flexibility (`waitForVisibility` works with both `WebElement` and `By`)
- Return-type polymorphism enables fluent method chaining across pages

---

### 4. Abstraction

**What:** Hiding complex implementation details and exposing only the essential interface.

**Where in the framework:**

```java
// BasePage.java — ABSTRACT class, cannot be instantiated directly
public abstract class BasePage {

    // Complex implementation hidden inside
    protected void dismissAnyPopup() {
        // Try native alert...
        // Try clicking OK button...
        // Try clicking Got it button...
        // Try clicking Accept button...
        // Restore implicit wait...
    }

    // Page objects just call this — they don't know HOW popups are dismissed
}
```

```java
// ConfigReader.java — abstracts away file I/O
public class ConfigReader {
    private static Properties properties;   // Hidden implementation

    static {
        // Complex file loading logic hidden here
    }

    public static String getBaseUrl() {     // Simple interface
        return properties.getProperty("base.url");
    }
}
```

```java
// Test classes see a SIMPLE interface, complex logic is hidden
public class LoginTest extends BaseTest {

    @Test
    public void testValidLogin() {
        openApplication();                              // Abstracted: URL + popup handling
        LoginPage loginPage = new LoginPage(driver);    // Abstracted: waits + init
        HomePage homePage = loginPage.loginAs("user", "pass"); // Abstracted: 3 steps in 1
        Assert.assertTrue(homePage.isOnHomePage());     // Abstracted: wait + check
    }
}
```

**Why it matters:**
- Test methods read like plain English — no Selenium API calls visible
- `loginPage.loginAs("user", "pass")` hides: find username field → clear → type → find password field → clear → type → find button → click → wait for page → dismiss popups
- Changing the login flow (e.g., adding CAPTCHA) only requires updating `LoginPage`, not every test

---

### 5. Additional OOP Concepts

#### Composition (Has-A Relationship)
```java
// BasePage HAS-A WebDriverWait (not inherits from it)
public abstract class BasePage {
    protected WebDriver driver;         // Composition: BasePage HAS-A driver
    protected WebDriverWait wait;       // Composition: BasePage HAS-A wait
}
```

#### Singleton Pattern
```java
// ExtentReportManager — only ONE report instance exists
public class ExtentReportManager {
    private static ExtentReports extent;    // Single instance

    public static ExtentReports getInstance() {
        if (extent == null) {               // Created only once
            extent = new ExtentReports();
            // ... configure ...
        }
        return extent;
    }
}
```

#### Method Chaining (Fluent Interface)
```java
// Each method returns 'this' or the next page, enabling chaining
loginPage.enterUsername("user")
         .enterPassword("pass")
         .clickLogin();
```

#### ThreadLocal Pattern (Thread Safety)
```java
// Each parallel thread gets its own isolated WebDriver
private static ThreadLocal<WebDriver> threadDriver = new ThreadLocal<>();
```

---

### OOPs Summary Table

| OOP Concept     | Where Applied                          | Benefit                                    |
|-----------------|----------------------------------------|--------------------------------------------|
| Encapsulation   | Private locators in page objects       | Change locator in 1 place, not every test  |
| Inheritance     | BasePage → all pages, BaseTest → tests | Write setup/teardown once, reuse everywhere|
| Polymorphism    | WaitUtils overloading, ITestListener   | Flexible APIs, pluggable behavior          |
| Abstraction     | BasePage, ConfigReader, page methods   | Tests read like English, complexity hidden |
| Composition     | BasePage has WebDriver, WebDriverWait  | Flexible object relationships              |
| Singleton       | ExtentReportManager                    | One report instance across all tests       |
| Method Chaining | Page object action methods             | Readable, fluent test code                 |
| ThreadLocal     | BaseTest driver management             | Safe parallel test execution               |

---

## Page Object Model (POM)

The POM pattern separates **what** (test logic) from **how** (page interaction):

```
Test says:          loginPage.loginAs("user", "pass")
Page does:          find username → clear → type → find password → clear → type → click login
```

### Rules followed:
1. Each web page has its own Java class
2. Locators are `private` — only the page class knows them
3. Actions are `public` methods — tests call these
4. Page methods return the next page object (navigation flow)
5. No Selenium API calls in test classes

---

## Key Features

| Feature                    | Description                                                    |
|----------------------------|----------------------------------------------------------------|
| Page Object Model          | Clean separation of locators, actions, and tests               |
| Data-Driven Testing        | `@DataProvider` for multiple test data sets                    |
| Extent Reports             | Rich HTML reports with screenshots embedded                    |
| Screenshots on Failure     | Auto-captured via TestNG listener                              |
| Retry Logic                | Failed tests auto-retry up to 2 times                          |
| Parallel Execution         | Tests run in parallel (class-level) with ThreadLocal drivers   |
| Explicit Waits             | WaitUtils + per-page waits for reliable element interaction    |
| Popup/Alert Handling       | Auto-dismisses Chrome Password Manager & browser alerts        |
| Cookie Management          | E2E test stores/reads session data via cookies                 |
| Multi-Tab Support          | E2E test opens pages in new tabs with shared cookies           |
| Cross-Browser              | Chrome, Firefox, Edge support via config                       |
| Configurable               | All settings in `config.properties`                            |

---

## Test Suites & Coverage

### LoginTest (4 tests, data-driven)
| Test                  | Data Provider       | Scenarios                                |
|-----------------------|---------------------|------------------------------------------|
| testValidLogin        | validCredentials    | standard_user, visual_user               |
| testInvalidLogin      | invalidCredentials  | wrong password, locked out user          |
| testEmptyFields       | emptyFieldData      | empty username, empty password, both     |
| testLoginFromConfig   | —                   | Credentials from config.properties       |

### ProductTest (4 tests)
| Test                       | What it verifies                          |
|----------------------------|-------------------------------------------|
| testProductsAreDisplayed   | Products list is visible after login      |
| testProductDetailNavigation| Clicking a product opens detail page      |
| testProductDetailContent   | Product has description and price         |
| testBackToProducts         | Back button returns to products list      |

### CartTest (4 tests)
| Test                    | What it verifies                            |
|-------------------------|---------------------------------------------|
| testAddProductToCart    | Product appears in cart after adding        |
| testRemoveProductFromCart| Cart is empty after removing item          |
| testCartBadgeCount      | Cart icon badge shows correct count        |
| testContinueShopping    | Continue shopping returns to products      |

### CheckoutTest (4 tests, data-driven)
| Test                        | Data Provider        | Scenarios                          |
|-----------------------------|----------------------|------------------------------------|
| testCompleteCheckout        | checkoutInfo         | John Doe, Jane Smith               |
| testCheckoutValidation      | invalidCheckoutInfo  | Missing first/last name, postal    |
| testCancelCheckout          | —                    | Cancel returns to cart             |
| testCheckoutOverviewItemCount| —                   | Overview shows correct items       |

### E2EFullFlowTest (1 comprehensive test)
| Step | Action                                                          |
|------|-----------------------------------------------------------------|
| 1    | Login → capture session cookies                                 |
| 2    | Open products in new tab → add to cart → save product cookies   |
| 3    | Open cart in new tab → verify item → save cart cookies          |
| 4    | Open checkout in new tab → fill info → save checkout cookies    |
| 5    | Complete order → verify confirmation → save order cookies       |
| 6    | Print all cookies (full session data)                           |
| 7    | Close all tabs one by one → quit browser                        |

**Total: 17+ test methods covering 30+ scenarios (with data providers)**

---

## Reports & Screenshots

### Extent Report
After running tests, open in a browser:
```
reports/ExtentReport.html
```
Includes: pass/fail status, execution time, screenshots on failure, system info.

### Failure Screenshots
Auto-saved to:
```
screenshots/
```
Named as: `testMethodName_yyyyMMdd_HHmmss.png`

### TestNG Default Reports
```
target/surefire-reports/index.html
target/surefire-reports/emailable-report.html
```

---

## Configuration

Edit `src/test/resources/config.properties`:

```properties
# Target application URL
base.url=https://www.saucedemo.com

# Browser: chrome | firefox | edge
browser=chrome

# Test credentials
username=standard_user
password=secret_sauce
```

### Parallel Execution
Edit `testng.xml`:
```xml
<!-- Options: none, classes, tests, methods -->
<suite parallel="classes" thread-count="2">
```

### Retry Count
Edit `RetryAnalyzer.java`:
```java
private static final int MAX_RETRY_COUNT = 2;  // Change as needed
```

---

## Extending the Framework

### Add a New Page Object
```java
public class MyNewPage extends BasePage {

    @FindBy(id = "my-element")
    private WebElement myElement;

    public MyNewPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
        wait.until(ExpectedConditions.visibilityOf(myElement));
        handlePageLoad();   // Wait + dismiss popups
    }

    public MyNewPage doSomething() {
        dismissAnyPopup();
        wait.until(ExpectedConditions.elementToBeClickable(myElement)).click();
        return this;
    }
}
```

### Add a New Test Class
```java
public class MyNewTest extends BaseTest {

    @BeforeMethod(dependsOnMethods = "setUp")
    public void navigateToPage() {
        openApplication();
        // ... login or navigate ...
    }

    @DataProvider(name = "myData")
    public Object[][] myData() {
        return new Object[][] {
            { "value1", "value2" },
            { "value3", "value4" }
        };
    }

    @Test(dataProvider = "myData")
    public void testSomething(String param1, String param2) {
        // ... test logic using page objects ...
    }
}
```

Then add to `testng.xml`:
```xml
<test name="My New Tests">
    <classes>
        <class name="com.ecommerce.tests.MyNewTest"/>
    </classes>
</test>
```

---

## Author

**Abhinandan Basu**

