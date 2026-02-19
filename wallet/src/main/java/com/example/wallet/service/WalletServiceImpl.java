package com.example.wallet.service;

import com.example.wallet.config.SessionManager;
import com.example.wallet.dto.request.IntraTransferRequest;
import com.example.wallet.dto.response.ResponseCode;
import com.example.wallet.exception.WalletException;
import com.example.wallet.model.Account;
import com.example.wallet.model.Device;
import com.example.wallet.model.User;
import com.example.wallet.model.WalletBalance;
import com.example.wallet.repo.AccountRepo;
import com.example.wallet.repo.DeviceRepo;
import com.example.wallet.repo.UserRepo;
import com.example.wallet.repo.WalletBalanceRepo;
import io.micrometer.common.util.StringUtils;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
public class WalletServiceImpl implements WalletService {
    @Autowired
    private SessionManager sessionManager;
    @Autowired
    private DeviceRepo deviceRepository;
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private AccountRepo accountRepo;
    @Autowired
    private WalletBalanceRepo walletBalanceRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public BigDecimal getBalance(String sessionId, String deviceId) throws WalletException {

        log.info("Fetching wallet balance | sessionId={} | deviceId={}", sessionId, deviceId);

        if (!sessionManager.validateSession(sessionId)) {
            log.error("Session validation failed | sessionId={}", sessionId);
            throw new WalletException(ResponseCode.ERROR, "Session expired");
        }

        Device device = deviceRepository.findByDeviceId(deviceId);
        if (device == null) {
            log.error("Invalid device | deviceId={}", deviceId);
            throw new WalletException(ResponseCode.ERROR, "Invalid device");
        }

        User user = device.getUser();
        log.debug("Device validated | userId={}", user.getId());

        Account account = accountRepo.findByUserId(user.getId())
                .orElseThrow(() -> {
                    log.error("Account not found | userId={}", user.getId());
                    return new WalletException(ResponseCode.ERROR, "Account not found");
                });

        WalletBalance balance = walletBalanceRepo.findByAccount(account)
                .orElseThrow(() -> {
                    log.error("Wallet balance not found | accountId={}", account.getId());
                    return new WalletException(ResponseCode.ERROR, "Balance not found");
                });

        log.info("Balance fetched successfully | userId={} | amount={}",
                user.getId(), balance.getAmount());

        return balance.getAmount();
    }


    @Transactional
    @Override
    public String intraWalletTransfer(IntraTransferRequest request) throws WalletException {
        log.info("Intra-wallet transfer initiated");

        if (request == null) {
            log.error("Transfer request is null");
            throw new WalletException(ResponseCode.ERROR, "Invalid request");
        }

        log.info("Transfer request received | source={} | destination={} | amount={}",
                request.getSourceAccountNumber(),
                request.getDestinationAccountNumber(),
                request.getAmount());

        if (StringUtils.isBlank(request.getSessionId())) {
            log.error("Session ID missing");
            throw new WalletException(ResponseCode.ERROR, "Session ID required");
        }

        if (StringUtils.isBlank(request.getDeviceId())) {
            log.error("Device ID missing");
            throw new WalletException(ResponseCode.ERROR, "Device ID required");
        }

        if (StringUtils.isBlank(request.getSourceAccountNumber())) {
            log.error("Source account missing");
            throw new WalletException(ResponseCode.ERROR, "Source account required");
        }

        if (StringUtils.isBlank(request.getDestinationAccountNumber())) {
            log.error("Destination account missing");
            throw new WalletException(ResponseCode.ERROR, "Destination account required");
        }

        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            log.error("Invalid transfer amount | amount={}", request.getAmount());
            throw new WalletException(ResponseCode.ERROR, "Invalid amount");
        }

        if (StringUtils.isBlank(request.getTransactionPin())) {
            log.error("Transaction PIN missing");
            throw new WalletException(ResponseCode.ERROR, "Transaction PIN required");
        }

        if (request.getSourceAccountNumber()
                .equalsIgnoreCase(request.getDestinationAccountNumber())) {
            log.error("Attempt to transfer to same account | account={}",
                    request.getSourceAccountNumber());
            throw new WalletException(ResponseCode.ERROR, "Cannot transfer to same account");
        }

        if (!sessionManager.validateSession(request.getSessionId())) {
            log.error("Invalid or expired session | sessionId={}", request.getSessionId());
            throw new WalletException(ResponseCode.ERROR, "Session expired or invalid");
        }

        Long sessionUserId = sessionManager.getUserId(request.getSessionId());
        log.info("Session validated | userId={}", sessionUserId);

        Device device = deviceRepository.findByDeviceId(request.getDeviceId());
        if (device == null) {
            log.error("Invalid device | deviceId={}", request.getDeviceId());
            throw new WalletException(ResponseCode.ERROR, "Invalid device");
        }

        User user = device.getUser();

        if (!user.getId().equals(sessionUserId)) {
            log.error("Session user mismatch | sessionUserId={} | deviceUserId={}",
                    sessionUserId, user.getId());
            throw new WalletException(ResponseCode.ERROR, "Session does not belong to device owner");
        }

        if (user.getTransactionPinHash() == null) {
            log.error("Transaction PIN not set | userId={}", user.getId());
            throw new WalletException(ResponseCode.ERROR, "Transaction PIN not set");
        }

        if (!passwordEncoder.matches(request.getTransactionPin(), user.getTransactionPinHash())) {
            user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
            userRepo.save(user);

            log.warn("Invalid transaction PIN attempt | userId={} | failedAttempts={}",
                    user.getId(), user.getFailedLoginAttempts());
            throw new WalletException(ResponseCode.ERROR, "Invalid transaction PIN");
        }

        user.setFailedLoginAttempts(0);
        userRepo.save(user);
        log.debug("Transaction PIN validated | userId={}", user.getId());

        Account sourceAccount = accountRepo.findByAccountNumber(request.getSourceAccountNumber())
                .orElseThrow(() -> {
                    log.warn("Source account not found | accountNumber={}", request.getSourceAccountNumber());
                    return new WalletException(ResponseCode.ERROR, "Source account not found");
                });

        if (!sourceAccount.getUser().getId().equals(user.getId())) {
            log.warn("Unauthorized source account access | userId={} | accountId={}", user.getId(), sourceAccount.getId());
            throw new WalletException(ResponseCode.ERROR, "Source account does not belong to user");
        }

        WalletBalance sourceBalance = walletBalanceRepo.findByAccount(sourceAccount)
                .orElseThrow(() -> {
                    log.warn("Wallet balance not found | accountId={}", sourceAccount.getId());
                    return new WalletException(ResponseCode.ERROR, "Wallet balance not found");
                });

        if (sourceBalance.getAmount().compareTo(request.getAmount()) < 0) {
            log.warn("Insufficient balance | userId={} | available={} | requested={}", user.getId(), sourceBalance.getAmount(), request.getAmount());
            throw new WalletException(ResponseCode.ERROR, "Insufficient balance");
        }

        sourceBalance.setAmount(sourceBalance.getAmount().subtract(request.getAmount()));

        walletBalanceRepo.save(sourceBalance);
        log.info("Transfer successful | userId={} | debitedAmount={} | newBalance={}", user.getId(), request.getAmount(), sourceBalance.getAmount());
        return "Transfer successful";
    }


}
