package com.example.Webhook.service;

import com.example.Webhook.model.SubmissionRequest;
import com.example.Webhook.model.WebhookResponse;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {

    private final RestTemplate restTemplate = new RestTemplate();

    public void executeFlow() {
        try {
            // Step 1: Send POST request to generate webhook
            String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            String requestBody = """
                    {
                        "name": "John Doe",
                        "regNo": "REG12347",
                        "email": "john@example.com"
                    }
                    """;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<WebhookResponse> response =
                    restTemplate.exchange(url, HttpMethod.POST, entity, WebhookResponse.class);

            WebhookResponse webhookResponse = response.getBody();

            if (webhookResponse == null) {
                System.err.println("Failed to generate webhook!");
                return;
            }

            String webhookUrl = webhookResponse.getWebhook();
            String token = webhookResponse.getAccessToken();

            System.out.println("✅ Webhook URL: " + webhookUrl);
            System.out.println("✅ Access Token: " + token);

            // Step 2: Determine SQL question (odd regNo → Question 1)
            String regNo = "112215017";
            boolean isOdd = Character.getNumericValue(regNo.charAt(regNo.length() - 1)) % 2 != 0;

            // Step 3: Prepare SQL solution
            String finalQuery;

            if (isOdd) {
                // Question 1: Highest salary not credited on 1st day of month
                finalQuery = """
                        SELECT 
                            p.amount AS SALARY,
                            CONCAT(e.first_name, ' ', e.last_name) AS NAME,
                            TIMESTAMPDIFF(YEAR, e.dob, CURDATE()) AS AGE,
                            d.department_name AS DEPARTMENT_NAME
                        FROM payments p
                        JOIN employee e ON p.emp_id = e.emp_id
                        JOIN department d ON e.department = d.department_id
                        WHERE DAY(p.payment_time) != 1
                        ORDER BY p.amount DESC
                        LIMIT 1;
                        """;
            } else {
                finalQuery = "-- Replace with SQL for Question 2 if needed";
            }

            // Step 4: Submit the solution
            submitSolution(webhookUrl, token, finalQuery);

        } catch (Exception e) {
            System.err.println("❌ Error during execution: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void submitSolution(String webhookUrl, String token, String finalQuery) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", token);

            SubmissionRequest submission = new SubmissionRequest(finalQuery);
            HttpEntity<SubmissionRequest> request = new HttpEntity<>(submission, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(webhookUrl, request, String.class);

            System.out.println("✅ Submission Response: " + response.getBody());
        } catch (Exception e) {
            System.err.println("Failed to submit solution: " + e.getMessage());
        }
    }
}
