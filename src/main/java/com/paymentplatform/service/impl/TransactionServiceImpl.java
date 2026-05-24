package com.paymentplatform.service.impl;

import ch.qos.logback.classic.Logger;
import com.paymentplatform.dto.TransferRequest;
import com.paymentplatform.entity.Transaction;
import com.paymentplatform.entity.User;
import com.paymentplatform.entity.Wallet;
import com.paymentplatform.enums.TransactionStatus;
import com.paymentplatform.enums.TransactionType;
import com.paymentplatform.exception.InsufficientBalanceException;
import com.paymentplatform.exception.ResourceNotFoundException;
import com.paymentplatform.exception.WalletFrozenException;
import com.paymentplatform.repository.TransactionRepository;
import com.paymentplatform.repository.UserRepository;
import com.paymentplatform.repository.WalletRepository;
import com.paymentplatform.service.TransactionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl
        implements TransactionService {

    private final UserRepository userRepository;

    private final WalletRepository walletRepository;

    private final TransactionRepository transactionRepository;

    @Override
    @Transactional

    public Transaction transferMoney(
            User sender,
            TransferRequest request
    ) {

        /*
            FIND RECEIVER
         */
        User receiver = userRepository
                .findByEmail(request.getReceiverEmail())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Receiver not found"
                        ));

        /*
            GET WALLETS
         */
        Wallet senderWallet = walletRepository
                .findByUser(sender)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Sender wallet not found"
                        ));

        Wallet receiverWallet = walletRepository
                .findByUser(receiver)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Receiver wallet not found"
                        ));
        if (senderWallet.getFrozen()) {

            throw new WalletFrozenException(
                    "Your wallet is frozen"
            );
        }

        /*
            CHECK BALANCE
         */
        if (senderWallet.getBalance()
                .compareTo(request.getAmount()) < 0) {

            throw new InsufficientBalanceException(
                    "Insufficient balance"
            );
        }

        if (receiverWallet.getFrozen()) {

            throw new WalletFrozenException(
                    "Receiver wallet is frozen"
            );
        }
        if (request.getAmount()
                .compareTo(
                        BigDecimal.valueOf(50000)
                ) > 0) {
            log.warn(
                    "Suspicious high-value transfer detected: {}",
                    request.getAmount()
            );
        }

        /*
            DEBIT SENDER
         */
        senderWallet.setBalance(
                senderWallet.getBalance()
                        .subtract(request.getAmount())
        );

        /*
            CREDIT RECEIVER
         */
        receiverWallet.setBalance(
                receiverWallet.getBalance()
                        .add(request.getAmount())
        );

        walletRepository.save(senderWallet);

        walletRepository.save(receiverWallet);

        /*
            CREATE TRANSACTION
         */
        Transaction transaction = Transaction.builder()
                .senderWallet(senderWallet)
                .receiverWallet(receiverWallet)
                .amount(request.getAmount())
                .description(request.getDescription())
                .transactionType(TransactionType.TRANSFER)
                .status(TransactionStatus.SUCCESS)
                .build();

        return transactionRepository.save(transaction);
    }
    @Override
    public Page<Transaction> getSentTransactions(
            User user,
            Pageable pageable
    ) {

        Wallet wallet = walletRepository
                .findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Wallet not found"
                        ));

        return transactionRepository
                .findBySenderWallet(
                        wallet,
                        pageable
                );
    }

    @Override
    public Page<Transaction> getReceivedTransactions(
            User user,
            Pageable pageable
    ) {

        Wallet wallet = walletRepository
                .findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Wallet not found"
                        ));

        return transactionRepository
                .findByReceiverWallet(
                        wallet,
                        pageable
                );
    }

    @Override
    public Transaction getByReferenceId(
            String referenceId
    ) {

        return transactionRepository
                .findByReferenceId(referenceId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Transaction not found"
                        ));
    }
}