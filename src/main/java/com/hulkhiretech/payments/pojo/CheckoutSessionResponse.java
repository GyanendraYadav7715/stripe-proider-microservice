package com.hulkhiretech.payments.pojo;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CheckoutSessionResponse {
    private String id;
    private String url;
    private String status;
    private String currency;
    private String payment_status;
}
