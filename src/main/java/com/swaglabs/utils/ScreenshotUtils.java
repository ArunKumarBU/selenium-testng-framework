package com.swaglabs.utils;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;

/**
 * ScreenshotUtils - captures a PNG of the current browser state.
 * Used by TestListener on failure; the path is attached to the Extent report.
 */
public final class ScreenshotUtils {

    private ScreenshotUtils() { }

    /** Saves a screenshot to /reports/screenshots and returns its path. */
    public static String capture(WebDriver driver, String testName) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String path = "reports/screenshots/" + testName + "_" + System.currentTimeMillis() + ".png";
            FileUtils.copyFile(src, new File(path));
            return path;
        } catch (Exception e) {
            return null;
        }
    }
}
