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
@Document(collection = "deposits")
public class Deposit {
    @Id
    private String id;
    private String userId;
    private double amount;
    private int duration; // in months
    private String nominee;
    private LocalDateTime maturityDate;
    private String status = "ACTIVE"; // ACTIVE, MATURED
}
