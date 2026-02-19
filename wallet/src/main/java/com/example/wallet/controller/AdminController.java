package com.example.wallet.controller;

import com.example.wallet.exception.WalletException;
import com.example.wallet.model.WalletBalance;
import com.example.wallet.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @PostMapping("/fund-wallet")
    public ResponseEntity<String> fundWallet(@RequestParam String sessionId, @RequestParam String accountNumber, @RequestParam BigDecimal amount) throws WalletException {
        WalletBalance wallet = adminService.fundWallet(sessionId, accountNumber, amount);
        return ResponseEntity.ok("Wallet funded successfully. New balance: " + wallet.getAmount());
    }
}
