---
inclusion: fileMatch
fileMatchPattern: "**/*Test.java"
---

# Test Writing Guide

When creating or modifying test files, follow these patterns:

## Test Method Template
```java
@Test(description = "Clear description of what this test verifies")
public void testMethodName() {
    TestListener.logStep("Step description");
    // ... action ...
    TestListener.logPass("What was verified");
    TestListener.logScreenshot(driver, "Screenshot description");
}
```

## Required Patterns
1. Every `@Test` must have a `description` attribute
2. Use `TestListener.logStep()` before each logical step
3. Use `TestListener.logPass()` after each assertion
4. Use `TestListener.logScreenshot(driver, "...")` at key verification points
5. Use `@DataProvider` for parameterized tests (minimum 2 data sets)
6. Use page object methods — never use raw `driver.findElement()` in tests (except E2E)

## Assertion Messages
Always include a meaningful message in assertions:
```java
// Good
Assert.assertTrue(homePage.isOnHomePage(), "Should be on Products page after login");

// Bad
Assert.assertTrue(homePage.isOnHomePage());
```
