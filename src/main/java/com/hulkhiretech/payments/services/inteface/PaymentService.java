package com.hulkhiretech.payments.services.inteface;

import com.hulkhiretech.payments.dto.CreatePaymentRequest;
import com.hulkhiretech.payments.dto.PaymentResponse;

public interface PaymentService {
    PaymentResponse createPayment(CreatePaymentRequest createPaymentRequest);
}