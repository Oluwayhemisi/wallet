package com.example.wallet.service;

import com.example.wallet.dto.DoTransDto;
import com.example.wallet.dto.request.IntraTransferRequest;
import com.example.wallet.exception.WalletException;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;

public interface WalletService {

    BigDecimal getBalance(String sessionId, String deviceId) throws WalletException;

    @Transactional
    String intraWalletTransfer(IntraTransferRequest request) throws WalletException;
}
