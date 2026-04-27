package com.framework.auth;

import com.framework.utils.FrameworkLogger;

public class TokenManager {

    private static final String DEFAULT_USER = "DEFAULT";

    // ================= GET TOKEN =================
    public static String getToken() {

        AuthToken cached = TokenCache.get(DEFAULT_USER);

        // ✅ REUSE IF VALID
        if (cached != null && !cached.isExpired()) {
            FrameworkLogger.info("♻️ Reusing existing token");
            return cached.getAccessToken();
        }

        // 🔄 REFRESH
        FrameworkLogger.info("🔄 Token missing/expired → logging in...");

        return generateAndStoreToken();
    }

    // ================= FORCE REFRESH =================
    public static String refreshToken() {

        FrameworkLogger.info("🔁 Forcing token refresh...");

        return generateAndStoreToken();
    }

    // ================= CORE TOKEN CREATION =================
    private static String generateAndStoreToken() {

        String token = AuthService.loginAndGetToken();

        // 👉 If API gives expiry → use it
        long expiresIn = 3600;

        AuthToken newToken = new AuthToken(token, expiresIn);

        TokenCache.put(DEFAULT_USER, newToken);

        FrameworkLogger.info("✅ New token generated and stored");

        return token;
    }

    // ================= CLEAR =================
    public static void clear() {
        TokenCache.clear();
    }
}