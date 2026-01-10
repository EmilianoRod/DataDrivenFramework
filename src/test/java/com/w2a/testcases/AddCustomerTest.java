package com.w2a.testcases;

import com.w2a.base.TestBase;
import com.w2a.utilities.TestUtils;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.Hashtable;

public class AddCustomerTest extends TestBase {


    public AddCustomerTest() throws IOException {
    }

    @Test(dataProviderClass= TestUtils.class, dataProvider="dp")
    public void addCustomerTest(Hashtable<String,String> data) throws Exception {

        if(!data.get("runmode").equalsIgnoreCase("Y")){
            throw new SkipException("Skipping test as a Run Mode is NO: " + data.get("firstname") + " " + data.get("lastname"));
        }

        System.out.println("DATA = " + data);
        System.out.println("firstname=" + data.get("firstname"));
        System.out.println("lastname=" + data.get("lastname"));
        System.out.println("postcode=" + data.get("postcode"));
        System.out.println("runmode=" + data.get("runmode"));


        click("bmlBtn_XPATH");
        click("addCustomerButton_XPATH");
        type("firstNameInput_XPATH", data.get("firstname"));
        type("lastNameInput_XPATH", data.get("lastname"));
        type("postCodeInput_XPATH", data.get("postcode"));
        click("addCustomerSubmitButton_XPATH");

        Thread.sleep(2000);
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        Assert.assertTrue( alert.getText().contains(data.get("alerttext")));
        alert.accept();


    }



}
