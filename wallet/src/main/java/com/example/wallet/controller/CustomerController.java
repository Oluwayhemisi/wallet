package com.example.wallet.controller;

import com.example.wallet.dto.request.LoginRequest;
import com.example.wallet.dto.request.SetPinRequest;
import com.example.wallet.dto.request.UserRequest;
import com.example.wallet.dto.response.LoginResponse;
import com.example.wallet.exception.UserException;
import com.example.wallet.exception.WalletException;
import com.example.wallet.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;

    @PostMapping("/create")
    public ResponseEntity<String> createUser(@RequestBody UserRequest userRequest) throws UserException {
        String message = customerService.createUserAndAccount(userRequest);
        return ResponseEntity.ok(message);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) throws UserException {
        LoginResponse loginResponse = customerService.login(loginRequest);
        return ResponseEntity.ok(loginResponse);
    }

    @PostMapping("/set-transaction-pin")
    public ResponseEntity<String> setTransactionPin(@RequestBody SetPinRequest request) throws UserException {
        String message = customerService.setTransactionPin(request);
        return ResponseEntity.ok(message);
    }


}
