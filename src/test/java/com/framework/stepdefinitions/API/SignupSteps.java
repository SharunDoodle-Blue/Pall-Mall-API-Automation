package com.framework.stepdefinitions.API;

import io.cucumber.java.en.*;
import io.cucumber.datatable.DataTable;
import io.restassured.response.Response;

import com.framework.services.Signup;
import com.framework.utils.*;

import java.util.*;
import java.util.stream.Collectors;

public class SignupSteps {

    private final Signup signup = new Signup();
    private final CustomSoftAssert softAssert = new CustomSoftAssert();

    private Response response;
    private Signup.SuccessResponseData successResponse;
    private Signup.ErrorResponseData errorResponse;

    // ================= REQUEST =================
    @Given("user sends signup request")
    public void userSendsSignupRequest(DataTable dt) throws Exception {

        Map<String, String> payload =
                new HashMap<>(dt.asMaps(String.class, String.class).get(0));

        payload.replaceAll(this::resolveValue);

        response = signup
                .buildRequest(payload)
                .post();

        FrameworkLogger.info("REQUEST PAYLOAD: " + payload);
        FrameworkLogger.info("RESPONSE: " + response.asPrettyString());
    }

    // ================= WITHOUT HEADERS =================
    @Given("user sends signup request without headers")
    public void userSendsSignupWithoutHeaders(DataTable dt) throws Exception {

        Map<String, String> payload =
                new HashMap<>(dt.asMaps(String.class, String.class).get(0));

        payload.replaceAll(this::resolveValue);

        response = signup
                .buildRequest(payload)
                .postWithoutHeaders();
    }

    // ================= STATUS =================
    @Then("status code should be {int}")
    public void verifyStatusCode(int expectedStatusCode) {

        softAssert.assertEqualsWithLog(
                response.getStatusCode(),
                expectedStatusCode,
                "Validate status code"
        );

        softAssert.assertAll();
    }

    // ================= SUCCESS =================
    @And("response should contain valid success data")
    public void verifySuccessResponse() {

        successResponse = signup.getSuccessResponseData();

        softAssert.assertNotNullWithLog(successResponse, "Response should not be null");
        softAssert.assertTrueWithLog(successResponse.isSuccess(), "Success flag should be true");

        softAssert.assertNotNullWithLog(successResponse.getData().getUser().getId(), "User ID should not be null");
        softAssert.assertNotNullWithLog(successResponse.getData().getUser().getEmail(), "Email should not be null");
        softAssert.assertNotNullWithLog(successResponse.getData().getAccessToken(), "Access token should not be null");

        softAssert.assertTrueWithLog(successResponse.getData().getUser().isActive(), "User should be active");

        softAssert.assertAll();
    }

    @Then("response should contain error message {string}, {string}, {string}, {string}, {string}, {string}")
    public void response_should_contain_error_message(String string, String string2, String string3, String string4, String string5, String string6) {
    // Write code here that turns the phrase above into concrete actions
    throw new io.cucumber.java.PendingException();
}

    // ================= SINGLE ERROR =================
    @And("response should contain error message {string}")
    public void verifyErrorMessage(String expectedMessage) {

        ScenarioContext.setExpectedError(expectedMessage);

        List<String> actualMessages = getNormalizedMessages();

        boolean match = matchError(expectedMessage, actualMessages);

        softAssert.assertTrueWithLog(
                match,
                buildErrorLog(List.of(expectedMessage), actualMessages)
        );

        softAssert.assertAll();
    }

    // ================= MULTIPLE ERRORS =================
    @And("response should contain error messages")
    public void verifyMultipleErrors(DataTable dt) {

        List<String> expectedMessages = dt.asList();
        List<String> actualMessages = getNormalizedMessages();

        for (String expected : expectedMessages) {

            boolean match = matchError(expected, actualMessages);

            softAssert.assertTrueWithLog(
                    match,
                    buildErrorLog(List.of(expected), actualMessages)
            );
        }

        softAssert.assertAll();
    }

