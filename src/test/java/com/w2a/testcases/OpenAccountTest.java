package com.w2a.testcases;

import com.w2a.base.TestBase;
import com.w2a.utilities.TestUtils;
import org.openqa.selenium.Alert;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.Hashtable;

public class OpenAccountTest extends TestBase {


    public OpenAccountTest() throws IOException {
    }

    @Test(dataProviderClass=TestUtils.class ,dataProvider="dp")
    public void openAccountTest(Hashtable<String,String> data) throws InterruptedException {

        click("bmlBtn_XPATH");
        click("openAccountButton_XPATH");
        select("customerInput_XPATH", data.get("customer"));
        select("currencyInput_XPATH", data.get("currency"));
        click("proccessButton_XPATH");

        Thread.sleep(2000);
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        alert.accept();
    }




}
