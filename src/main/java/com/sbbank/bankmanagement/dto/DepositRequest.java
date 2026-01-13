package com.sbbank.bankmanagement.dto;

import lombok.Data;

@Data
public class DepositRequest {
    private double amount;
    private int duration; // in months
    private String nominee;
}
