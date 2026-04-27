package com.framework.utils;

public class ScenarioContext {

    private static ThreadLocal<String> expectedError = new ThreadLocal<>();

    public static void setExpectedError(String msg) {
        expectedError.set(msg);
    }

    public static String getExpectedError() {
        return expectedError.get();
    }

    public static void clear() {
        expectedError.remove();
    }
}