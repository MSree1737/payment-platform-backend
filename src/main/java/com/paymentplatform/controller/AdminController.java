package com.paymentplatform.controller;

import com.paymentplatform.dto.TransactionResponseDTO;
import com.paymentplatform.entity.Transaction;
import com.paymentplatform.mapper.TransactionMapper;
import com.paymentplatform.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import com.paymentplatform.entity.User;
import com.paymentplatform.entity.Wallet;
import com.paymentplatform.repository.UserRepository;
import com.paymentplatform.repository.WalletRepository;
import com.paymentplatform.dto.FraudScoreDTO;
import com.paymentplatform.service.FraudAnalysisService;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;

    private final UserRepository userRepository;
    private final FraudAnalysisService
            fraudAnalysisService;

    @GetMapping("/transactions")
    public Page<TransactionResponseDTO>
    getAllTransactions(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size
    ) {

        return transactionRepository
                .findAll(PageRequest.of(page, size))
                .map(TransactionMapper::toDTO);
    }
    @PostMapping("/freeze-wallet/{email}")
    public String freezeWallet(
            @PathVariable String email,
            @RequestParam String reason
    ) {

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        ));

        Wallet wallet = walletRepository
                .findByUser(user)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Wallet not found"
                        ));

        wallet.setFrozen(true);

        wallet.setFreezeReason(reason);

        walletRepository.save(wallet);

        return "Wallet frozen successfully";
    }


    @PostMapping("/unfreeze-wallet/{email}")
    public String unfreezeWallet(
            @PathVariable String email
    ) {

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        ));

        Wallet wallet = walletRepository
                .findByUser(user)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Wallet not found"
                        ));

        wallet.setFrozen(false);

        wallet.setFreezeReason(null);

        walletRepository.save(wallet);

        return "Wallet unfrozen successfully";
    }

    @GetMapping("/fraud-score/{email}")
    public FraudScoreDTO getFraudScore(
            @PathVariable String email
    ) {

        User user = userRepository
                .findByEmail(email)
                .orElseThrow();

        return fraudAnalysisService
                .analyzeUser(user);
    }
}