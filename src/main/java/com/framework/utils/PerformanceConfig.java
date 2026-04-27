package com.framework.utils;

import java.util.Map;

public class PerformanceConfig {

    public static final boolean STRICT_MODE = false;

    private static final Map<String, Long> SLA = Map.of(
            "/api/v1/auth/signup/email", 2000L);

    public static long getSLA(String endpoint) {
        return SLA.getOrDefault(endpoint, 2000L);
    }
}