package com.framework.auth;

import io.restassured.response.Response;
import static io.restassured.RestAssured.*;

public class AuthService {

    public static String loginAndGetToken() {

        Response response = given()
                .baseUri("YOUR_BASE_URL")
                .header("Content-Type", "application/json")
                .body("""
                      {
                        "email": "your_user",
                        "password": "your_password"
                      }
                      """)
                .post("/api/v1/auth/login");

        return response.jsonPath().getString("data.accessToken");
    }
}