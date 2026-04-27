package com.framework.utils;

import java.util.Map;

public class APIContext {

    private static final ThreadLocal<String> method = new ThreadLocal<>();
    private static final ThreadLocal<String> url = new ThreadLocal<>();
    private static final ThreadLocal<Map<String, String>> headers = new ThreadLocal<>();
    private static final ThreadLocal<String> requestBody = new ThreadLocal<>();
    private static final ThreadLocal<String> responseBody = new ThreadLocal<>();
    private static final ThreadLocal<String> statusCode = new ThreadLocal<>();
    private static final ThreadLocal<Long> responseTime = new ThreadLocal<>();

    public static void setResponseTime(Long time) { responseTime.set(time); }
    public static Long getResponseTime() { return responseTime.get(); }
    public static void setMethod(String m) { method.set(m); }
    public static String getMethod() { return method.get(); }

    public static void setUrl(String u) { url.set(u); }
    public static String getUrl() { return url.get(); }

    public static void setHeaders(Map<String, String> h) { headers.set(h); }
    public static Map<String, String> getHeaders() { return headers.get(); }

    public static void setRequestBody(String b) { requestBody.set(b); }
    public static String getRequestBody() { return requestBody.get(); }

    public static void setResponseBody(String b) { responseBody.set(b); }
    public static String getResponseBody() { return responseBody.get(); }

    public static void setStatusCode(String code) { statusCode.set(code); }
    public static String getStatusCode() { return statusCode.get(); }

    public static void clear() {
        method.remove();
        url.remove();
        headers.remove();
        requestBody.remove();
        responseBody.remove();
        statusCode.remove();
        responseTime.remove();
    }
}