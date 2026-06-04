package com.hulkhiretech.payments.stripe;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class StripeError {
    private String code;
    private String message;

    @JsonProperty("param")
    private String params;

    private String type;
}
