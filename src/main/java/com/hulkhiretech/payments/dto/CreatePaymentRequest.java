package com.hulkhiretech.payments.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class CreatePaymentRequest {
    @NotBlank(message = "Success URL is required for redirection")
    private String successUrl;

    @NotBlank(message = "Cancel URL is required for redirection")
    private String cancelUrl;

    @NotEmpty(message = "Payment must include at least one line item")
    @Valid // Critical: This tells Spring to validate the objects inside the list
    private List<LineItem> lineItems;
}