    // ================= FETCH + NORMALIZE =================
    private List<String> getNormalizedMessages() {

        errorResponse = signup.getErrorResponseData();

        softAssert.assertNotNullWithLog(errorResponse, "Error response should not be null");

        List<String> messages = errorResponse.getMessage();

        softAssert.assertNotNullWithLog(messages, "Error message list should not be null");

        return messages.stream()
                .filter(Objects::nonNull)
                .map(this::normalize)
                .collect(Collectors.toList());
    }

    // ================= MATCH LOGIC =================
    private boolean matchError(String expected, List<String> actualMessages) {

        String normalizedExpected = normalize(expected);

        return actualMessages.stream()
                .map(this::normalize)
                .anyMatch(actual -> {

                    // 🔥 SPECIAL CASE: ROLE VALIDATION
                    if (normalizedExpected.contains("role must be one of")) {
                        return isRoleErrorMatch(normalizedExpected, actual);
                    }

                    // 🔥 GENERIC VALIDATION
                    return actual.equals(normalizedExpected)
                            || actual.contains(normalizedExpected);
                });
    }

    // ================= ROLE MATCH =================
    private boolean isRoleErrorMatch(String expected, String actual) {

        if (!actual.contains("role must be one of the following values")) {
            return false;
        }

        Set<String> expectedRoles = extractRoles(expected);
        Set<String> actualRoles = extractRoles(actual);

        return actualRoles.containsAll(expectedRoles);
    }

    // ================= ROLE EXTRACT =================
    private Set<String> extractRoles(String message) {

        return Arrays.stream(message
                .replaceAll(".*values:", "")
                .split("[,\\s]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
    }

    // ================= NORMALIZER =================
    private String normalize(String value) {

        if (value == null) return "";

        return value
                .replaceAll("[\\[\\]\"]", "")
                .replaceAll(",", " ")        // 🔥 critical fix
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase();
    }

    // ================= LOG =================
    private String buildErrorLog(List<String> expected, List<String> actual) {

        return "<pre><b>❌ ERROR VALIDATION FAILED</b>\n" +
                "Expected : " + expected + "\n" +
                "Actual   : " + actual +
                "</pre>";
    }

    // ================= VALUE RESOLVER =================
    private String resolveValue(String field, String value) {

        if (value == null) return null;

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

            case "[DUPLICATE_EMAIL]":
                return TestDataGenerator.duplicateEmail();

            case "[WEAK_PASSWORD]":
                return TestDataGenerator.weakPassword();

            case "[FUTURE_DOB]":
                return TestDataGenerator.futureDOB();

            case "[INVALID_DOB]":
                return TestDataGenerator.invalidDOB();

            case "[SPECIAL_NAME]":
                return TestDataGenerator.specialCharName();

            case "[SHORT_PHONE]":
                return TestDataGenerator.shortPhone();

            case "[LONG_NAME]":
                return TestDataGenerator.longInvalidName();

            case "[LONG_PHONE]":
                return TestDataGenerator.longPhone();

            case "[ALPHA_PHONE]":
                return TestDataGenerator.alphaPhone();

            case "[LONG_EMAIL]":
                return TestDataGenerator.longEmail();

            case "[INVALID_ROLE]":
                return TestDataGenerator.invalidRole();

            default:
                return value;
        }
    }

    // ================= RANDOM GENERATOR =================
    private String generateRandomByField(String field) {

        switch (field) {
            case "email":
                return TestDataGenerator.randomEmail();

            case "phoneNumber":
                return TestDataGenerator.randomPhone();

            case "name":
                return TestDataGenerator.randomName();

            case "dob":
                return TestDataGenerator.validDOB();

            case "password":
                return TestDataGenerator.strongPassword();

            default:
                return "AUTO_" + System.currentTimeMillis();
        }
    }
}