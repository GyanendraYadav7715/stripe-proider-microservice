package com.hulkhiretech.payments.constant;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCodeEnum {
    REQUEST_BODY_REQUIRED("3001", "Request body is required", HttpStatus.BAD_REQUEST),
    SUCCESS_URL_REQUIRED("3002", "successUrl is required", HttpStatus.BAD_REQUEST),
    CANCEL_URL_REQUIRED("3003", "cancelUrl is required", HttpStatus.BAD_REQUEST),
    LINE_ITEM_REQUIRED("3004", "At least one line item is required", HttpStatus.BAD_REQUEST),
    LINE_ITEM_NULL("3005", "Line item cannot be null", HttpStatus.UNPROCESSABLE_ENTITY),
    CURRENCY_REQUIRED("3006", "Currency is required for each line item", HttpStatus.UNPROCESSABLE_ENTITY),
    PRODUCT_NAME_REQUIRED("3007", "Product name is required for each line item", HttpStatus.UNPROCESSABLE_ENTITY),
    UNIT_AMOUNT_INVALID("3008", "Unit amount must be greater than zero", HttpStatus.UNPROCESSABLE_ENTITY),
    QUANTITY_INVALID("3009", "Quantity must be greater than zero", HttpStatus.UNPROCESSABLE_ENTITY),
    SUCCESS_URL_INVALID("3010", "successUrl must be a valid HTTP/HTTPS URL", HttpStatus.BAD_REQUEST),
    CANCEL_URL_INVALID("3011", "cancelUrl must be a valid HTTP/HTTPS URL", HttpStatus.BAD_REQUEST),
    STRIPE_API_ERROR("3014","<Dynamically prepare message based on strip error response >",null),
    INVALID_STRIPE_RESPONSE("3015","Received invalid response from Stripe API",HttpStatus.BAD_GATEWAY);


    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCodeEnum(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

}

