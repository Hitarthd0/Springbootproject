package com.example.ecommerce.service;

import com.example.ecommerce.dto.PaymentRequest;
import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.time.Instant;
import java.util.Map;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${payment.service.url}")
    private String paymentServiceUrl;

    public Payment initiatePayment(PaymentRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
            .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!"CREATED".equals(order.getStatus())) {
            throw new RuntimeException("Order is not in CREATED state");
        }

        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setStatus("PENDING");
        payment.setCreatedAt(Instant.now());
        payment = paymentRepository.save(payment);

        // Call Mock Service
        // We send { orderId, amount }
        // Expect { paymentId, status... }
        try {
            // Using Map for flexibility or a DTO
            Map<String, Object> payload = Map.of(
                "orderId", request.getOrderId(),
                "amount", request.getAmount()
            );
            
            // Adjust endpoint as needed. Assuming mock service has /payments/create
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(
                paymentServiceUrl + "/payments/create", 
                payload, 
                Map.class
            );
            
            if (response != null && response.get("paymentId") != null) {
                payment.setPaymentId((String) response.get("paymentId"));
                paymentRepository.save(payment);
            }
        } catch (Exception e) {
            payment.setStatus("FAILED");
            paymentRepository.save(payment);
            throw new RuntimeException("Payment initiation failed: " + e.getMessage());
        }

        return payment;
    }

    public void processWebhook(PaymentWebhookRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
            .orElseThrow(() -> new RuntimeException("Order not found"));
            
        Payment payment = paymentRepository.findByOrderId(request.getOrderId())
             .orElseThrow(() -> new RuntimeException("Payment not found for order"));

        if ("SUCCESS".equalsIgnoreCase(request.getStatus())) {
            order.setStatus("PAID");
            payment.setStatus("SUCCESS");
        } else {
            order.setStatus("FAILED");
            payment.setStatus("FAILED");
        }
        
        orderRepository.save(order);
        paymentRepository.save(payment);
    }
}
