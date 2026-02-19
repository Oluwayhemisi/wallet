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
    public ResponseEntity<?> getBalance(@RequestParam String sessionId, @RequestParam String deviceId) {
        try {
            BigDecimal balance = walletService.getBalance(sessionId, deviceId);
            return ResponseEntity.ok(balance);
        } catch (WalletException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + e.getMessage());
        }
    }


    @PostMapping("/transfer/intra")
    public ResponseEntity<?> intraWalletTransfer(@RequestBody IntraTransferRequest request) {
        try {
            String response = walletService.intraWalletTransfer(request);
            return ResponseEntity.ok(response);
        } catch (WalletException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + e.getMessage());
        }
    }
}
