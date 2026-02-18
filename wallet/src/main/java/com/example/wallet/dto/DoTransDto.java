package com.example.wallet.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class DoTransDto {
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
}
