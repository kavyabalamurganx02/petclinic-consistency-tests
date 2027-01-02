package com.portfolio.petclinic.listeners;

import com.portfolio.petclinic.tests.BaseTest;
import com.portfolio.petclinic.utils.Screenshots;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Takes a screenshot when a UI test fails. TestNG calls this right after the test method and
 * before @AfterMethod, so the browser is still open. Registered in testng.xml.
 */
public class TestListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        // API and database tests do not extend BaseTest: they have no browser to photograph.
        if (!(result.getInstance() instanceof BaseTest test) || test.getDriver() == null) {
            return;
        }
        try {
            Screenshots.take(test.getDriver(), result.getName());
        } catch (RuntimeException e) {
            // A failed screenshot must never hide the real reason why the test failed.
            System.err.println("Could not save a screenshot: " + e.getMessage());
        }
    }
}
