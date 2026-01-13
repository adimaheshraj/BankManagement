package com.sbbank.bankmanagement.repository;

import com.sbbank.bankmanagement.model.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String> {
    List<Transaction> findBySenderAccountId(String senderAccountId);
    List<Transaction> findByReceiverAccountId(String receiverAccountId);
}
