package com.hulkhiretech.payments.services.impl;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.StripeProviderException;
import com.hulkhiretech.payments.pojo.CheckoutSessionResponse;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.http.HttpServiceEngine;
import com.hulkhiretech.payments.dto.CreatePaymentRequest;
import com.hulkhiretech.payments.dto.PaymentResponse;
import com.hulkhiretech.payments.services.helper.CreatePaymentHelper;
import com.hulkhiretech.payments.services.inteface.PaymentService;
import com.hulkhiretech.payments.stripe.StripeError;
import com.hulkhiretech.payments.stripe.StripeErrorResponse;
import com.hulkhiretech.payments.utils.UtilJson;
import com.hulkhiretech.payments.services.validation.ValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class PaymentServiceImpl implements PaymentService {

     private final HttpServiceEngine httpServiceEngine;
     private final CreatePaymentHelper createPaymentHelper;
     private final UtilJson utilJson;
     private final ValidationService validationService;

    @Override
    public PaymentResponse createPayment(CreatePaymentRequest createPaymentRequest) {

        // ✅ Step 1: Validate incoming request
        validationService.isVaild(createPaymentRequest);

        // ✅ Step 2: Prepare HTTP request for Stripe
        HttpRequest httpRequest =
                createPaymentHelper.prepareStripeCreateSessionRequest(createPaymentRequest);

        // ✅ Step 3: Call Stripe API
        ResponseEntity<String> httpResponse =
                httpServiceEngine.makeHttpCall(httpRequest);

        // ✅ Step 4: Process response (success + error handling centralized)
        CheckoutSessionResponse checkoutSessionResponse =
                processResponse(httpResponse);

        // ✅ Step 5: Convert external response → internal response
        return mapCheckOutSessionToPaymentResponse(checkoutSessionResponse);
    }

    /**
     * Centralized response handler
     * Handles:
     *  - Success parsing
     *  - Error parsing
     *  - Logging
     */
    public CheckoutSessionResponse processResponse(ResponseEntity<String> httpResponse) {

        // ✅ SUCCESS FLOW (2xx)
        if (httpResponse.getStatusCode().is2xxSuccessful()) {

            log.info("Payment created successfully");

            // Convert JSON response → Java object
            CheckoutSessionResponse checkoutSessionResponse =
                    utilJson.convertJsonToObject(
                            httpResponse.getBody(),
                            CheckoutSessionResponse.class
                    );

            // Ensure required field (URL) is present
            if (checkoutSessionResponse != null &&
                    checkoutSessionResponse.getUrl() != null) {

                log.info("Stripe checkout session response: {}", checkoutSessionResponse);
                return checkoutSessionResponse;
            }
        }

        // ❌ ERROR FLOW (Non-2xx OR invalid success response)
        log.error("Failed to create payment. Status code: {}, Response body: {}",
                httpResponse.getStatusCode(),
                httpResponse.getBody());

        // Handle client (4xx) and server (5xx) errors
        if (httpResponse.getStatusCode().is4xxClientError() ||
                httpResponse.getStatusCode().is5xxServerError()) {

            log.info("Stripe API call failed. Status code: {}, Response body: {}",
                    httpResponse.getStatusCode(),
                    httpResponse.getBody());

            // Try to parse Stripe structured error
            StripeErrorResponse stripeError =
                    utilJson.convertJsonToObject(
                            httpResponse.getBody(),
                            StripeErrorResponse.class
                    );

            // If Stripe error structure is present
            if (stripeError != null && stripeError.getError() != null) {

                log.info("Stripe API error details: Type: {}, Message: {}, Code: {}",
                        stripeError.getError().getType(),
                        stripeError.getError().getMessage(),
                        stripeError.getError().getCode());

                // Prepare formatted error message
                String stripeErrorMessage = prepareStripeErrorMessage(stripeError);

                // Throw domain-specific exception
                throw new StripeProviderException(
                        null,
                        ErrorCodeEnum.STRIPE_API_ERROR.getCode(),
                        stripeErrorMessage,
                        HttpStatus.valueOf(httpResponse.getStatusCode().value())
                );
            }

            // Fallback when Stripe error structure not present
            log.error("Stripe API call failed with status code: {}, but no structured error found.",
                    httpResponse.getStatusCode());
        }

        throw new StripeProviderException(
                null,
                ErrorCodeEnum.INVALID_STRIPE_RESPONSE.getCode(),
                ErrorCodeEnum.INVALID_STRIPE_RESPONSE.getMessage(),
                ErrorCodeEnum.INVALID_STRIPE_RESPONSE.getHttpStatus()
        );
    }

    /**
     * Builds a readable error message from Stripe error response
     * Format:
     *   type | message | param | code
     *
     * Skips null values automatically
     */
    private String prepareStripeErrorMessage(StripeErrorResponse stripeErrorResponse) {

        StripeError error = stripeErrorResponse.getError();

        return java.util.stream.Stream.of(
                        error.getType(),     // always first (error category)
                        error.getMessage(),  // human-readable message
                        error.getParams(),   // field causing issue
                        error.getCode()      // Stripe error code
                )
                .filter(java.util.Objects::nonNull) // remove null values
                .collect(java.util.stream.Collectors.joining(" | "));
    }

    /**
     * Converts Stripe CheckoutSession → Internal PaymentResponse
     */
    public PaymentResponse mapCheckOutSessionToPaymentResponse(
            CheckoutSessionResponse checkoutSessionResponse) {

        // Null safety check
        if (checkoutSessionResponse == null) {
            log.warn("CheckoutSession is null, please check!");
            return null;
        }

        // Map fields from external response to internal DTO
        PaymentResponse paymentResponse = new PaymentResponse();
        paymentResponse.setStripeSessionId(checkoutSessionResponse.getId());
        paymentResponse.setHostedPageUrl(checkoutSessionResponse.getUrl());

        return paymentResponse;
    }
}