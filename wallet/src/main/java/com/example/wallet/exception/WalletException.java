package com.example.wallet.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
public class WalletException extends Exception {

    private final String code;

    public WalletException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
