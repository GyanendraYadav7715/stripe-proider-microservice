package com.hulkhiretech.payments.dto;

import lombok.Data;

@Data
public class PaymentResponse {

    private String stripeSessionId;
    private String hostedPageUrl;
}
