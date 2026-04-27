package com.framework.pages;

import org.openqa.selenium.WebDriver;

public class GooglePage extends BasePage {

    public GooglePage(WebDriver driver) {
        super(driver);
    }

    public void navigateToGoogle() {
        driver.get("https://www.google.com");
    }

    public String getPageTitle() {
        return driver.getTitle();
    }
}
