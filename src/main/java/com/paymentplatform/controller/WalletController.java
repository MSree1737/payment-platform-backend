package com.paymentplatform.controller;

import com.paymentplatform.dto.WalletResponseDTO;
import com.paymentplatform.entity.User;
import com.paymentplatform.entity.Wallet;
import com.paymentplatform.repository.UserRepository;
import com.paymentplatform.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    private final UserRepository userRepository;
    @GetMapping("/me")
    public WalletResponseDTO getMyWallet(
            Authentication authentication
    ) {

        String email = authentication.getName();

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Wallet wallet = walletService.getWallet(user);

        return WalletResponseDTO.builder()
                .id(wallet.getId())
                .balance(wallet.getBalance())
                .currency(wallet.getCurrency())
                .createdAt(wallet.getCreatedAt())
                .build();
    }

    @PostMapping("/add-money")
    public WalletResponseDTO addMoney(
            Authentication authentication,
            @RequestParam BigDecimal amount
    ) {

        String email = authentication.getName();

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Wallet wallet = walletService.addMoney(
                user,
                amount
        );

        return WalletResponseDTO.builder()
                .id(wallet.getId())
                .balance(wallet.getBalance())
                .currency(wallet.getCurrency())
                .createdAt(wallet.getCreatedAt())
                .build();
    }
}