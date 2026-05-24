package com.paymentplatform.repository;

import com.paymentplatform.entity.Transaction;
import com.paymentplatform.entity.Wallet;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    long countBySenderWallet(Wallet wallet);

    long countByReceiverWallet(Wallet wallet);

    Page<Transaction> findBySenderWallet(
            Wallet wallet,
            Pageable pageable
    );

    Page<Transaction> findByReceiverWallet(
            Wallet wallet,
            Pageable pageable
    );

    Optional<Transaction> findByReferenceId(
            String referenceId
    );
}