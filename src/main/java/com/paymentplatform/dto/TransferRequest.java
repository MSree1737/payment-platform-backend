package com.paymentplatform.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRequest {

    @Email
    @NotNull
    private String receiverEmail;

    @DecimalMin(value = "1.0")
    private BigDecimal amount;

    private String description;
}