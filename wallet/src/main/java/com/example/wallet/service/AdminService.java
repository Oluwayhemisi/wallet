package com.example.wallet.service;

import com.example.wallet.Enum.Role;
import com.example.wallet.config.SessionManager;
import com.example.wallet.dto.response.ResponseCode;
import com.example.wallet.exception.WalletException;
import com.example.wallet.model.Account;
import com.example.wallet.model.User;
import com.example.wallet.model.WalletBalance;
import com.example.wallet.repo.AccountRepo;
import com.example.wallet.repo.DeviceRepo;
import com.example.wallet.repo.UserRepo;
import com.example.wallet.repo.WalletBalanceRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AdminService {
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private AccountRepo accountRepo;
    @Autowired
    private WalletBalanceRepo walletBalanceRepo;
    @Autowired
    private SessionManager sessionManager;

    public WalletBalance fundWallet(String sessionId, String targetAccountNumber, BigDecimal amount) throws WalletException {
        if (!sessionManager.validateSession(sessionId)) {
            throw new WalletException(ResponseCode.ERROR, "Invalid or expired session");
        }

        Long adminUserId = sessionManager.getUserId(sessionId);
        if (adminUserId == null) {
            throw new WalletException(ResponseCode.ERROR, "Session does not belong to any user");
        }

        User admin = userRepo.findById(adminUserId).orElseThrow(() -> new WalletException(ResponseCode.ERROR, "Admin not found"));
        if (admin.getRole() != Role.ADMIN && admin.getRole() != Role.SUPER_ADMIN) {
            throw new WalletException(ResponseCode.ERROR, "Unauthorized: Only admin can fund wallets");
        }

        Account account = accountRepo.findByAccountNumber(targetAccountNumber).orElseThrow(() -> new WalletException(ResponseCode.ERROR, "Target account not found"));
        WalletBalance wallet = walletBalanceRepo.findByAccount(account).orElseThrow(() -> new WalletException(ResponseCode.ERROR, "Wallet not found"));
        wallet.setAmount(wallet.getAmount().add(amount));
        walletBalanceRepo.save(wallet);

        return wallet;
    }


}
