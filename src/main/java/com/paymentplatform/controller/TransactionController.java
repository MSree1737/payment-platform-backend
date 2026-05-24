package com.paymentplatform.controller;

import com.paymentplatform.dto.TransactionResponseDTO;
import com.paymentplatform.dto.TransferRequest;
import com.paymentplatform.entity.Transaction;
import com.paymentplatform.entity.User;
import com.paymentplatform.mapper.TransactionMapper;
import com.paymentplatform.repository.UserRepository;
import com.paymentplatform.service.TransactionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    private final UserRepository userRepository;

    @PostMapping("/transfer")
    public TransactionResponseDTO transferMoney(
            Authentication authentication,
            @Valid @RequestBody TransferRequest request
    ) {

        String email = authentication.getName();

        User sender = userRepository
                .findByEmail(email)
                .orElseThrow();

        Transaction transaction =
                transactionService.transferMoney(
                        sender,
                        request
                );

        return TransactionMapper.toDTO(transaction);
    }
    @GetMapping("/sent")
    public Page<TransactionResponseDTO>
    getSentTransactions(

            Authentication authentication,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "5")
            int size
    ) {

        String email = authentication.getName();

        User user = userRepository
                .findByEmail(email)
                .orElseThrow();

        Pageable pageable =
                PageRequest.of(page, size);

        return transactionService
                .getSentTransactions(
                        user,
                        pageable
                )
                .map(TransactionMapper::toDTO);
    }
    @GetMapping("/received")
    public Page<TransactionResponseDTO>
    getReceivedTransactions(

            Authentication authentication,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "5")
            int size
    ) {

        String email = authentication.getName();

        User user = userRepository
                .findByEmail(email)
                .orElseThrow();

        Pageable pageable =
                PageRequest.of(page, size);

        return transactionService
                .getReceivedTransactions(
                        user,
                        pageable
                )
                .map(TransactionMapper::toDTO);
    }
    @GetMapping("/reference/{referenceId}")
    public TransactionResponseDTO
    getByReferenceId(
            @PathVariable String referenceId
    ) {

        Transaction transaction =
                transactionService
                        .getByReferenceId(referenceId);

        return TransactionMapper.toDTO(transaction);
    }
}