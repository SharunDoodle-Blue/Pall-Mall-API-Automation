package com.framework.stepdefinitions.web;

import com.framework.driver.DriverFactory;
import com.framework.pages.LoginPage;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

public class LoginPageSteps {

    private LoginPage loginPage = new LoginPage(DriverFactory.getDriver());

    @Given("user is on login page")
    public void user_is_on_login_page() {
        DriverFactory.getDriver().get("http://doodlebluelive.com:2091");
    }

    @When("user gets the title of the page")
    public void user_gets_the_title_of_the_page() {
        String title = loginPage.getLoginPageTitle();
        System.out.println("Page title is: " + title);
    }

    @When("user enters username {string}")
    public void user_enters_username(String username) {
        loginPage.enterUserName(username);
    }

    @When("user enters password {string}")
    public void user_enters_password(String password) {
        loginPage.enterPassword(password);
    }

    @When("user clicks on Submit button")
    public void user_clicks_on_submit_button() {
        loginPage.clickOnSubmit();
    }

    @Then("user gets an error message {string}")
    public void user_gets_an_error_message(String expectedErrorMessage) {
        String actualErrorMessage = loginPage.getErrorMessage();
        Assert.assertEquals(actualErrorMessage, expectedErrorMessage);
    }

    @Then("user gets a success message {string}")
    public void user_gets_a_success_message(String expectedSuccessMessage) {
        String actualSuccessMessage = loginPage.getSuccessMessage();
        Assert.assertEquals(actualSuccessMessage, expectedSuccessMessage);
    }

    @And("user type username {string}")
    public void userTypeUsername(String arg0) {
    }
}
