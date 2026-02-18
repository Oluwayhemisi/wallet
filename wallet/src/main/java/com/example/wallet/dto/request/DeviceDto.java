package com.example.wallet.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DeviceDto {
    private String deviceName;
    private String deviceModel;
    private String deviceOs;
    private String deviceId;
}
