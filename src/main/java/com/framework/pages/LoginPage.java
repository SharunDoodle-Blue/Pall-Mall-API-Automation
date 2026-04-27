package com.framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage{

    // 1. By Locators: OR
    private By usernameId = By.id("username");
    private By passwordId = By.id("password");
    private By submitBtnId = By.id("submit");
    private By errorMessageLocator = By.id("error");
    private By successMessageLocator = By.cssSelector(".post-title");

    // 2. Constructor of the page class:
    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // 3. Page Actions: features(behavior) of the page the form of methods:
    public String getLoginPageTitle() {
        return driver.getTitle();
    }

    public boolean isSubmitBtnExist() {
        return elementUtil.doIsDisplayed(submitBtnId);
    }

    public void enterUserName(String username) {

        enterText(usernameId, username);
    }

    public void enterPassword(String pwd) {
        elementUtil.doSendKeys(passwordId, pwd);
    }

    public void clickOnSubmit() {
        elementUtil.doClick(submitBtnId);
    }

    public void doLogin(String un, String pwd) {
        enterUserName(un);
        enterPassword(pwd);
        clickOnSubmit();
    }
    
    public String getErrorMessage() {
        return elementUtil.doGetText(errorMessageLocator);
    }
    
    public String getSuccessMessage() {
        return elementUtil.doGetText(successMessageLocator);
    }
}
