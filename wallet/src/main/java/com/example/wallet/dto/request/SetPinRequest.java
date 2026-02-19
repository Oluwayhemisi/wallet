package com.example.wallet.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SetPinRequest {
    private String pin;
    private String repeatPin;
    private String sessionId;
    private String deviceId;
}
