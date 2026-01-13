package com.sbbank.bankmanagement.dto;

import lombok.Data;

@Data
public class TransferRequest {
    private String receiverAccountId;
    private double amount;
}
