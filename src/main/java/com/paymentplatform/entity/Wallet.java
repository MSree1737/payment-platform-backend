package com.paymentplatform.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wallets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private BigDecimal balance;

    @Column(nullable = false)
    private String currency;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @OneToMany(mappedBy = "senderWallet")
    @JsonIgnore
    private java.util.List<Transaction> sentTransactions;

    @OneToMany(mappedBy = "receiverWallet")
    @JsonIgnore
    private java.util.List<Transaction> receivedTransactions;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();

        if (balance == null) {
            balance = BigDecimal.ZERO;
        }

        if (currency == null) {
            currency = "INR";
        }
    }
    @Builder.Default
    @Column(nullable = false)
    private Boolean frozen = false;

    private String freezeReason ;

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}