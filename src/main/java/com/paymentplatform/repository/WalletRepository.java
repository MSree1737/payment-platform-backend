package com.paymentplatform.repository;

import com.paymentplatform.entity.User;
import com.paymentplatform.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByUser(User user);

}