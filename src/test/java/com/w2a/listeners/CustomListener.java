package com.w2a.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.w2a.base.TestBase;
import com.w2a.utilities.*;
import org.testng.*;

import java.io.IOException;

public class CustomListener extends TestBase implements ITestListener {

    private static final ExtentReports reports;

    static {
        try {
            reports = ExtentManager.getInstance();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    public CustomListener() throws IOException {
    }

    @Override
    public void onTestStart(ITestResult result) {
        if(!TestUtils.isTestRunnable(result.getMethod().getMethodName(), excelReader)){
            throw new SkipException("Skipping the test as the Run Mode is NO");
        }
        ExtentTest test = reports.createTest(result.getMethod().getMethodName());
        extentTest.set(test);
        ExtentTestManager.setTest(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.PASS, "Test PASSED: " + result.getMethod().getMethodName());
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        Throwable t = result.getThrowable();

        // --- TestNG Reporter output ---
        Reporter.log("❌ Test FAILED: " + testName, true);
        if (t != null) {
            Reporter.log("Reason: " + t, true);
        }

        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.FAIL, "Test FAILED: " + testName);
            if (t != null) test.fail(t);
        }

        try {
            if (TestBase.driver == null) {
                Reporter.log("⚠️ Screenshot not taken: driver is null", true);
                if (test != null) test.fail("Driver is null - cannot capture screenshot");
                return;
            }

            // 1) For HTML report (relative link)
            String relPath = ReportUtils.takeScreenshotRelative(TestBase.driver, testName);
            ReportUtils.logScreenshot(relPath);

            // 2) For Extent report (base64)
            String base64 = ReportUtils.takeScreenshotBase64(TestBase.driver);
            if (test != null) {
                test.fail("Screenshot",
                        MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build()
                );
            }

        } catch (Exception e) {
            Reporter.log("⚠️ Screenshot capture failed: " + e.getMessage(), true);
            if (test != null) test.fail("Screenshot capture failed: " + e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.SKIP, "Test SKIPPED: " + result.getMethod().getMethodName());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        try {
            reports.flush();
        } finally {
            extentTest.remove();
            ExtentTestManager.removeTest();
        }
    }
}
