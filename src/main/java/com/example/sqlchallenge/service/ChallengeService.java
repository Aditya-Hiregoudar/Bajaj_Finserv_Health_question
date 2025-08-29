package com.example.sqlchallenge.service;

import com.example.sqlchallenge.model.RegistrationRequest;
import com.example.sqlchallenge.model.RegistrationResponse;
import com.example.sqlchallenge.model.FinalQueryRequest;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ChallengeService {

    private static final String REGISTER_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    // Final SQL query required
    private static final String FINAL_SQL_QUERY =
            "SELECT p.AMOUNT AS SALARY, " +
            "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, " +
            "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
            "d.DEPARTMENT_NAME " +
            "FROM PAYMENTS p " +
            "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
            "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
            "WHERE DAY(p.PAYMENT_TIME) <> 1 " +
            "ORDER BY p.AMOUNT DESC " +
            "LIMIT 1;";

    public void startChallenge() {
        RestTemplate restTemplate = new RestTemplate();

        try {
            // Step 1: Register to get webhook & token
            RegistrationRequest request = new RegistrationRequest(
                    "John Doe", "REG12347", "john@example.com"
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<RegistrationRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<RegistrationResponse> response =
                    restTemplate.exchange(REGISTER_URL, HttpMethod.POST, entity, RegistrationResponse.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String webhookUrl = response.getBody().getWebhook();
                String token = response.getBody().getAccessToken();
                System.out.println("Received webhook: " + webhookUrl);

                // Step 2: Submit solution to the provided webhook with JWT
                submitSolution(restTemplate, webhookUrl, token);
            } else {
                System.err.println("Registration failed: " + response.getStatusCode());
            }
        } catch (Exception e) {
            System.err.println("Error during registration:");
            e.printStackTrace();
        }
    }

    private void submitSolution(RestTemplate restTemplate, String webhookUrl, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        // Use JWT in Authorization header
        headers.setBearerAuth(token);

        FinalQueryRequest finalQueryRequest = new FinalQueryRequest(FINAL_SQL_QUERY);
        HttpEntity<FinalQueryRequest> entity = new HttpEntity<>(finalQueryRequest, headers);

        try {
            ResponseEntity<String> response =
                    restTemplate.exchange(webhookUrl, HttpMethod.POST, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("✅ Submitted solution successfully: " + response.getBody());
            } else {
                System.err.println("❌ Submission failed: " + response.getStatusCode());
                System.err.println("Response body: " + response.getBody());
            }
        } catch (Exception e) {
            System.err.println("Error during submission:");
            e.printStackTrace();
        }
    }
}
