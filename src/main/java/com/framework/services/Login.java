package com.framework.services;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.mapper.ObjectMapperType;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.framework.services.baseservices.BaseRestService;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.framework.utils.FrameworkLogger;
import com.framework.utils.RestAssuredFilter;
import com.framework.config.AppConfig;

public class Login extends BaseRestService {
    private final String endpoint = "/api/v1/auth/login";
    private RequestBody requestBody;
    private SuccessResponseData successResponseBody;
    private ErrorResponseData errorResponseData;
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);

    private Map<String, String> defaultHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("accept", "application/json");
        headers.put("Content-Type", "application/json");
        return headers;
    }

    public Login() {
        try {
            hostAddress = new URL(AppConfig.getAppUrl());
        } catch (Exception e) {
            throw new RuntimeException("Invalid base URL: " + e.getMessage());
        }
    }

    public Login buildRequest(Map<String, String> payload) {
        if (payload == null || payload.isEmpty()) {
            throw new IllegalArgumentException("Payload cannot be null or empty");
        }

        requestBody = new RequestBody();
        requestBody.setEmail(payload.get("email"));
        requestBody.setPassword(payload.get("password"));
        requestBody.setDevice(payload.get("device"));
        requestBody.setFcmToken(payload.get("fcmToken"));

        String rememberMeValue = payload.get("rememberMe");
        if (rememberMeValue != null) {
            if ("true".equalsIgnoreCase(rememberMeValue) || "false".equalsIgnoreCase(rememberMeValue)) {
                requestBody.setRememberMe(Boolean.valueOf(rememberMeValue));
            } else {
                requestBody.setRememberMe(rememberMeValue);
            }
        }

        return this;
    }

    public Response post() throws JsonProcessingException {
        validateRequest();

        String body = mapper.writeValueAsString(requestBody);

        RequestSpecification requestSpecification = baseRequestSpec()
                .filter(new RestAssuredFilter())
                .headers(defaultHeaders())
                .body(body);

        setResponse(post(requestSpecification, endpoint));
        logResponse();
        return getResponse();
    }

    public Response postWithoutHeaders() throws JsonProcessingException {
        validateRequest();

        String body = mapper.writeValueAsString(requestBody);

        RequestSpecification requestSpecification = baseRequestSpec()
                .filter(new RestAssuredFilter())
                .body(body);

        setResponse(post(requestSpecification, endpoint));
        logResponse();
        return getResponse();
    }

    private void validateRequest() {
        if (requestBody == null) {
            throw new IllegalStateException("Request body not initialized. Call buildRequest() first.");
        }
    }

    private void logResponse() {
        FrameworkLogger.info("========== LOGIN RESPONSE ==========");
        FrameworkLogger.info("Status Code: " + getResponse().getStatusCode());
        FrameworkLogger.info("Response Body: " + getResponse().getBody().asString());
        FrameworkLogger.info("===================================");
    }

    public void serializeSuccessResponse() {
        setSuccessResponseBody(response.getBody().as(SuccessResponseData.class, ObjectMapperType.GSON));
    }

    public void setSuccessResponseBody(SuccessResponseData successResponseBody) {
        this.successResponseBody = successResponseBody;
    }

    public void serializeErrorResponse() {
        setErrorResponseBody(response.getBody().as(ErrorResponseData.class, ObjectMapperType.GSON));
    }

    public void setErrorResponseBody(ErrorResponseData errorResponseData) {
        this.errorResponseData = errorResponseData;
    }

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

    @Data
    public static class RequestBody {
        private String email;
        private String password;
        private Object rememberMe;
        private String device;
        private String fcmToken;
    }

    @Data
    public static class SuccessResponseData {

        @JsonProperty(value = "success")
        private boolean success;

        @JsonProperty(value = "meta")
        private Meta meta;

        @JsonProperty(value = "statusCode")
        private int statusCode;

        @JsonProperty(value = "data")
        private ResponseData data;

        @JsonProperty(value = "message")
        private String message;

        @Data
        public static class Meta {

            @JsonProperty(value = "version")
            private String version;

            @JsonProperty(value = "timestamp")
            private String timestamp;

            @JsonProperty(value = "requestId")
            private String requestId;
        }

        @Data
        public static class ResponseData {

            @JsonProperty(value = "user")
            private User user;

            @JsonProperty(value = "accessToken")
            private String accessToken;

            @JsonProperty(value = "refreshToken")
            private String refreshToken;

            @Data
            public static class User {

                @JsonProperty(value = "id")
                private String id;

                @JsonProperty(value = "email")
                private String email;

                @JsonProperty(value = "userName")
                private String userName;

                @JsonProperty(value = "phoneNumber")
                private String phoneNumber;

                @JsonProperty(value = "dob")
                private String dob;

                @JsonProperty(value = "role")
                private String role;

                @JsonProperty(value = "patient_phase_id")
                private Object patientPhaseId;
            }

        }

    }

    @Data
    public static class ErrorResponseData {

        @JsonProperty(value = "statusCode")
        private int statusCode;

        @JsonProperty(value = "timestamp")
        private String timestamp;

        @JsonProperty(value = "path")
        private String path;

        @JsonProperty(value = "method")
        private String method;

        @JsonProperty(value = "message")
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        private List<String> message;
    }
}
