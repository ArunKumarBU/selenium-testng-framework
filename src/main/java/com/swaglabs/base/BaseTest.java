package com.swaglabs.base;

import com.swaglabs.utils.ConfigReader;
import com.swaglabs.utils.ExtentReportManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;

import java.time.Duration;

/**
 * BaseTest - the parent of every test class. Owns browser lifecycle
 * (setup/teardown) and report lifecycle so test classes contain only test logic.
 */
public class BaseTest {

    protected WebDriver driver;

    /** Initializes the Extent report once per suite run. */
    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        ExtentReportManager.initReport();
    }

    /** Flushes the report (writes HTML to disk) after all tests finish. */
    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        ExtentReportManager.flushReport();
    }

    /**
     * Runs before each @Test method. The 'browser' parameter comes from testng.xml,
     * allowing the same tests to run on different browsers in parallel.
     */
    @Parameters({"browser"})
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional("chrome") String browser) {
        boolean headless = Boolean.parseBoolean(ConfigReader.get("headless"));
        driver = DriverFactory.initDriver(browser, headless);
        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(Long.parseLong(ConfigReader.get("implicitWait"))));
        driver.get(ConfigReader.get("baseUrl"));
    }

    /** Quits the browser after every test to guarantee isolation. */
    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }
}
