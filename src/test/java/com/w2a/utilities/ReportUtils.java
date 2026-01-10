package com.w2a.utilities;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.Reporter;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class ReportUtils {


    // All report screenshot destinations
    private static final List<Path> REPORT_DIRS = List.of(
            Path.of(System.getProperty("user.dir"), "test-output", "html", "screenshots"),
            Path.of(System.getProperty("user.dir"), "target", "surefire-reports", "html", "screenshots") // second report
    );

    public static String saveScreenshot(WebDriver driver, String fileName) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

            for (Path dir : REPORT_DIRS) {
                Files.createDirectories(dir);
                Files.copy(src.toPath(), dir.resolve(fileName),
                        StandardCopyOption.REPLACE_EXISTING);
            }

            // Return relative path for PRIMARY report
            return "screenshots/" + fileName;

        } catch (Exception e) {
            throw new RuntimeException("Failed to save screenshot", e);
        }
    }


    public static void logScreenshot(String relativePath) {
        Reporter.log("<a target='_blank' href='" + relativePath + "'>Screenshot</a>", true);
        Reporter.log("<br/>", true);
        Reporter.log(
                "<a target='_blank' href='" + relativePath + "'>" +
                        "<img src='" + relativePath + "' height='300'/>" +
                        "</a>",
                true
        );
    }

    public static String takeScreenshot(WebDriver driver, String testName) {
        try {
            // build a unique file name
            String fileName = testName + "_" + System.currentTimeMillis() + ".png";

            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

            // Save to all configured report dirs
            for (Path dir : REPORT_DIRS) {
                Files.createDirectories(dir);
                Files.copy(
                        src.toPath(),
                        dir.resolve(fileName),
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            // IMPORTANT:
            // Return RELATIVE path from the HTML report location
            // (this is why screenshots weren’t showing before)
            return "screenshots/" + fileName;

        } catch (Exception e) {
            throw new RuntimeException("Failed to take screenshot", e);
        }
    }

    public static String takeScreenshotRelative(WebDriver driver, String testName) {
        return saveScreenshot(driver, testName + "_" + System.currentTimeMillis() + ".png");
    }

    public static String takeScreenshotBase64(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
    }

}
