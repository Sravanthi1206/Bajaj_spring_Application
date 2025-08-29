package com.example.sqlsolution.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class WebhookService {

    private static final String REGISTER_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    @Autowired
    private RestTemplate restTemplate;

    @PostConstruct
    public void init() {
        registerWebhookAndSubmitAnswer();
    }

    private void registerWebhookAndSubmitAnswer() {
        try {
            // 1. Register webhook
            Map<String, String> request = new HashMap<>();
            request.put("name", "sravanthi");
            request.put("regNo", "22BCE20201");
            request.put("email", "sravanthigurram955@gmail.com");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(request, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    REGISTER_URL, HttpMethod.POST, entity, Map.class);

            String webhookUrl = (String) response.getBody().get("webhook");
            String accessToken = (String) response.getBody().get("accessToken");

            // 2. Final SQL query
            String finalQuery =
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

            Map<String, String> answer = new HashMap<>();
            answer.put("finalQuery", finalQuery);

            HttpHeaders authHeaders = new HttpHeaders();
            authHeaders.setContentType(MediaType.APPLICATION_JSON);
            authHeaders.setBearerAuth(accessToken);

            HttpEntity<Map<String, String>> answerEntity = new HttpEntity<>(answer, authHeaders);

            restTemplate.exchange(webhookUrl, HttpMethod.POST, answerEntity, String.class);

            System.out.println("✅ Successfully submitted SQL solution to webhook!");

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
