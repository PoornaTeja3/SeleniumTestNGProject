package com.teja.tests;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.bonigarcia.wdm.WebDriverManager;

public class CSV_LoginTest {

    WebDriver driver;

    @BeforeMethod
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://www.saucedemo.com/");
    }

    @DataProvider(name = "csvData")
    public Object[][] getCSVData() throws Exception {

        // CSV file path
        String path = System.getProperty("user.dir") + "\\src\\test\\resources\\TestData.csv";

        List<Object[]> dataList = new ArrayList<>();

        BufferedReader br = new BufferedReader(new FileReader(path));
        String line;

        // Skip header row
        br.readLine();

        while ((line = br.readLine()) != null) {

            String[] values = line.split(",");

            String username = values[0];
            String password = values[1];
            String expectedResult = values[2];

            dataList.add(new Object[] { username, password, expectedResult });
        }

        br.close();

        return dataList.toArray(new Object[0][0]);
    }

    @Test(dataProvider = "csvData")
    public void loginTest(String username, String password, String expectedResult) throws InterruptedException {

        driver.findElement(By.id("user-name")).clear();
        driver.findElement(By.id("user-name")).sendKeys(username);

        driver.findElement(By.id("password")).clear();
        driver.findElement(By.id("password")).sendKeys(password);

        driver.findElement(By.id("login-button")).click();

        Thread.sleep(1500);

        if (expectedResult.equalsIgnoreCase("success")) {
            Assert.assertTrue(driver.getCurrentUrl().contains("inventory"),
                    "Expected SUCCESS but login failed!");
        } else {
            Assert.assertTrue(driver.getPageSource().contains("Epic sadface"),
                    "Expected FAIL but login passed!");
        }
    }

    @AfterMethod
    public void tearDown() {
        driver.quit();
    }
}

