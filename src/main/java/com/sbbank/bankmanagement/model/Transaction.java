package com.sbbank.bankmanagement.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "transactions")
public class Transaction {
    @Id
    private String id;
    private String senderAccountId;
    private String receiverAccountId;
    private double amount;
    private String type; // TRANSFER, DEPOSIT, LOAN
    private LocalDateTime timestamp = LocalDateTime.now();
}
