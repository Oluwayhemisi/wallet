package com.example.wallet.service;


import com.example.wallet.dto.DoTransDto;
import com.example.wallet.dto.request.LoginRequest;
import com.example.wallet.dto.request.SetPinRequest;
import com.example.wallet.dto.request.UserRequest;
import com.example.wallet.dto.response.LoginResponse;
import com.example.wallet.exception.UserException;
import com.example.wallet.exception.WalletException;

public interface CustomerService {

    String createUserAndAccount(UserRequest user) throws UserException;

    LoginResponse login(LoginRequest request) throws UserException;

    String setTransactionPin(SetPinRequest pinRequest) throws UserException;
}