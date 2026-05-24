package com.paymentplatform.service;

import com.paymentplatform.entity.User;
import com.paymentplatform.entity.Wallet;

import java.math.BigDecimal;

public interface WalletService {

    Wallet createWallet(User user);

    Wallet getWallet(User user);

    Wallet addMoney(User user, BigDecimal amount);

}