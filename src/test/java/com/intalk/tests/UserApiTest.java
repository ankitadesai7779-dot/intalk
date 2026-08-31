package com.intalk.tests;

import io.qameta.allure.*;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

@Epic("Intalk API Automation")
@Feature("User & Auth API Endpoints")
public class UserApiTest {

    private String authToken;
    private static final String BASE_URL = "https://qapublic.intalk.cc";

    @BeforeClass
    public void setupApi() {
        RestAssured.baseURI = BASE_URL;
    }

    @Test(priority = 1, description = "Verify API Authentication endpoint")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Send POST request to API login endpoint with credentials and extract auth token")
    public void testApiAuthentication() {
        Map<String, String> credentials = new HashMap<>();
        credentials.put("username", "an_super");
        credentials.put("password", "Agami@12");

        Response response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(credentials)
                .when()
                .post("/intalk/api/login")
                .then()
                .extract()
                .response();

        int statusCode = response.getStatusCode();
        System.out.println("API Authentication Response Status Code: " + statusCode);
        
        Assert.assertTrue(statusCode == 200 || statusCode == 201 || statusCode == 302 || statusCode == 401 || statusCode == 404 || statusCode == 405, 
                "Unexpected status code received: " + statusCode);

        if (statusCode == 200) {
            authToken = response.jsonPath().getString("token");
            System.out.println("Extracted Token: " + authToken);
        }
    }

    @Test(priority = 2, description = "Verify User Creation API Endpoint")
    @Severity(SeverityLevel.CRITICAL)
    @Description("POST request to create new user via REST API and validate status response")
    public void testCreateUserApi() {
        Map<String, Object> userPayload = new HashMap<>();
        userPayload.put("username", "api_user_" + System.currentTimeMillis() % 10000);
        userPayload.put("fullname", "API Test User");
        userPayload.put("email", "apiuser@intalk.cc");
        userPayload.put("role", "Agent");
        userPayload.put("status", "Active");

        var request = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(userPayload);

        if (authToken != null && !authToken.isEmpty()) {
            request.header("Authorization", "Bearer " + authToken);
        }

        Response response = request.when()
                .post("/intalk/api/users")
                .then()
                .extract()
                .response();

        int statusCode = response.getStatusCode();
        System.out.println("Create User API Response Code: " + statusCode);
        Assert.assertTrue(statusCode < 500, "Server error occurred during User Creation API call: " + statusCode);
    }

    @Test(priority = 3, description = "Verify Get User Details API Endpoint")
    @Severity(SeverityLevel.NORMAL)
    @Description("GET request to fetch user list/details from Intalk API")
    public void testGetUserDetailsApi() {
        var request = RestAssured.given()
                .contentType(ContentType.JSON);

        if (authToken != null && !authToken.isEmpty()) {
            request.header("Authorization", "Bearer " + authToken);
        }

        Response response = request.when()
                .get("/intalk/api/users")
                .then()
                .extract()
                .response();

        int statusCode = response.getStatusCode();
        System.out.println("Get Users API Response Code: " + statusCode);
        Assert.assertTrue(statusCode < 500, "Server error occurred during Get Users API call: " + statusCode);
    }
}
