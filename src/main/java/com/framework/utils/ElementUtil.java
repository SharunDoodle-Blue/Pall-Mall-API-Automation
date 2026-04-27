package com.framework.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ElementUtil {
    private WebDriver driver;
    private WebDriverWait wait;
    private final int DEFAULT_TIMEOUT = 10;

    public ElementUtil(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
    }

    public WebElement getElement(By locator) {
        return driver.findElement(locator);
    }

    public void doSendKeys(By locator, String value) {
        WebElement element = waitForElementVisible(locator, DEFAULT_TIMEOUT);
        element.clear();
        element.sendKeys(value);
    }

    public void doClick(By locator) {
        WebElement element = waitForElementClickable(locator, DEFAULT_TIMEOUT);
        element.click();
    }

    public String doGetText(By locator) {
        return waitForElementVisible(locator, DEFAULT_TIMEOUT).getText();
    }

    public boolean doIsDisplayed(By locator) {
        return getElement(locator).isDisplayed();
    }

    public WebElement waitForElementVisible(By locator, int timeoutInSeconds) {
        WebDriverWait localWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
        return localWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForElementClickable(By locator, int timeoutInSeconds) {
        WebDriverWait localWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
        return localWait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public void doSelectDropDownByIndex(By locator, int index) {
        Select select = new Select(getElement(locator));
        select.selectByIndex(index);
    }

    public void doSelectDropDownByValue(By locator, String value) {
        Select select = new Select(getElement(locator));
        select.selectByValue(value);
    }

    public void doSelectDropDownByVisibleText(By locator, String text) {
        Select select = new Select(getElement(locator));
        select.selectByVisibleText(text);
    }

    public java.util.List<WebElement> getDropDownOptions(By locator) {
        Select select = new Select(getElement(locator));
        return select.getOptions();
    }

    public int getDropDownOptionsCount(By locator) {
        return getDropDownOptions(locator).size();
    }

    // --- Deselect Methods ---
    public void doDeselectAll(By locator) {
        Select select = new Select(getElement(locator));
        select.deselectAll();
    }

    public void doDeselectByIndex(By locator, int index) {
        Select select = new Select(getElement(locator));
        select.deselectByIndex(index);
    }

    public void doDeselectByValue(By locator, String value) {
        Select select = new Select(getElement(locator));
        select.deselectByValue(value);
    }

    public void doDeselectByVisibleText(By locator, String text) {
        Select select = new Select(getElement(locator));
        select.deselectByVisibleText(text);
    }
}
