package com.paymentplatform.service;

import com.paymentplatform.dto.TransferRequest;
import com.paymentplatform.entity.Transaction;
import com.paymentplatform.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface TransactionService {

    Transaction transferMoney(
            User sender,
            TransferRequest request
    );
    Page<Transaction> getSentTransactions(
            User user,
            Pageable pageable
    );

    Page<Transaction> getReceivedTransactions(
            User user,
            Pageable pageable
    );

    Transaction getByReferenceId(
            String referenceId
    );
}