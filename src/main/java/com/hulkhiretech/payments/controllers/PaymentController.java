package com.hulkhiretech.payments.controllers;

import com.hulkhiretech.payments.api.ApiResponse;
import com.hulkhiretech.payments.dto.CreatePaymentRequest;
import com.hulkhiretech.payments.dto.PaymentResponse;
import com.hulkhiretech.payments.services.inteface.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/checkout")
    public ResponseEntity<PaymentResponse>checkout(@RequestBody CreatePaymentRequest createPaymentRequest) {
       var data = paymentService.createPayment(createPaymentRequest);
        return  ResponseEntity.ok(data);
    }
}
