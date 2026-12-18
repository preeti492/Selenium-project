package com.demo.bank;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.*;

class BankingFlowTest {
    private WebDriver driver;
    private WebDriverWait wait;
    private String loginUrl;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver(); // Selenium Manager resolves the Chrome driver.
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        Path page = Paths.get("D:/banking-demo/index.html");
        loginUrl = page.toUri().toString();
        driver.manage().window().maximize();
        driver.get(loginUrl);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void loginPageLoads() {
        assertEquals("Sign in | DemoBank", driver.getTitle());
        assertTrue(driver.findElement(By.id("loginForm")).isDisplayed());
    }

    @Test
    void loginRequiresAllFields() {
        assertTrue(driver.findElement(By.id("name")).getAttribute("required") != null);
        assertTrue(driver.findElement(By.id("email")).getAttribute("required") != null);
        assertTrue(driver.findElement(By.id("mobile")).getAttribute("required") != null);
        assertTrue(driver.findElement(By.id("password")).getAttribute("required") != null);
        assertFalse(isValid("loginForm"));
    }

    @Test
    void rejectsInvalidEmailAndMobileFormats() {
        driver.findElement(By.id("name")).sendKeys("Aanya Sharma");
        driver.findElement(By.id("email")).sendKeys("not-an-email");
        driver.findElement(By.id("mobile")).sendKeys("12345");
        driver.findElement(By.id("password")).sendKeys("Password1");
        assertFalse(isValid("loginForm"));
    }

    @Test
    void rejectsWeakPassword() {
        driver.findElement(By.id("name")).sendKeys("Aanya Sharma");
        driver.findElement(By.id("email")).sendKeys("aanya@example.com");
        driver.findElement(By.id("mobile")).sendKeys("9876543210");
        driver.findElement(By.id("password")).sendKeys("weakpass");
        assertFalse(isValid("loginForm"));
    }

    @Test
    void validLoginAndTransferShowUserAndTransactionOnReceipt() {
        driver.findElement(By.id("name")).sendKeys("Aanya Sharma");
        driver.findElement(By.id("email")).sendKeys("aanya@example.com");
        driver.findElement(By.id("mobile")).sendKeys("9876543210");
        driver.findElement(By.id("password")).sendKeys("Password1");
        assertTrue(isValid("loginForm"));
        driver.findElement(By.cssSelector("#loginForm button[type='submit']")).click();
        wait.until(d -> d.getCurrentUrl().contains("transfer.html"));

        driver.findElement(By.id("recipient")).sendKeys("Rahul Verma");
        driver.findElement(By.id("account")).sendKeys("123456789012");
        driver.findElement(By.id("ifsc")).sendKeys("ABCD0123456");
        driver.findElement(By.id("amount")).sendKeys("2500");
        driver.findElement(By.id("note")).sendKeys("Practice transfer");
        assertTrue(isValid("transferForm"));
        driver.findElement(By.cssSelector("#transferForm button[type='submit']")).click();
        wait.until(d -> d.getCurrentUrl().contains("confirmation.html"));

        assertEquals("Aanya Sharma", driver.findElement(By.id("receiptName")).getText());
        assertEquals("aanya@example.com", driver.findElement(By.id("receiptEmail")).getText());
        assertEquals("9876543210", driver.findElement(By.id("receiptMobile")).getText());
        assertEquals("Rahul Verma", driver.findElement(By.id("receiptRecipient")).getText());
        assertEquals("••••9012", driver.findElement(By.id("receiptAccount")).getText());
        assertEquals("ABCD0123456", driver.findElement(By.id("receiptIfsc")).getText());
        assertEquals("₹2500.00", driver.findElement(By.id("receiptAmount")).getText());
        assertEquals("Practice transfer", driver.findElement(By.id("receiptNote")).getText());
        assertTrue(driver.findElement(By.id("receiptReference")).getText().startsWith("DB-"));
    }

    @Test
    void rejectsTransferAmountAboveLimit() {
        loginSuccessfully();
        driver.findElement(By.id("recipient")).sendKeys("Rahul Verma");
        driver.findElement(By.id("account")).sendKeys("12345678");
        driver.findElement(By.id("ifsc")).sendKeys("ABCD0123456");
        driver.findElement(By.id("amount")).sendKeys("50001");
        assertFalse(isValid("transferForm"));
    }

    @Test
    void signOutClearsStoredDemoInformation() {
        loginSuccessfully();
        driver.findElement(By.id("recipient")).sendKeys("Rahul Verma");
        driver.findElement(By.id("account")).sendKeys("12345678");
        driver.findElement(By.id("ifsc")).sendKeys("ABCD0123456");
        driver.findElement(By.id("amount")).sendKeys("100");
        driver.findElement(By.id("transferForm")).submit();
        wait.until(d -> d.getCurrentUrl().contains("confirmation.html"));
        driver.findElement(By.id("signOut")).click();
        wait.until(d -> d.getCurrentUrl().contains("index.html"));
        assertEquals("null", driver.executeScript("return sessionStorage.getItem('demoUser')"));
        assertEquals("null", driver.executeScript("return sessionStorage.getItem('demoTransaction')"));
    }

    private boolean isValid(String formId) {
        return (Boolean) driver.executeScript(
                "return document.getElementById(arguments[0]).checkValidity()", formId);
    }

    private void loginSuccessfully() {
        driver.findElement(By.id("name")).sendKeys("Aanya Sharma");
        driver.findElement(By.id("email")).sendKeys("aanya@example.com");
        driver.findElement(By.id("mobile")).sendKeys("9876543210");
        driver.findElement(By.id("password")).sendKeys("Password1");
        driver.findElement(By.cssSelector("#loginForm button[type='submit']")).click();
        wait.until(d -> d.getCurrentUrl().contains("transfer.html"));
    }
}
