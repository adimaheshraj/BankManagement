package com.sbbank.bankmanagement.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "loans")
public class Loan {
    @Id
    private String id;
    private String userId;
    private String loanType;
    private double amount;
    private int duration; // in months
    private String nominee;
    private String status = "PENDING"; // PENDING, APPROVED, REJECTED
}
