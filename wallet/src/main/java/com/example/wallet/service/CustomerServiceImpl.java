package com.example.wallet.service;

import com.example.wallet.config.SessionManager;
import com.example.wallet.dto.DoTransDto;
import com.example.wallet.dto.request.LoginRequest;
import com.example.wallet.dto.response.LoginResponse;
import com.example.wallet.dto.response.ResponseCode;
import com.example.wallet.dto.request.UserRequest;
import com.example.wallet.exception.WalletException;
import com.example.wallet.model.Account;
import com.example.wallet.model.Device;
import com.example.wallet.model.User;
import com.example.wallet.model.WalletBalance;
import com.example.wallet.repo.AccountRepo;
import com.example.wallet.repo.DeviceRepo;
import com.example.wallet.repo.UserRepo;
import com.example.wallet.repo.WalletBalanceRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j
public class CustomerServiceImpl implements CustomerService {
    @Autowired
    DeviceRepo deviceRepository;
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private AccountRepo accountRepo;
    @Autowired
    private WalletBalanceRepo walletBalanceRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private SessionManager sessionManager;

    @Override
    public String createUserAndAccount(UserRequest userRequest) throws WalletException {
        if (userRequest == null || userRequest.getEmail() == null || userRequest.getPassword() == null) {
            throw new WalletException(ResponseCode.ERROR, "Invalid input");
        }

        try {
            validateUserExistence(userRequest.getEmail());

            User savedUser = createNewUser(userRequest);

            Account savedAccount = createAccountForUser(savedUser);

            initializeWalletBalance(savedAccount);

            return "Account has been successfully created with walletId: " + savedAccount.getAccountNumber();
        } catch (WalletException e) {
            throw new WalletException(ResponseCode.ERROR, "Failed to create user account: " + e.getMessage());
        }
    }


    private void validateUserExistence(String email) throws WalletException {
        if (userRepo.findByEmail(email).isPresent()) {
            throw new WalletException(ResponseCode.ERROR, "User with this email already exists");
        }
    }

    private User createNewUser(UserRequest userRequest) {
        User user = new User();
        user.setEmail(userRequest.getEmail());
        user.setPasswordHash(passwordEncoder.encode(userRequest.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setIsActive(true);
        return userRepo.save(user);
    }

    private Account createAccountForUser(User savedUser) {
        Account account = new Account();
        account.setAccountNumber(generateAccountNumber());
        account.setUser(savedUser);
        return accountRepo.save(account);
    }

    private void initializeWalletBalance(Account savedAccount) {
        WalletBalance walletBalance = new WalletBalance();
        walletBalance.setAccount(savedAccount);
        walletBalance.setAmount(BigDecimal.ZERO);
        walletBalanceRepo.save(walletBalance);
    }

    private String generateAccountNumber() {
        return String.valueOf(ThreadLocalRandom.current().nextLong(1000000000L, 9999999999L));
    }

    public LoginResponse login(LoginRequest request) throws WalletException {
        if (request == null || request.getEmail() == null || request.getDeviceDto() == null || request.getDeviceDto().getDeviceId() == null) {
            throw new WalletException(ResponseCode.ERROR, "Invalid login request");
        }

        try {
            User user = userRepo.findByEmail(request.getEmail())
                    .orElseThrow(() -> new WalletException(ResponseCode.ERROR, "User not found"));

            if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
                user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
                userRepo.save(user);
                throw new WalletException(ResponseCode.ERROR, "Incorrect password");
            }

            Device device = deviceRepository.findByDeviceId(request.getDeviceDto().getDeviceId());
            boolean isNewDevice = false;

            if (device == null) {
                isNewDevice = true;
                validateMaxDevices(user, isNewDevice);
                device = new Device();
                device.setDeviceId(request.getDeviceDto().getDeviceId());
                device.setDeviceName(request.getDeviceDto().getDeviceName());
                device.setDeviceModel(request.getDeviceDto().getDeviceModel());
                device.setRegisteredAt(LocalDateTime.now());
                device.setUser(user);
                deviceRepository.save(device);
            } else {
                if (!device.getUser().getId().equals(user.getId())) {
                    throw new WalletException(ResponseCode.ERROR, "This device is registered to another user");
                }
            }

            String sessionId = sessionManager.createSession(user.getId());
            user.setLastLoginAt(LocalDateTime.now());
            user.setFailedLoginAttempts(0);
            userRepo.save(user);

            LoginResponse response = new LoginResponse();
            response.setSessionId(sessionId);
            response.setNewDevice(isNewDevice);
            return response;

        } catch (WalletException e) {
            throw new WalletException(ResponseCode.ERROR, "Login failed: " + e.getMessage());
        }
    }


    private void validateMaxDevices(User user, boolean isNewDevice) throws WalletException {
        if (!isNewDevice) {
            return;
        }

        List<Device> userDevices = deviceRepository.findByUserId(user.getId());
        int maxDevices = 3;

        if (userDevices.size() >= maxDevices) {
            throw new WalletException(ResponseCode.ERROR, "Maximum number of devices reached");
        }
    }


    @Override
    public void doIntraTransfer(DoTransDto request) {

    }
}
