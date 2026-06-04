package com.hulkhiretech.payments.controllers;

import com.hulkhiretech.payments.services.inteface.StripeNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequestMapping("/v1/stripe/notifications")
@RequiredArgsConstructor
public class StripeNotificationController {

    private final StripeNotificationService stripeNotificationService;

    @PostMapping
    public ResponseEntity<Void> handleStripeNotification(
            @RequestHeader(value="Stripe-Signature",required = false) String stripeSignature,
            @RequestBody String jsonRequest
    ) {
        stripeNotificationService.processNotification(stripeSignature, jsonRequest);
        log.info("stripeNotificationService.processNotification: {}", jsonRequest.length());

        return ResponseEntity.ok().build();
    }

}
