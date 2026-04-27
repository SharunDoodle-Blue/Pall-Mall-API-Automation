package com.framework.stepdefinitions.web;

import com.framework.driver.DriverFactory;
import com.framework.pages.GooglePage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.testng.Assert;

public class GooglePageSteps {

    private GooglePage googlePage = new GooglePage(DriverFactory.getDriver());

    @Given("user navigates to Google homepage")
    public void user_navigates_to_google_homepage() {
        googlePage.navigateToGoogle();
    }

    @Then("user verifies the page title is {string}")
    public void user_verifies_the_page_title_is(String expectedTitle) {
        String actualTitle = googlePage.getPageTitle();
        Assert.assertEquals(actualTitle, expectedTitle);
    }
}
