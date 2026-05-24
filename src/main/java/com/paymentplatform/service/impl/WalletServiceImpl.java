package com.paymentplatform.service.impl;

import com.paymentplatform.entity.User;
import com.paymentplatform.entity.Wallet;
import com.paymentplatform.repository.WalletRepository;
import com.paymentplatform.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;

    @Override
    public Wallet createWallet(User user) {

        Wallet wallet = Wallet.builder()
                .user(user)
                .balance(BigDecimal.ZERO)
                .currency("INR")
                .build();

        return walletRepository.save(wallet);
    }

    @Override
    public Wallet getWallet(User user) {

        return walletRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
    }

    @Override
    @Transactional
    public Wallet addMoney(User user, BigDecimal amount) {

        Wallet wallet = getWallet(user);

        wallet.setBalance(
                wallet.getBalance().add(amount)
        );

        return walletRepository.save(wallet);
    }
}