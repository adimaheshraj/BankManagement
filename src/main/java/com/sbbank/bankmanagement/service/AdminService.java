package com.sbbank.bankmanagement.service;

import com.sbbank.bankmanagement.model.Deposit;
import com.sbbank.bankmanagement.model.Loan;
import com.sbbank.bankmanagement.model.Transaction;
import com.sbbank.bankmanagement.model.User;
import com.sbbank.bankmanagement.repository.DepositRepository;
import com.sbbank.bankmanagement.repository.LoanRepository;
import com.sbbank.bankmanagement.repository.TransactionRepository;
import com.sbbank.bankmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private DepositRepository depositRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private DepositService depositService;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public List<Deposit> getAllDeposits() {
        return depositRepository.findAll();
    }

    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    // Method to process matured deposits (to be called periodically)
    public void processMaturedDeposits() {
        List<Deposit> deposits = depositRepository.findAll();
        for (Deposit deposit : deposits) {
            if ("ACTIVE".equals(deposit.getStatus()) && deposit.getMaturityDate().isBefore(LocalDateTime.now())) {
                depositService.creditMaturityAmount(deposit);
            }
        }
    }
}
