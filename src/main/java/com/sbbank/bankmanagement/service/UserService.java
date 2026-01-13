package com.sbbank.bankmanagement.service;

import com.sbbank.bankmanagement.dto.TransferRequest;
import com.sbbank.bankmanagement.model.Transaction;
import com.sbbank.bankmanagement.model.User;
import com.sbbank.bankmanagement.repository.TransactionRepository;
import com.sbbank.bankmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public List<Transaction> getRecentTransactions(String accountId) {
        List<Transaction> sent = transactionRepository.findBySenderAccountId(accountId);
        List<Transaction> received = transactionRepository.findByReceiverAccountId(accountId);
        sent.addAll(received);
        return sent;
    }

    public String transferMoney(String senderEmail, TransferRequest request) {
        User sender = userRepository.findByEmail(senderEmail).orElseThrow(() -> new RuntimeException("Sender not found"));
        if (sender.getBalance() < request.getAmount()) {
            throw new RuntimeException("Insufficient balance");
        }
        User receiver = userRepository.findByAccountId(request.getReceiverAccountId()).orElseThrow(() -> new RuntimeException("Receiver not found"));

        sender.setBalance(sender.getBalance() - request.getAmount());
        receiver.setBalance(receiver.getBalance() + request.getAmount());
        userRepository.save(sender);
        userRepository.save(receiver);

        Transaction tx = new Transaction();
        tx.setSenderAccountId(sender.getAccountId());
        tx.setReceiverAccountId(receiver.getAccountId());
        tx.setAmount(request.getAmount());
        tx.setType("TRANSFER");
        tx.setTimestamp(LocalDateTime.now());
        transactionRepository.save(tx);

        return "Transfer successful";
    }

    public String addFunds(String userEmail, double amount) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new RuntimeException("User not found"));
        if (amount <= 0) throw new RuntimeException("Amount must be positive");
        user.setBalance(user.getBalance() + amount);
        userRepository.save(user);

        Transaction tx = new Transaction();
        tx.setSenderAccountId("EXTERNAL");
        tx.setReceiverAccountId(user.getAccountId());
        tx.setAmount(amount);
        tx.setType("CREDIT");
        tx.setTimestamp(LocalDateTime.now());
        transactionRepository.save(tx);

        return "Funds added successfully";
    }
}
