package com.hulkhiretech.payments.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LineItem {
    @NotBlank(message = "Currency is required (e.g., usd)")
    private String currency;

    @NotBlank(message = "Product name cannot be empty")
    private String productName;

    @Min(value = 1, message = "Unit amount must be at least 1 cent")
    private int unitAmount;

    @Min(value = 1, message = "Quantity must be at least 1")
    private int quantity;
}