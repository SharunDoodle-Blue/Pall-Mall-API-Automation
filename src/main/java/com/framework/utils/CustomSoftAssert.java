package com.framework.utils;

import org.testng.asserts.SoftAssert;

public class CustomSoftAssert extends SoftAssert {
    
    public CustomSoftAssert() {
        super();
    }
    
    public void assertEqualsWithLog(Object actual, Object expected, String message) {
        FrameworkLogger.info("Asserting: " + message);
        assertEquals(actual, expected, message);
    }
    
    public void assertTrueWithLog(boolean condition, String message) {
        FrameworkLogger.info("Asserting: " + message);
        assertTrue(condition, message);
    }
    
    public void assertFalseWithLog(boolean condition, String message) {
        FrameworkLogger.info("Asserting: " + message);
        assertFalse(condition, message);
    }
    
    public void assertNotNullWithLog(Object object, String message) {
        FrameworkLogger.info("Asserting: " + message);
        assertNotNull(object, message);
    }
}
