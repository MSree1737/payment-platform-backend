package com.paymentplatform.service.impl;

import com.paymentplatform.dto.FraudScoreDTO;
import com.paymentplatform.entity.User;
import com.paymentplatform.entity.Wallet;
import com.paymentplatform.repository.TransactionRepository;
import com.paymentplatform.repository.WalletRepository;
import com.paymentplatform.service.FraudAnalysisService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FraudAnalysisServiceImpl
        implements FraudAnalysisService {

    private final WalletRepository walletRepository;

    private final TransactionRepository
            transactionRepository;

    @Override
    public FraudScoreDTO analyzeUser(
            User user
    ) {

        Wallet wallet = walletRepository
                .findByUser(user)
                .orElseThrow();

        long sentTransactions =
                transactionRepository
                        .countBySenderWallet(wallet);

        int fraudScore = 0;

        // Rule 1
        if (wallet.getFrozen()) {
            fraudScore += 70;
        }

        // Rule 2
        if (sentTransactions > 10) {
            fraudScore += 20;
        }

        // Rule 3
        if (wallet.getBalance()
                .doubleValue() > 100000) {

            fraudScore += 10;
        }

        String riskLevel;

        if (fraudScore >= 70) {
            riskLevel = "HIGH";
        }

        else if (fraudScore >= 30) {
            riskLevel = "MEDIUM";
        }

        else {
            riskLevel = "LOW";
        }

        return FraudScoreDTO.builder()
                .email(user.getEmail())
                .fraudScore(fraudScore)
                .riskLevel(riskLevel)
                .walletFrozen(wallet.getFrozen())
                .build();
    }
}