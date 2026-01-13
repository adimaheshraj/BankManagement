package com.sbbank.bankmanagement.service;

import com.sbbank.bankmanagement.dto.DepositRequest;
import com.sbbank.bankmanagement.model.Deposit;
import com.sbbank.bankmanagement.model.Transaction;
import com.sbbank.bankmanagement.model.User;
import com.sbbank.bankmanagement.repository.DepositRepository;
import com.sbbank.bankmanagement.repository.TransactionRepository;
import com.sbbank.bankmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DepositService {

    @Autowired
    private DepositRepository depositRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    public String createDeposit(String userEmail, DepositRequest request) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new RuntimeException("User not found"));
        if (user.getBalance() < request.getAmount()) {
            throw new RuntimeException("Insufficient balance");
        }
        user.setBalance(user.getBalance() - request.getAmount());
        userRepository.save(user);

        Deposit deposit = new Deposit();
        deposit.setUserId(user.getId());
        deposit.setAmount(request.getAmount());
        deposit.setDuration(request.getDuration());
        deposit.setNominee(request.getNominee());
        deposit.setMaturityDate(LocalDateTime.now().plusMonths(request.getDuration()));
        deposit.setStatus("ACTIVE");
        depositRepository.save(deposit);

        Transaction transaction = new Transaction();
        transaction.setSenderAccountId(user.getAccountId());
        transaction.setReceiverAccountId("BANK");
        transaction.setAmount(request.getAmount());
        transaction.setType("DEPOSIT");
        transactionRepository.save(transaction);

        return "Deposit created successfully";
    }

    public List<Deposit> getDepositsByUser(String userId) {
        return depositRepository.findByUserId(userId);
    }

    // Method to credit maturity amount (to be called periodically or on maturity)
    public void creditMaturityAmount(Deposit deposit) {
        User user = userRepository.findById(deposit.getUserId()).orElseThrow(() -> new RuntimeException("User not found"));
        // Simple interest calculation, e.g., 5% per year
        double interest = deposit.getAmount() * 0.05 * (deposit.getDuration() / 12.0);
        user.setBalance(user.getBalance() + deposit.getAmount() + interest);
        userRepository.save(user);
        deposit.setStatus("MATURED");
        depositRepository.save(deposit);

        Transaction transaction = new Transaction();
        transaction.setSenderAccountId("BANK");
        transaction.setReceiverAccountId(user.getAccountId());
        transaction.setAmount(deposit.getAmount() + interest);
        transaction.setType("DEPOSIT_MATURITY");
        transactionRepository.save(transaction);
    }
}
