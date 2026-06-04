package com.hulkhiretech.payments.services.impl;

import com.hulkhiretech.payments.exception.StripeProviderException;
import com.hulkhiretech.payments.pojo.CheckoutSessionResponse;
import com.hulkhiretech.payments.services.inteface.StripeNotificationService;
import com.hulkhiretech.payments.utils.UtilJson;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class StripeNotificationServiceImpl implements StripeNotificationService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final UtilJson utilJson;
    @Value("${stripe.webhook.secret}")
    private String stripeWebHookSecret;
    List<String> successEvent = List.of(
            "checkout.session.completed",
            "checkout.session.async_payment_succeeded"
    );
    List<String> failedEvent = List.of(
            "checkout.session.async_payment_failed"
    );

    @Override
    public void processNotification(String stripeSignature ,String jsonRequest) {
            // Implement the logic to process the Stripe notification here
            // This may include parsing the JSON, validating the event, and updating your system accordingly
      log.info("Stripe signature header:{}",stripeSignature);

      if((stripeSignature == null || stripeSignature.isEmpty())
              |( jsonRequest == null || jsonRequest.isEmpty())) {
          log.warn("Stripe signature header is missing or empty. Ignoring the notification.");
           throw new StripeProviderException(
                   null,
                   "Invalid Stripe notification: missing signature or payload",
                   "STRIPE_NOTIFICATION_ERROR",
                   HttpStatus.BAD_REQUEST);
      }

        Event event = isSignatureValid(stripeSignature, jsonRequest);

        if(!successEvent.contains(event.getType()) && !failedEvent.contains(event.getType())) {
            log.warn("Received unsupported Stripe event type: {}. Ignoring the notification.", event.getType());
            return;
        }
         // Process the event based on its type
         if(successEvent.contains(event.getType())) {
             log.info("Processing successful payment event: {}", event.getType());
             // Handle successful payment logic here
             String notificationJson = event.getDataObjectDeserializer().getRawJson();
             log.info("Success event:{}",event);
             log.info("Success event raw_json:notificationJson:{}",notificationJson);
             CheckoutSessionResponse response = utilJson.convertJsonToObject(notificationJson, CheckoutSessionResponse.class);
             if(response != null && "paid".equalsIgnoreCase(response.getPayment_status())) {
                 log.info("Payment successful for session: {}", response.getId());
                 // Update your system to reflect the successful payment
                 triggerSuccessfulPayment(response);
                 return;
             }

             log.error("Failed to parse stripe event data into chekoutsessionResponse:{}",notificationJson);
             throw new StripeProviderException(
                         null,
                         "Failed to parse Stripe event data",
                         "STRIPE_NOTIFICATION_ERROR",
                         HttpStatus.BAD_GATEWAY);

         }
         if(failedEvent.contains(event.getType())) {
             log.info("Processing failed payment event: {}", event.getType());
             // Handle failed payment logic here
             triggerFailedPayment(event);

         }



    }

    private void triggerFailedPayment(Event event) {
    }

    private void triggerSuccessfulPayment(CheckoutSessionResponse response) {
        log.info("Attempting to send payment success to Kafka: {}", response.getId());

        
        // We use a CompletableFuture to handle the result asynchronously
        kafkaTemplate.send("payment-topic", response.getId(), response);

    }

    private Event isSignatureValid(String stripeSignature, String jsonRequest) {
        Event event;
        try {
            event = Webhook.constructEvent(
                    jsonRequest, stripeSignature,stripeWebHookSecret
            );
            log.info("event:{}",event.getType());
             // Process the event based on its type
        } catch (Exception e) {
            //SignatureVerificationException e
            // Invalid signature
            log.error("⚠️  Webhook error while validating signature.");
            throw new StripeProviderException(
                    e.getMessage(),
                    "Invalid Stripe notification: signature verification failed",
                    "STRIPE_NOTIFICATION_ERROR",
                    HttpStatus.BAD_REQUEST);
        }
        return event;
    }
}
