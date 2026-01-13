package com.sbbank.bankmanagement.service;

import com.sbbank.bankmanagement.dto.LoanRequest;
import com.sbbank.bankmanagement.model.Loan;
import com.sbbank.bankmanagement.model.Transaction;
import com.sbbank.bankmanagement.model.User;
import com.sbbank.bankmanagement.repository.LoanRepository;
import com.sbbank.bankmanagement.repository.TransactionRepository;
import com.sbbank.bankmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoanService {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    public String applyLoan(String userEmail, LoanRequest request) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new RuntimeException("User not found"));

        Loan loan = new Loan();
        loan.setUserId(user.getId());
        loan.setLoanType(request.getLoanType());
        loan.setAmount(request.getAmount());
        loan.setDuration(request.getDuration());
        loan.setNominee(request.getNominee());
        loanRepository.save(loan);

        return "Loan application submitted successfully";
    }

    public List<Loan> getLoansByUser(String userId) {
        return loanRepository.findByUserId(userId);
    }

    public String approveLoan(String loanId) {
        Loan loan = loanRepository.findById(loanId).orElseThrow(() -> new RuntimeException("Loan not found"));
        loan.setStatus("APPROVED");
        loanRepository.save(loan);

        User user = userRepository.findById(loan.getUserId()).orElseThrow(() -> new RuntimeException("User not found"));
        user.setBalance(user.getBalance() + loan.getAmount());
        userRepository.save(user);

        Transaction transaction = new Transaction();
        transaction.setSenderAccountId("BANK");
        transaction.setReceiverAccountId(user.getAccountId());
        transaction.setAmount(loan.getAmount());
        transaction.setType("LOAN");
        transactionRepository.save(transaction);

        return "Loan approved and amount credited";
    }

    public String rejectLoan(String loanId) {
        Loan loan = loanRepository.findById(loanId).orElseThrow(() -> new RuntimeException("Loan not found"));
        loan.setStatus("REJECTED");
        loanRepository.save(loan);
        return "Loan rejected";
    }
}
