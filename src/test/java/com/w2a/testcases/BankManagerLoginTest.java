package com.w2a.testcases;

import com.w2a.base.TestBase;
import com.w2a.utilities.ReportUtils;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.Test;

import java.io.IOException;


public class BankManagerLoginTest extends TestBase {


    public BankManagerLoginTest() throws IOException {
    }

    @Test
    public void loginAsBankManager() throws InterruptedException {


        System.setProperty("org.uncommons.reportng.escape-output", "false");
        log.debug("Inside LoginTest");
        click("bmlBtn_XPATH");
        log.debug("Clicking on Bank Manager Login button");

        Assert.assertTrue(isElementPresent(By.xpath(OR.getProperty("addCustomerButton_XPATH"))), "Login not successfully");
        log.debug("Login successful, add customer button found");
        Reporter.log("Login successful, add customer button found", true);

    }
}
