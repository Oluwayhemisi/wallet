package com.example.wallet.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class IntraTransferRequest {
    private String sessionId;
    private String deviceId;
    private String sourceAccountNumber;
    private String destinationAccountNumber;
    private BigDecimal amount;
    private String transactionPin;
    private String narration;
}
