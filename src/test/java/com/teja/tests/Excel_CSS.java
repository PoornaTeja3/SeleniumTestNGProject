package com.teja.tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.openqa.selenium.By;

import java.io.FileInputStream;
import java.time.Duration;

import org.testng.annotations.Test;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.AfterMethod;

import org.testng.Assert;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Excel_CSS {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeMethod
    public void setup() {

        driver = new ChromeDriver();
        driver.get("https://www.saucedemo.com/");
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.manage().window().maximize();

        String title = driver.getTitle();
        Assert.assertEquals(title, "Swag Labs");
    }

    @DataProvider(name = "ExcelSheet")
    public Object[][] getExcel() throws Exception {

        FileInputStream file = new FileInputStream(
                "C:\\Users\\poorn\\eclipse-workspace\\SeleniumTestNGProject\\src\\test\\resources\\TestData.xlsx"
        );

        Workbook workbook = new XSSFWorkbook(file);
        Sheet sheet = workbook.getSheet("Sheet1");

        int rowCount = sheet.getLastRowNum();
        int colCount = sheet.getRow(0).getLastCellNum();

        Object[][] data = new Object[rowCount][colCount];

        for (int i = 1; i <= rowCount; i++) {
            for (int j = 0; j < colCount; j++) {
                data[i - 1][j] = sheet.getRow(i).getCell(j).toString();
            }
        }

        workbook.close();
        return data;
    }

    @Test(dataProvider = "ExcelSheet")
    public void loginTest(String Username, String Password, String ExpectedResult) {

        // ✅ CSS Selectors
        driver.findElement(By.cssSelector("#user-name")).sendKeys(Username);
        driver.findElement(By.cssSelector("#password")).sendKeys(Password);
        driver.findElement(By.cssSelector("#login-button")).click();

        if (ExpectedResult.equals("success")) {
            Assert.assertTrue(driver.getCurrentUrl().contains("inventory"));
        } else {
            Assert.assertTrue(driver.getPageSource().contains("Epic sadface"));
        }
    }

    @AfterMethod
    public void close() {
        driver.quit();
    }
}
