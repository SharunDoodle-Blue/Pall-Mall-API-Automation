package com.framework.auth;

import java.util.concurrent.ConcurrentHashMap;

public class TokenCache {

    private static final ConcurrentHashMap<String, AuthToken> cache = new ConcurrentHashMap<>();

    public static AuthToken get(String userKey) {
        return cache.get(userKey);
    }

    public static void put(String userKey, AuthToken token) {
        cache.put(userKey, token);
    }

    public static void clear() {
        cache.clear();
    }
}