package com.example.wallet.service;


import com.example.wallet.dto.DoTransDto;
import com.example.wallet.dto.request.LoginRequest;
import com.example.wallet.dto.request.UserRequest;
import com.example.wallet.dto.response.LoginResponse;
import com.example.wallet.exception.WalletException;

public interface CustomerService {

    String createUserAndAccount(UserRequest user) throws WalletException;

    void doIntraTransfer(DoTransDto request);

    LoginResponse login(LoginRequest request) throws WalletException;

}