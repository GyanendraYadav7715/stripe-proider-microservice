package com.hulkhiretech.payments.services.inteface;

public interface StripeNotificationService {
    void processNotification(String stripeSignature ,String jsonRequest);
}
