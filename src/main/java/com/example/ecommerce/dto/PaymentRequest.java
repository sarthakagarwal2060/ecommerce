package com.example.ecommerce.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class PaymentRequest {
    @NotBlank
    private String orderId;

    @Min(1)
    private double amount;

    public String getOrderId() { return orderId; }
    public double getAmount() { return amount; }

    public void setOrderId(String orderId) { this.orderId = orderId; }
    public void setAmount(double amount) { this.amount = amount; }
}
