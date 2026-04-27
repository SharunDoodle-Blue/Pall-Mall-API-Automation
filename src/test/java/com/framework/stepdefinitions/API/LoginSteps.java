package com.framework.stepdefinitions.API;

import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.json.simple.parser.ParseException;
import com.framework.utils.FrameworkLogger;
import com.framework.utils.TestDataGenerator;
import com.framework.auth.TokenManager;
import com.framework.services.Login;
import com.framework.utils.CustomSoftAssert;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.cucumber.datatable.DataTable;

public class LoginSteps {
    private final Login login = new Login();
    private final CustomSoftAssert customSoftAssert = new CustomSoftAssert();
    private Response response;
    private Login.SuccessResponseData successResponse;
    private Login.ErrorResponseData errorResponse;

    @Given("the user send post request to Login service endpoint")
    public void sendRequestToServiceEndpoint(DataTable dt) throws JsonProcessingException, ParseException {

        Map<String, String> payload = new HashMap<>(
                dt.asMaps(String.class, String.class).get(0));

        payload.replaceAll(this::resolveValue);

        response = login.buildRequest(payload).post();

        FrameworkLogger.info(response.prettyPrint());
    }

    @Given("the user send post request to Login service endpoint without headers")
    public void sendRequestToServiceEndpointWithoutHeaders(DataTable dt) throws JsonProcessingException {
        Map<String, String> payload = dt.asMaps(String.class, String.class).get(0);
        payload.replaceAll(this::resolveValue);

        response = login.buildRequest(payload).postWithoutHeaders();
        FrameworkLogger.info(response.prettyPrint());
    }

    @Then("the user should get status code for Login endpoint as {int}")
    public void verifystatusCode(int expectedStatusCode) {
        String actualStatusCode = String.valueOf(response.getStatusCode());
        System.out.println("Actual Status Code: " + actualStatusCode);
        Assert.assertEquals(response.getStatusCode(), expectedStatusCode);
    }

    @Then("the user verify the success schema of the response returned as expected for Login service endpoint")
    public void verifySuccessSchema() {
        login.serializeSuccessResponse();
        login.validateSuccessResponseSchema();
        FrameworkLogger.info("Schema validation passed - response deserialized successfully");
    }

    @And("the user verify the success response body should contain valid data for Login service endpoint")
    public void verifySuccessResponseBody() {

        successResponse = login.getSuccessResponseData();

        customSoftAssert.assertNotNull(successResponse, "Response should not be null");

        // 🔥 FIX: LOGIN SHOULD BE 200
        customSoftAssert.assertEquals(successResponse.getStatusCode(), 200,
                "Status code mismatch in response body");

        customSoftAssert.assertTrue(
                successResponse.getMessage().toLowerCase().contains("success"),
                "Success message is incorrect");

        customSoftAssert.assertNotNull(successResponse.getData(), "Response data should not be null");

        String token = successResponse.getData().getAccessToken();

        customSoftAssert.assertNotNull(token, "Auth token should not be null");
        customSoftAssert.assertTrue(token.length() > 10, "Token looks invalid");

        customSoftAssert.assertNotNull(successResponse.getData().getUser(),
                "User details should not be null");

        // Store token for future API calls
        long expiresIn = 3600;
        TokenManager.clear(); // Clear any existing token to avoid confusion
        TokenManager.refreshToken(); // Force refresh to store the new token
        FrameworkLogger.info("🔐 Token stored for chaining: " + token);

        customSoftAssert.assertAll();
    }

    @Then("the user verify the error schema of the response returned as expected for Login service endpoint")
    public void verifyErrorSchema() {
        login.serializeErrorResponse();
        login.validateErrorResponseSchema();
    }

    @And("^the user verify the error response body should contain valid data for Login service endpoint with (.+) and (.+)$")
    public void verifyErrorResponseBody(String errorCode, String errorMessage) {
        errorResponse = login.getErrorResponseData();

        customSoftAssert.assertNotNull(errorResponse, "Error response should not be null");
        customSoftAssert.assertEquals(String.valueOf(errorResponse.getStatusCode()), errorCode,
                "Status code mismatch in error response body");

        List<String> actualMessages = errorResponse.getMessage();
        customSoftAssert.assertNotNull(actualMessages, "Error message list should not be null");
        customSoftAssert.assertTrue(actualMessages.stream()
                .filter(Objects::nonNull)
                .map(this::normalize)
                .anyMatch(msg -> msg.contains(normalize(errorMessage))),
                "Error message mismatch: expected to find [" + errorMessage + "] in " + actualMessages);

        customSoftAssert.assertNotNull(errorResponse.getTimestamp(), "Timestamp should not be null");
        customSoftAssert.assertNotNull(errorResponse.getPath(), "Path should not be null");
        customSoftAssert.assertNotNull(errorResponse.getMethod(), "HTTP method should not be null");

        customSoftAssert.assertAll();
    }

    @And("the user verify the error response body should contain error message {string}")
    public void verifyErrorMessage(String expectedMessage) {
        errorResponse = login.getErrorResponseData();

        customSoftAssert.assertNotNull(errorResponse, "Error response should not be null");
        List<String> actualMessages = errorResponse.getMessage();
        customSoftAssert.assertNotNull(actualMessages, "Error message list should not be null");

        boolean match = actualMessages.stream()
                .filter(Objects::nonNull)
                .map(this::normalize)
                .anyMatch(msg -> msg.contains(normalize(expectedMessage)));

        customSoftAssert.assertTrue(match,
                "Expected error message not found. Expected: " + expectedMessage + " Actual: " + actualMessages);
        customSoftAssert.assertAll();
    }

    @And("the user verify the error response body should contain error messages")
    public void verifyMultipleErrors(DataTable dt) {
        errorResponse = login.getErrorResponseData();

        customSoftAssert.assertNotNull(errorResponse, "Error response should not be null");
        List<String> actualMessages = errorResponse.getMessage();
        customSoftAssert.assertNotNull(actualMessages, "Error message list should not be null");

        List<String> expectedMessages = dt.asList().stream()
                .map(this::normalize)
                .collect(Collectors.toList());

        List<String> normalizedActual = actualMessages.stream()
                .filter(Objects::nonNull)
                .map(this::normalize)
                .collect(Collectors.toList());

        for (String expected : expectedMessages) {
            boolean match = normalizedActual.stream().anyMatch(actual -> actual.contains(expected));
            customSoftAssert.assertTrue(match,
                    "Expected error message not found: " + expected + " Actual: " + actualMessages);
        }

        customSoftAssert.assertAll();
    }

    private String resolveValue(String field, String value) {
        if (value == null)
            return null;

        switch (value.toUpperCase()) {
            case "[RANDOM]":
                return generateRandomByField(field);
            case "[EMPTY]":
            case "\"\"":
                return "";
            case "[NULL]":
                return null;
            case "[INVALID_EMAIL]":
                return TestDataGenerator.invalidEmail();
            case "[SPECIAL_CHAR_EMAIL]":
                return TestDataGenerator.specialCharEmail();
            case "[WEAK_PASSWORD]":
                return TestDataGenerator.weakPassword();
            default:
                return value;
        }
    }

    private String generateRandomByField(String field) {
        switch (field) {
            case "email":
                return TestDataGenerator.randomEmail();
            case "device":
                return "website";
            case "rememberMe":
                return "true";
            default:
                return "AUTO_" + System.currentTimeMillis();
        }
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.replaceAll("[\\[\\]\\\"]", "")
                .replaceAll(",", " ")
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase();
    }
}
