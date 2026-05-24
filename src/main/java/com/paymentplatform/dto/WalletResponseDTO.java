package com.paymentplatform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class WalletResponseDTO {

    private Long id;

    private BigDecimal balance;

    private String currency;

    private LocalDateTime createdAt;
}