package com.hulkhiretech.payments.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StripeProviderException.class)
    public ResponseEntity<ErrorResponse> handleCustomException(StripeProviderException ex) {
        // Create your custom response body
        ErrorResponse errorBody = new ErrorResponse(
                ex.getErrorCode(),
                ex.getErrorMessage()
        );

        // Return the body AND the specific HTTP status (e.g., 400, 404, 500)
        return new ResponseEntity<>(errorBody, ex.getHttpStatus());
    }
    /**
     * Handle Exception.class,
     * return ErrorResponse with Generic error code and message
     * and HTTP 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        // Log the actual exception for debugging purposes
        // log.error("Unexpected error occurred: ", ex);

        // Create a user-friendly error response
        ErrorResponse errorResponse = new ErrorResponse(
                "INTERNAL_SERVER_ERROR",
                "An unexpected error occurred. Please try again later."
        );

        // Return the response with HTTP 500 status
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}