package com.paymentplatform.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.paymentplatform.enums.TransactionStatus;
import com.paymentplatform.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String referenceId;

    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    @Column(nullable = false)
    private BigDecimal amount;

    private String description;

    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "sender_wallet_id")
    @JsonIgnoreProperties({
            "sentTransactions",
            "receivedTransactions"
    })
    private Wallet senderWallet;

    @ManyToOne
    @JoinColumn(name = "receiver_wallet_id")
    @JsonIgnoreProperties({
            "sentTransactions",
            "receivedTransactions"
    })
    private Wallet receiverWallet;

    @PrePersist
    public void prePersist() {

        createdAt = LocalDateTime.now();

        if (referenceId == null) {
            referenceId = UUID.randomUUID().toString();
        }

        if (status == null) {
            status = TransactionStatus.PENDING;
        }
    }
}