package com.framework.services;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.mapper.ObjectMapperType;
import com.fasterxml.jackson.databind.MapperFeature;
import lombok.SneakyThrows;
import lombok.Data;
import org.json.simple.JSONObject;
import com.framework.services.baseservices.BaseRestService;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.json.simple.parser.ParseException;
import org.json.simple.parser.JSONParser;
import java.net.MalformedURLException;
import com.framework.utils.FrameworkLogger;
import com.framework.config.AppConfig;

public class AddUser extends BaseRestService {

    // ✅ FIXED endpoint
    String endPointUrl = "/api/v1/users/add-user";

    SuccessResponseData successResponseBody;
    ErrorResponseData errorResponseData;
    RequestBody finalRequestBody;

    private HashMap<String, String> setupHeaders() {
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Accept", "*/*");
        headers.put("Content-Type", "application/json");
        return headers;
    }

    public JSONObject updateRequestBodyAsPerDataInput(JSONObject reqBody, String fieldName, String action) {
String[] actionField = fieldName.split("\\.");
String key = actionField[0];
String subKey = actionField.length > 1 ? actionField[1] : null;

switch (action.toLowerCase()) {
    case "remove":
      if (subKey != null && reqBody.get(key) instanceof JSONObject) {
        ((JSONObject) reqBody.get(key)).remove(subKey);
      } else {
        reqBody.remove(key);
      }
      break;

    case "null":
      if (subKey != null && reqBody.get(key) instanceof JSONObject) {
        ((JSONObject) reqBody.get(key)).put(subKey, "");
      } else {
        reqBody.put(key, "");
      }
      break;

      default:
        // Optionally handle unknown actions
        throw new IllegalArgumentException("Unsupported action: " + action);
}

return reqBody;
}


    public void buildRequestBodywithUserData(Map<String, String> payLoad) throws JsonProcessingException {
 if (finalRequestBody == null) {
            FrameworkLogger.info("finalRequestBody is null, skipping buildRequestBodywithUserData");
            return;
        }
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> map = mapper.convertValue(finalRequestBody, Map.class);
        mapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
        String fieldName = payLoad.get("fieldName");
        String action = payLoad.get("action");
        if (fieldName != null && action != null) {
            finalRequestBody = mapper.readValue(
                    updateRequestBodyAsPerDataInput(new JSONObject(map), fieldName, action)
                            .toString(),
                    RequestBody.class);
            FrameworkLogger.info("Modified Request Body: " + new ObjectMapper().writeValueAsString(finalRequestBody));
            System.out.println("Modified Request Body: " + new ObjectMapper().writeValueAsString(finalRequestBody));
        }
}

    @SneakyThrows
    public RequestBody requestBody() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
        return finalRequestBody = mapper.readValue(requestBody, RequestBody.class);
    }

    @SneakyThrows
    public RequestBody requestBody(Map<String, String> payload) throws JsonProcessingException, ParseException {

        JSONObject reqBody = (JSONObject) new JSONParser().parse(requestBody);

        reqBody.put("email", payload.get("email"));
        reqBody.put("firstName", payload.get("firstName"));
        reqBody.put("lastName", payload.get("lastName"));
        reqBody.put("role", payload.get("role"));
        reqBody.put("department", payload.get("department"));
        reqBody.put("password", payload.get("password"));
        reqBody.put("phoneNumber", payload.get("phoneNumber"));
        reqBody.put("twoFaEnabled", payload.get("twoFaEnabled"));
        reqBody.put("sendWelcomeEmail", payload.get("sendWelcomeEmail"));
        reqBody.put("additionalNotes", payload.get("additionalNotes"));

        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);

        finalRequestBody = mapper.readValue(reqBody.toString(), RequestBody.class);
        return finalRequestBody;
    }

    public AddUser() {
        try {
            hostAddress = new URL(AppConfig.getAppUrl());
        } catch (MalformedURLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public Response post() throws JsonProcessingException {

        HashMap<String, String> headers = setupHeaders();
        RequestBody requestBodyObj = finalRequestBody != null ? finalRequestBody : requestBody();

        FrameworkLogger.info("========== API REQUEST ==========");
        FrameworkLogger.info("Endpoint: " + AppConfig.getAppUrl() + endPointUrl);
        FrameworkLogger.info("Headers: " + headers);
        FrameworkLogger.info("Request Body: " + new ObjectMapper().writeValueAsString(requestBodyObj));
        FrameworkLogger.info("=================================");

        RequestSpecification requestSpec = baseRequestSpec()
                .headers(headers)
                .body(requestBodyObj, ObjectMapperType.GSON);

        setResponse(post(requestSpec, endPointUrl));

        FrameworkLogger.info("========== API RESPONSE ==========");
        FrameworkLogger.info("Status Code: " + getResponse().getStatusCode());
        FrameworkLogger.info("Response Body: " + getResponse().getBody().asString());
        FrameworkLogger.info("==================================");

        return getResponse();
    }

    // ================= VALIDATIONS =================

    public void validateSuccessResponse() {
        SuccessResponseData res = getSuccessResponseData();

        if (res == null) throw new AssertionError("Response is null");

        if (res.getStatusCode() != 201)
            throw new AssertionError("Invalid status code in body");

        if (res.getData() == null)
            throw new AssertionError("Response data is null");

        if (res.getData().getId() == null)
            throw new AssertionError("User ID not generated");

        if (res.getData().getEmail() == null)
            throw new AssertionError("Email missing in response");
    }

    public void validateErrorResponse(String expectedCode, String expectedMessage) {
        ErrorResponseData err = getErrorResponseData();

        if (err == null) throw new AssertionError("Error response is null");

        if (!String.valueOf(err.getStatusCode()).equals(expectedCode))
            throw new AssertionError("Status code mismatch");

        if (err.getMessage() == null ||
                !err.getMessage().toLowerCase().contains(expectedMessage.toLowerCase()))
            throw new AssertionError("Error message mismatch");
    }

    // ================= SERIALIZATION =================

    public SuccessResponseData getSuccessResponseData() {
        return response.as(SuccessResponseData.class);
    }

    public ErrorResponseData getErrorResponseData() {
        return response.as(ErrorResponseData.class);
    }

    public void validateSuccessResponseSchema() {
        validateAgainstSchema(SuccessResponseData.class);
    }

    public void validateErrorResponseSchema() {
        validateAgainstSchema(ErrorResponseData.class);
    }

    // ================= REQUEST MODEL =================

    @Data
    public static class RequestBody {
        private String email;
        private String firstName;
        private String lastName;
        private String role;
        private String department;
        private String password;
        private String phoneNumber;
        private Object twoFaEnabled;        // ✅ flexible
        private Object sendWelcomeEmail;    // ✅ flexible
        private String additionalNotes;
    }

    // ================= SUCCESS RESPONSE =================

    @Data
    public static class SuccessResponseData {

        private boolean success;
        private Meta meta;
        private int statusCode;
        private ResponseData data;
        private String message;

        @Data
        public static class Meta {
            private String version;
            private String timestamp;
            private String requestId;
        }

        @Data
        public static class ResponseData {
            private String id;
            private String email;
            private String firstName;
            private String lastName;
            private String role;
            private String department;
        }
    }

    // ================= ERROR RESPONSE =================

    @Data
    public static class ErrorResponseData {

        private int statusCode;
        private String timestamp;
        private String path;
        private String method;
        private String message;   // ✅ fixed (was List)
    }

    // ================= DEFAULT BODY =================

    String requestBody = """
    {
      "email": "admin123@gmail.com",
      "firstName": "John",
      "lastName": "Doe",
      "role": "95",
      "department": "103",
      "password": "Password@123",
      "phoneNumber": "+91 8015888091",
      "twoFaEnabled": true,
      "sendWelcomeEmail": true,
      "additionalNotes": "He is a doctor with 3 years of experience"
    }
    """;
}