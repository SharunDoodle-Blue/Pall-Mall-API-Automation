package com.framework.auth;

public class AuthToken {

    private String accessToken;
    private long expiryTime; 

    public AuthToken(String token, long expiresInSeconds) {
        this.accessToken = token;
        this.expiryTime = System.currentTimeMillis() + (expiresInSeconds * 1000);
    }

    public String getAccessToken() {
        return accessToken;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() >= expiryTime;
    }
}