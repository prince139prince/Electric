package com.homepro.api.controllers;

import com.homepro.api.dtos.*;
import com.homepro.api.services.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {
    
    private final PaymentService paymentService;
    private final AuditService auditService;
    
    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<PaymentInitiationResponse>> initiatePayment(
            @RequestBody PaymentInitiationRequest request) {
        
        PaymentInitiationResponse response = paymentService.initiatePayment(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PostMapping("/webhook/razorpay")
    public ResponseEntity<Void> handleRazorpayWebhook(
            @RequestBody RazorpayWebhookPayload payload,
            @RequestHeader("X-Razorpay-Signature") String signature) {
        
        paymentService.processRazorpayWebhook(payload, signature);
        auditService.log("SYSTEM", "PAYMENT_WEBHOOK", 
            String.format("Razorpay: %s", payload.getEvent()));
        
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/webhook/phonepe")
    public ResponseEntity<Void> handlePhonePeWebhook(
            @RequestBody PhonePeWebhookPayload payload,
            @RequestHeader("X-PhonePe-Signature") String signature) {
        
        paymentService.processPhonePeWebhook(payload, signature);
        auditService.log("SYSTEM", "PAYMENT_WEBHOOK", 
            String.format("PhonePe: %s", payload.getEvent()));
        
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/refund")
    public ResponseEntity<ApiResponse<RefundResponse>> initiateRefund(
            @RequestBody RefundRequest request) {
        
        RefundResponse response = paymentService.initiateRefund(request);
        auditService.log("SYSTEM", "REFUND_INITIATED", 
            String.format("Booking: %s, Amount: %s", request.getBookingId(), request.getAmount()));
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}