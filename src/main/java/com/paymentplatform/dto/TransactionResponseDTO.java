package com.paymentplatform.dto;

import com.paymentplatform.enums.TransactionStatus;
import com.paymentplatform.enums.TransactionType;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TransactionResponseDTO {

    private String referenceId;

    private TransactionType transactionType;

    private TransactionStatus status;

    private BigDecimal amount;

    private String description;

    private String senderEmail;

    private String receiverEmail;

    private LocalDateTime createdAt;
}