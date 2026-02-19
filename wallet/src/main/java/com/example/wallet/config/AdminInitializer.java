package com.example.wallet.config;

import com.example.wallet.Enum.Role;
import com.example.wallet.model.Account;
import com.example.wallet.model.User;
import com.example.wallet.model.WalletBalance;
import com.example.wallet.repo.AccountRepo;
import com.example.wallet.repo.UserRepo;
import com.example.wallet.repo.WalletBalanceRepo;
import com.example.wallet.service.AdminService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class AdminInitializer {
    @Autowired
    private UserRepo userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AccountRepo accountRepo;
    @Autowired
    private WalletBalanceRepo walletBalanceRepo;

    @Value("${wallet.admin.email}")
    private String adminEmail;

    @Value("${wallet.admin.password}")
    private String adminPassword;

    @PostConstruct
    public void init() {
        if (userRepo.findByEmail(adminEmail).isEmpty()) {
            User admin = new User();
            admin.setEmail(adminEmail);
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.SUPER_ADMIN);
            admin.setCreatedAt(LocalDateTime.now());
            admin.setIsActive(true);
            userRepo.save(admin);

            Account adminAccount = new Account();
            adminAccount.setUser(admin);
            adminAccount.setAccountNumber(generateAccountNumber());
            accountRepo.save(adminAccount);

            WalletBalance wallet = new WalletBalance();
            wallet.setAccount(adminAccount);
            wallet.setAmount(BigDecimal.valueOf(1000.00).setScale(2, RoundingMode.HALF_UP));
            walletBalanceRepo.save(wallet);


        }
    }

    private String generateAccountNumber() {
        return String.valueOf(ThreadLocalRandom.current().nextLong(1000000000L, 9999999999L));
    }

}
