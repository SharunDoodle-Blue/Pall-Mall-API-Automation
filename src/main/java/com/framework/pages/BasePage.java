package com.framework.pages;

import com.framework.utils.ElementUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

public class BasePage{
    protected WebDriver driver;
    protected ElementUtil elementUtil;
    protected Actions actions;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.elementUtil = new ElementUtil(driver);
        this.actions = new Actions(driver);
    }

    // --- Basic Web Actions ---
    public void clickElement(By locator) {
        elementUtil.doClick(locator);
    }

    public void enterText(By locator, String text) {
        elementUtil.doSendKeys(locator, text);
    }

    public String getText(By locator) {
        return elementUtil.doGetText(locator);
    }

    public boolean isElementDisplayed(By locator) {
        return elementUtil.doIsDisplayed(locator);
    }

    // --- Dropdown Actions ---
    public void selectDropdownByIndex(By locator, int index) {
        elementUtil.doSelectDropDownByIndex(locator, index);
    }

    public void selectDropdownByValue(By locator, String value) {
        elementUtil.doSelectDropDownByValue(locator, value);
    }

    public void selectDropdownByVisibleText(By locator, String text) {
        elementUtil.doSelectDropDownByVisibleText(locator, text);
    }

    public java.util.List<WebElement> getDropDownOptions(By locator) {
        return elementUtil.getDropDownOptions(locator);
    }

    public int getDropDownOptionsCount(By locator) {
        return elementUtil.getDropDownOptionsCount(locator);
    }

    public void deselectAllOptions(By locator) {
        elementUtil.doDeselectAll(locator);
    }

    public void deselectOptionByIndex(By locator, int index) {
        elementUtil.doDeselectByIndex(locator, index);
    }

    public void deselectOptionByValue(By locator, String value) {
        elementUtil.doDeselectByValue(locator, value);
    }

    public void deselectOptionByVisibleText(By locator, String text) {
        elementUtil.doDeselectByVisibleText(locator, text);
    }

    // --- Mouse Actions ---
    public void hoverOverElement(By locator) {
        WebElement element = elementUtil.getElement(locator);
        actions.moveToElement(element).build().perform();
    }

    public void rightClick(By locator) {
        WebElement element = elementUtil.getElement(locator);
        actions.contextClick(element).build().perform();
    }

    public void doubleClick(By locator) {
        WebElement element = elementUtil.getElement(locator);
        actions.doubleClick(element).build().perform();
    }

    public void dragAndDrop(By sourceLocator, By targetLocator) {
        WebElement sourceElement = elementUtil.getElement(sourceLocator);
        WebElement targetElement = elementUtil.getElement(targetLocator);
        actions.dragAndDrop(sourceElement, targetElement).build().perform();
    }

    public void clickAndHold(By locator) {
        WebElement element = elementUtil.getElement(locator);
        actions.clickAndHold(element).build().perform();
    }
    
    // --- Keyboard Actions ---
    public void pressEnter(By locator) {
        WebElement element = elementUtil.getElement(locator);
        element.sendKeys(Keys.ENTER);
    }

    public void pressTab(By locator) {
        WebElement element = elementUtil.getElement(locator);
        element.sendKeys(Keys.TAB);
    }

    public void typeTextWithActions(By locator, String text) {
        WebElement element = elementUtil.getElement(locator);
        actions.sendKeys(element, text).build().perform();
    }

    public void copyText(By locator) {
        WebElement element = elementUtil.getElement(locator);
        element.sendKeys(Keys.chord(Keys.CONTROL, "c"));
    }

    public void pasteText(By locator) {
        WebElement element = elementUtil.getElement(locator);
        element.sendKeys(Keys.chord(Keys.CONTROL, "v"));
    }
}
