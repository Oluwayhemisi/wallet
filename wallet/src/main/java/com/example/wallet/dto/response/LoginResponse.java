package com.example.wallet.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponse {
    private String sessionId;
    private boolean newDevice;
    private String accountNumber;   //or wallet id

}
