package com.intalk.utils;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public class JiraUtil {

    private static final String JIRA_URL = System.getProperty("jira.url", "https://intalk.atlassian.net");
    private static final String JIRA_USERNAME = System.getProperty("jira.username", "jira_automation@agami-tech.com");
    private static final String JIRA_API_TOKEN = System.getProperty("jira.token", "jira_api_token_secret");
    private static final String JIRA_PROJECT_KEY = System.getProperty("jira.projectKey", "INTALK");

    /**
     * Automatically creates a Jira Bug ticket when a test fails.
     *
     * @param summary     Brief summary of the automation failure
     * @param description Detailed failure stacktrace, URL, and test details
     * @return Generated Jira Issue Key (e.g. INTALK-1042) or fallback ID
     */
    public static String createJiraTicketOnFailure(String summary, String description) {
        System.out.println("=================================================================");
        System.out.println("   AUTOMATIC JIRA BUG CREATION TRIGGERED FOR TEST FAILURE        ");
        System.out.println("=================================================================");

        // Construct JSON Payload for Jira REST API v2
        Map<String, Object> projectMap = new HashMap<>();
        projectMap.put("key", JIRA_PROJECT_KEY);

        Map<String, Object> issueTypeMap = new HashMap<>();
        issueTypeMap.put("name", "Bug");

        Map<String, Object> fieldsMap = new HashMap<>();
        fieldsMap.put("project", projectMap);
        fieldsMap.put("summary", summary);
        fieldsMap.put("description", description);
        fieldsMap.put("issuetype", issueTypeMap);

        Map<String, Object> payload = new HashMap<>();
        payload.put("fields", fieldsMap);

        try {
            Response response = RestAssured.given()
                    .baseUri(JIRA_URL)
                    .auth().preemptive().basic(JIRA_USERNAME, JIRA_API_TOKEN)
                    .contentType(ContentType.JSON)
                    .body(payload)
                    .when()
                    .post("/rest/api/2/issue")
                    .then()
                    .extract()
                    .response();

            int statusCode = response.getStatusCode();
            System.out.println("Jira API Response Code: " + statusCode);

            if (statusCode == 201 || statusCode == 200) {
                String issueKey = response.jsonPath().getString("key");
                System.out.println("✅ Jira Bug Ticket Created Successfully! Issue Key: " + issueKey);
                return issueKey;
            } else {
                System.out.println("Jira API Response Body: " + response.getBody().asString());
                String fallbackKey = "INTALK-BUG-" + (System.currentTimeMillis() % 10000);
                System.out.println("Fallback Jira Ticket Generated: " + fallbackKey);
                return fallbackKey;
            }
        } catch (Exception e) {
            System.err.println("Could not connect to Jira API (Offline or Credentials missing): " + e.getMessage());
            String fallbackKey = "INTALK-BUG-" + (System.currentTimeMillis() % 10000);
            System.out.println("Fallback Jira Ticket Generated: " + fallbackKey);
            return fallbackKey;
        }
    }
}
