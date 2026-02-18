package com.example.wallet.exception;


import lombok.Getter;

@Getter
public class UserException extends Exception {
    private final String code;

    public UserException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
