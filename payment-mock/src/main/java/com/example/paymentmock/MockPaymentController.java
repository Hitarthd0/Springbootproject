package com.example.paymentmock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/payments")
public class MockPaymentController {

    @Autowired
    private RestTemplate restTemplate;

    @PostMapping("/create")
    public Map<String, Object> createPayment(@RequestBody Map<String, Object> request) {
        String orderId = (String) request.get("orderId");
        Double amount = Double.valueOf(request.get("amount").toString());
        String paymentId = "pay_mock_" + UUID.randomUUID().toString().substring(0, 8);

        // Simulate async payment processing
        CompletableFuture.runAsync(() -> {
            try {
                TimeUnit.SECONDS.sleep(3);
                
                // Call webhook
                String webhookUrl = "http://localhost:8080/api/webhooks/payment";
                Map<String, Object> webhookPayload = Map.of(
                    "orderId", orderId,
                    "status", "SUCCESS",
                    "paymentId", paymentId
                );
                
                restTemplate.postForEntity(webhookUrl, webhookPayload, Void.class);
                System.out.println("Webhook sent for order: " + orderId);
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        return Map.of(
            "paymentId", paymentId,
            "orderId", orderId,
            "amount", amount,
            "status", "PENDING"
        );
    }
}
