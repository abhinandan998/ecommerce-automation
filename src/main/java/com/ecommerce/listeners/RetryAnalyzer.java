package com.ecommerce.listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retry analyzer for flaky tests.
 * Automatically retries a failed test up to MAX_RETRY_COUNT times
 * before marking it as a final failure.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final int MAX_RETRY_COUNT = 2;
    private int retryCount = 0;

    public RetryAnalyzer() {
        super();
    }

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY_COUNT) {
            retryCount++;
            String testName = result.getMethod().getMethodName();
            System.out.println("[RETRY] Retrying test: " + testName
                    + " | Attempt " + retryCount + " of " + MAX_RETRY_COUNT);
            return true;
        }
        return false;
    }
}
