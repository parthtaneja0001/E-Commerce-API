package com.example.ecommerce.webhook;

import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
@Slf4j
public class PaymentWebhookController {

    private final PaymentService paymentService;

    @PostMapping("/payment")
    public ResponseEntity<Map<String, Object>> handlePaymentWebhook(@RequestBody PaymentWebhookRequest request) {
        log.info("Received payment webhook - PaymentId: {}, OrderId: {}, Status: {}",
                request.getPaymentId(), request.getOrderId(), request.getStatus());

        try {
            Payment payment = paymentService.processWebhook(request);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Webhook processed successfully",
                    "paymentId", payment.getPaymentId(),
                    "status", payment.getStatus()));
        } catch (Exception e) {
            log.error("Webhook processing failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", e.getMessage()));
        }
    }
}
