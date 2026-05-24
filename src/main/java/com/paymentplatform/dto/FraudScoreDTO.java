package com.paymentplatform.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FraudScoreDTO {

    private String email;

    private int fraudScore;

    private String riskLevel;

    private boolean walletFrozen;
}