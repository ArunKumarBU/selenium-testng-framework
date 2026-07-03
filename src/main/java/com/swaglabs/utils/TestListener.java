package com.swaglabs.utils;

import com.aventstack.extentreports.Status;
import com.swaglabs.base.DriverFactory;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestListener - TestNG listener wired in testng.xml. Automatically creates
 * a report node per test, logs pass/fail/skip, and attaches a screenshot on failure.
 */
public class TestListener implements ITestListener {

    /** Called by TestNG before each @Test - creates the Extent test node. */
    @Override
    public void onTestStart(ITestResult result) {
        ExtentReportManager.createTest(result.getMethod().getMethodName(),
                result.getMethod().getDescription());
    }

    /** Logs a PASS entry in the report. */
    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentReportManager.getTest().log(Status.PASS, "Test passed");
    }

    /** Logs FAIL, the exception, and attaches a failure screenshot. */
    @Override
    public void onTestFailure(ITestResult result) {
        ExtentReportManager.getTest().log(Status.FAIL, result.getThrowable());
        String path = ScreenshotUtils.capture(DriverFactory.getDriver(),
                result.getMethod().getMethodName());
        if (path != null) {
            ExtentReportManager.getTest().addScreenCaptureFromPath("screenshots/" +
                    path.substring(path.lastIndexOf('/') + 1));
        }
    }

    /** Logs SKIP entries. */
    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentReportManager.getTest().log(Status.SKIP, "Test skipped");
    }
}
