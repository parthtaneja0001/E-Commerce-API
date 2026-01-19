package com.example.ecommerce.service;

import com.example.ecommerce.dto.PaymentRequest;
import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public Payment createPayment(PaymentRequest request) {
        // Validate order exists
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found: " + request.getOrderId()));

        // Check order status
        if (!"CREATED".equals(order.getStatus())) {
            throw new RuntimeException("Order is not in CREATED status. Current status: " + order.getStatus());
        }

        // Check if payment already exists
        Optional<Payment> existingPayment = paymentRepository.findByOrderId(request.getOrderId());
        if (existingPayment.isPresent()) {
            throw new RuntimeException("Payment already exists for order: " + request.getOrderId());
        }

        // Create payment with PENDING status
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setStatus("PENDING");
        payment.setPaymentId("pay_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        payment.setCreatedAt(Instant.now());

        Payment savedPayment = paymentRepository.save(payment);

        // Trigger mock payment processing (async)
        triggerMockPaymentProcessing(savedPayment);

        return savedPayment;
    }

    @Async
    public void triggerMockPaymentProcessing(Payment payment) {
        try {
            // Simulate payment processing delay (3 seconds)
            Thread.sleep(3000);

            // Simulate webhook callback
            PaymentWebhookRequest webhookRequest = new PaymentWebhookRequest();
            webhookRequest.setPaymentId(payment.getPaymentId());
            webhookRequest.setOrderId(payment.getOrderId());
            webhookRequest.setStatus("SUCCESS"); // Mock always succeeds

            // Call webhook endpoint
            RestTemplate restTemplate = new RestTemplate();
            try {
                restTemplate.postForObject(
                        "http://localhost:8080/api/webhooks/payment",
                        webhookRequest,
                        String.class);
                log.info("Mock payment webhook triggered for payment: {}", payment.getPaymentId());
            } catch (Exception e) {
                log.error("Failed to trigger webhook: {}", e.getMessage());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Payment processing interrupted: {}", e.getMessage());
        }
    }

    public Payment processWebhook(PaymentWebhookRequest request) {
        // Find payment
        Payment payment = paymentRepository.findByPaymentId(request.getPaymentId())
                .orElseThrow(() -> new RuntimeException("Payment not found: " + request.getPaymentId()));

        // Update payment status
        payment.setStatus(request.getStatus());
        paymentRepository.save(payment);

        // Update order status based on payment result
        Order order = orderRepository.findById(payment.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found: " + payment.getOrderId()));

        if ("SUCCESS".equals(request.getStatus())) {
            order.setStatus("PAID");
        } else {
            order.setStatus("FAILED");
        }
        orderRepository.save(order);

        log.info("Webhook processed - Payment: {}, Status: {}, Order Status: {}",
                payment.getPaymentId(), payment.getStatus(), order.getStatus());

        return payment;
    }

    public Optional<Payment> getPaymentByOrderId(String orderId) {
        return paymentRepository.findByOrderId(orderId);
    }
}
