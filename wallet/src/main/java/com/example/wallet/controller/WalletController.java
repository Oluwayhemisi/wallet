package com.example.wallet.controller;

import com.example.wallet.dto.request.IntraTransferRequest;
import com.example.wallet.exception.WalletException;
import com.example.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
public class WalletController {
    private final WalletService walletService;

    @GetMapping("/balance")
    public ResponseEntity<BigDecimal> getBalance(@RequestParam String sessionId, @RequestParam String deviceId) throws WalletException {
        BigDecimal balance = walletService.getBalance(sessionId, deviceId);
        return ResponseEntity.ok(balance);
    }

    @PostMapping("/transfer/intra")
    public ResponseEntity<String> intraWalletTransfer(@RequestBody IntraTransferRequest request) throws WalletException {
        String response = walletService.intraWalletTransfer(request);
        return ResponseEntity.ok(response);
    }
}
