package com.sbbank.bankmanagement.controller;

import com.sbbank.bankmanagement.model.Deposit;
import com.sbbank.bankmanagement.model.Loan;
import com.sbbank.bankmanagement.model.Transaction;
import com.sbbank.bankmanagement.model.User;
import com.sbbank.bankmanagement.service.AdminService;
import com.sbbank.bankmanagement.service.LoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private LoanService loanService;

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(@RequestAttribute("role") String role) {
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "You do not have permission to access this feature"));
        }
        try {
            List<User> users = adminService.getAllUsers();
            return ResponseEntity.ok().body(users);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/transactions")
    public ResponseEntity<?> getAllTransactions(@RequestAttribute("role") String role) {
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "You do not have permission to access this feature"));
        }
        try {
            List<Transaction> transactions = adminService.getAllTransactions();
            return ResponseEntity.ok().body(transactions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/deposits")
    public ResponseEntity<?> getAllDeposits(@RequestAttribute("role") String role) {
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "You do not have permission to access this feature"));
        }
        try {
            List<Deposit> deposits = adminService.getAllDeposits();
            return ResponseEntity.ok().body(deposits);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/loans")
    public ResponseEntity<?> getAllLoans(@RequestAttribute("role") String role) {
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "You do not have permission to access this feature"));
        }
        try {
            List<Loan> loans = adminService.getAllLoans();
            return ResponseEntity.ok().body(loans);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/loan/{loanId}/approve")
    public ResponseEntity<?> approveLoan(@PathVariable String loanId, @RequestAttribute("role") String role) {
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "You do not have permission to access this feature"));
        }
        try {
            String message = loanService.approveLoan(loanId);
            return ResponseEntity.ok().body(java.util.Map.of("message", message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/loan/{loanId}/reject")
    public ResponseEntity<?> rejectLoan(@PathVariable String loanId, @RequestAttribute("role") String role) {
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "You do not have permission to access this feature"));
        }
        try {
            String message = loanService.rejectLoan(loanId);
            return ResponseEntity.ok().body(java.util.Map.of("message", message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }
}
