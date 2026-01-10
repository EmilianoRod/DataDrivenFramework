package com.w2a.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.w2a.utilities.ExcelReader;
import com.w2a.utilities.ExtentManager;
import com.w2a.utilities.ExtentTestManager;
import com.w2a.utilities.ReportUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;

public class TestBase {

    /**
     * Base class for all test cases
     * WebDriver
     * Properties
     * Logs -
     * ExtentReports
     * DB
     * Excel
     * Mail
     * ReportNG, ExtentReports
     * Jenkins
     */

    public static WebDriver driver;
    public static Properties config = new Properties();
    public static Properties OR = new Properties();
    public static FileInputStream fis;
    protected static final Logger log = LogManager.getLogger("devpinoyLogger");
    public static ExcelReader excelReader = new ExcelReader("/Users/emilianorodriguez/Desktop/DataDrivenFramework/src/test/resources/excel/testdata.xlsx");
    public static WebDriverWait wait;
    public static final ExtentReports reports;
    public static String browser;

    static {
        try {
            reports = ExtentManager.getInstance();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }





    public TestBase() throws IOException {
    }


    @BeforeSuite
    public void setUp() throws RuntimeException {

        if(driver == null){
            FileInputStream fis = null;
            try {
                fis = new FileInputStream(System.getProperty("user.dir") + "/src/test/resources/properties/Config.properties");
            } catch (FileNotFoundException e) {
                throw new RuntimeException(e);
            }
            try {
                config.load(fis);
                log.debug("Config file loaded successfully");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            try {
                fis = new FileInputStream(System.getProperty("user.dir") + "/src/test/resources/properties/OR.properties");
            } catch (FileNotFoundException e) {
                throw new RuntimeException(e);
            }
            try {
                OR.load(fis);
                log.debug("OR file loaded successfully");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            if( (System.getenv("browser").equalsIgnoreCase("chrome") && (System.getenv("browser") != null))){
                browser = "chrome";
            }else{
                browser = System.getenv("browser");
            }
            config.setProperty("browser", browser);

            if(config.getProperty("browser").equalsIgnoreCase("chrome")){
                driver = new ChromeDriver();
                log.debug("Chrome driver initialized successfully");
            }

            driver.get(config.getProperty("testsiteurl"));
            log.debug("Test site URL opened successfully");
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(Long.parseLong(config.getProperty("implicit.wait"))));
            wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        }
    }





    public boolean isElementPresent(By by){
        try{
            driver.findElement(by);
            return true;
        }catch(NoSuchElementException e){
            return false;
        }
    }


    public void click(String locatorKey) {
        String locator = OR.getProperty(locatorKey);
        driver.findElement(By.xpath(locator)).click();

        if (ExtentTestManager.getTest() != null) {
            ExtentTestManager.getTest().log(Status.INFO, "Clicking on: " + locatorKey);
        }
    }

    public void type(String locatorKey, String text) {
        String locator = OR.getProperty(locatorKey);
        driver.findElement(By.xpath(locator)).sendKeys(text);

        if (ExtentTestManager.getTest() != null) {
            ExtentTestManager.getTest().log(Status.INFO,
                    "Typing on: " + locatorKey + " -> " + text
            );
        }
    }

    public void select(String locatorKey, String option) {
        String xpath = OR.getProperty(locatorKey);

        if (xpath == null) {
            throw new RuntimeException("Locator not found in OR.properties: " + locatorKey);
        }

        WebElement dropdown = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath))
        );

        Select select = new Select(dropdown);
        select.selectByVisibleText(option);

        if (ExtentTestManager.getTest() != null) {
            ExtentTestManager.getTest().log(Status.INFO,
                    "Selecting '" + option + "' from: " + locatorKey);
        }
    }

    public static void verifyEquals(String actual, String expected) {
        try {
            Assert.assertEquals(actual, expected);
        } catch (Throwable e) {

            // Log failure message
            if (ExtentTestManager.getTest() != null) {
                ExtentTestManager.getTest()
                        .log(Status.FAIL, "Verification failed: " + e.getMessage());
            }

            // Capture + attach screenshot
            try {
                if (TestBase.driver != null && ExtentTestManager.getTest() != null) {

                    // Base64 for Extent
                    String base64 = ReportUtils.takeScreenshotBase64(TestBase.driver);

                    ExtentTestManager.getTest().fail(
                            "Screenshot on failure",
                            MediaEntityBuilder
                                    .createScreenCaptureFromBase64String(base64)
                                    .build()
                    );
                }
            } catch (Exception screenshotError) {
                if (ExtentTestManager.getTest() != null) {
                    ExtentTestManager.getTest()
                            .warning("Failed to capture screenshot: " + screenshotError.getMessage());
                }
            }

            // IMPORTANT: rethrow so TestNG marks the test as FAILED
            throw e;
        }
    }



    @AfterSuite
    public void tearDown(){
        if(driver != null){
            driver.quit();
        }
        log.debug("Test suite completed successfully");
    }

    @AfterMethod(alwaysRun = true)
    public void goHomeAfterEachTest(ITestResult result) {
        try {
            if (driver != null) {
                driver.manage().deleteAllCookies(); // optional but helps isolation
                driver.navigate().to(config.getProperty("testsiteurl"));
            }
        } catch (Exception e) {
            // last resort: if browser is in a bad state
            // you can log here if you wants
        }
    }

}
