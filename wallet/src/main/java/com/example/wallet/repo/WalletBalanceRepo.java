package com.example.wallet.repo;

import com.example.wallet.model.Account;
import com.example.wallet.model.WalletBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WalletBalanceRepo extends JpaRepository<WalletBalance, Long> {
    Optional<WalletBalance> findByAccount(Account account);

}
