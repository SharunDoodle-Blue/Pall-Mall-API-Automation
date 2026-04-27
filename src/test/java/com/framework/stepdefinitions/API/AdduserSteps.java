package com.framework.stepdefinitions.API;

import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.json.simple.parser.ParseException;
import com.framework.utils.FrameworkLogger;
import com.github.dockerjava.core.dockerfile.DockerfileStatement.Add;
import com.framework.services.AddUser;
import com.framework.utils.CustomSoftAssert;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.cucumber.datatable.DataTable;

public class AdduserSteps {
    private AddUser addUser = new AddUser();
    CustomSoftAssert customSoftAssert = new CustomSoftAssert();
    private Response response;
    private AddUser.SuccessResponseData successResponse; 
    private AddUser.ErrorResponseData errorResponse;

    @Given("the user send post request to Add-user service endpoint")
    public void sendRequestToServiceEndpoint(DataTable dt) throws JsonProcessingException, ParseException {
    List<Map<String, String>> userData= dt.asMaps(String.class, String.class);
    addUser.requestBody(userData.get(0));
        try {
            addUser.buildRequestBodywithUserData(userData.get(0));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
   
        response = addUser.post();
        FrameworkLogger.info(response.prettyPrint());
    }

    @Then("the user should get status code for Add-user endpoint as {int}")
    public void verifystatusCode(int expectedStatusCode) {
        Assert.assertEquals(response.getStatusCode(),expectedStatusCode);
    }

    @Then("the user verify the success schema of the response returned as expected for Add-user service endpoint")
    public void verifySuccessSchema() {
        addUser.validateSuccessResponseSchema();
        FrameworkLogger.info("Schema validation passed - response deserialized successfully");
    }

    @And("the user verify the success response body should contain valid data for Add-user service endpoint")
    public void verifySuccessResponseBody() {
    addUser.validateSuccessResponse();
    }

    @Then("the user verify the error schema of the response returned as expected for Add-user service endpoint")
    public void verifyErrorSchema() {
        addUser.validateErrorResponseSchema();
    }

    @And("^the user verify the error response body should contain valid data for Add-user service endpoint with (.+) and (.+)$")
    public void verifyErrorResponseBody(String errorCode, String errorMessage) {
        addUser.validateErrorResponse(errorCode, errorMessage);
    }
}