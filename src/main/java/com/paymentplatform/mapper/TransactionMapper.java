package com.paymentplatform.mapper;

import com.paymentplatform.dto.TransactionResponseDTO;
import com.paymentplatform.entity.Transaction;

public class TransactionMapper {

    public static TransactionResponseDTO
    toDTO(Transaction transaction) {

        return TransactionResponseDTO.builder()
                .referenceId(transaction.getReferenceId())
                .transactionType(
                        transaction.getTransactionType()
                )
                .status(transaction.getStatus())
                .amount(transaction.getAmount())
                .description(transaction.getDescription())
                .senderEmail(
                        transaction.getSenderWallet()
                                .getUser()
                                .getEmail()
                )
                .receiverEmail(
                        transaction.getReceiverWallet()
                                .getUser()
                                .getEmail()
                )
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}