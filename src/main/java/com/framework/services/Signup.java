package com.framework.services;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import com.framework.services.baseservices.BaseRestService;
import com.framework.config.AppConfig;
import com.framework.utils.FrameworkLogger;
import com.framework.utils.RestAssuredFilter;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Signup extends BaseRestService {

    private final String endpoint = "/api/v1/auth/signup/email";
    private RequestBody requestBody;
    private final ObjectMapper mapper = new ObjectMapper();

    // ================= CONSTRUCTOR =================
    public Signup() {
        try {
            hostAddress = new URL(AppConfig.getAppUrl());
        } catch (Exception e) {
            throw new RuntimeException("Invalid base URL: " + e.getMessage());
        }
    }

    // ================= REQUEST BUILDER =================
    public Signup buildRequest(Map<String, String> payload) {

        if (payload == null || payload.isEmpty()) {
            throw new IllegalArgumentException("Payload cannot be null or empty");
        }

        requestBody = new RequestBody();
        requestBody.setEmail(payload.get("email"));
        requestBody.setPassword(payload.get("password"));
        requestBody.setRole(payload.get("role"));
        requestBody.setName(payload.get("name"));
        requestBody.setPhoneNumber(payload.get("phoneNumber"));
        requestBody.setDob(payload.get("dob"));

        return this;
    }

    // ================= HEADERS =================
    private Map<String, String> defaultHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("accept", "application/json");
        headers.put("Content-Type", "application/json");
        return headers;
    }

    // ================= POST =================
    public Response post() throws Exception {

        validateRequest();

        String body = mapper.writeValueAsString(requestBody);

        RequestSpecification req = baseRequestSpec()
                .filter(new RestAssuredFilter())   // 🔥 CORRECT PLACE
                .headers(defaultHeaders())
                .body(body);

        setResponse(post(req, endpoint));

        logResponse();

        return getResponse();
    }

    // ================= POST WITHOUT HEADERS =================
    public Response postWithoutHeaders() throws Exception {

        validateRequest();

        String body = mapper.writeValueAsString(requestBody);

        RequestSpecification req = baseRequestSpec()
                .filter(new RestAssuredFilter())   // 🔥 STILL APPLY FILTER
                .body(body);

        setResponse(post(req, endpoint));

        logResponse();

        return getResponse();
    }

    // ================= VALIDATION =================
    private void validateRequest() {
        if (requestBody == null) {
            throw new IllegalStateException("Request body not initialized. Call buildRequest() first.");
        }
    }

    // ================= RESPONSE LOG =================
    private void logResponse() {

        FrameworkLogger.info("========== SIGNUP RESPONSE ==========");
        FrameworkLogger.info("Status Code: " + getResponse().getStatusCode());
        FrameworkLogger.info("Response Body: " + getResponse().getBody().asString());
        FrameworkLogger.info("====================================");
    }

    // ================= RESPONSE PARSERS =================
    public SuccessResponseData getSuccessResponseData() {
        return response.as(SuccessResponseData.class);
    }

    public ErrorResponseData getErrorResponseData() {
        return response.as(ErrorResponseData.class);
    }

    public void validateSuccessSchema() {
        validateAgainstSchema(SuccessResponseData.class);
    }

    public void validateErrorSchema() {
        validateAgainstSchema(ErrorResponseData.class);
    }

    // ================= DTO =================
    @Data
    public static class RequestBody {
        private String email;
        private String password;
        private String role;
        private String name;
        private String phoneNumber;
        private String dob;
    }

    @Data
    public static class SuccessResponseData {

        private boolean success;
        private int statusCode;
        private String message;
        private Meta meta;
        private ResponseData data;

        @Data
        public static class Meta {
            private String version;
            private String timestamp;
            private String requestId;
        }

        @Data
        public static class ResponseData {
            private User user;
            private String accessToken;
            private String refreshToken;
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class User {

            private String id;
            private String email;

            @JsonProperty("userName")
            private String name;

            private String phoneNumber;
            private String role;

            @JsonProperty("isActive")
            private boolean isActive;

            private String createdAt;
            private String dob;
        }
    }

    @Data
    public static class ErrorResponseData {
        private int statusCode;
        private String timestamp;
        private String path;
        private String method;
       @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        private List<String> message;
    }
}