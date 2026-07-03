package com.swaglabs.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ExtentReportManager - singleton wrapper around ExtentReports.
 * Uses ThreadLocal<ExtentTest> so parallel tests log to their own node.
 */
public final class ExtentReportManager {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();

    private ExtentReportManager() { }

    /** Creates the Spark HTML reporter under /reports with a timestamped name. */
    public static synchronized void initReport() {
        if (extent == null) {
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            ExtentSparkReporter spark = new ExtentSparkReporter("reports/ExtentReport_" + ts + ".html");
            spark.config().setTheme(Theme.DARK);
            spark.config().setDocumentTitle("SwagLabs Automation Report");
            spark.config().setReportName("E2E Regression Suite");
            extent = new ExtentReports();
            extent.attachReporter(spark);
        }
    }

    /** Creates a test node in the report for the current test method. */
    public static void createTest(String name, String description) {
        TEST.set(extent.createTest(name, description));
    }

    /** Returns the ExtentTest for the current thread (used by listener/tests to log). */
    public static ExtentTest getTest() {
        return TEST.get();
    }

    /** Writes everything to the HTML file. */
    public static synchronized void flushReport() {
        if (extent != null) extent.flush();
    }
}
