package com.sbbank.bankmanagement.controller;

import com.sbbank.bankmanagement.dto.DepositRequest;
import com.sbbank.bankmanagement.dto.LoanRequest;
import com.sbbank.bankmanagement.dto.TransferRequest;
import com.sbbank.bankmanagement.model.Deposit;
import com.sbbank.bankmanagement.model.Loan;
import com.sbbank.bankmanagement.model.Transaction;
import com.sbbank.bankmanagement.model.User;
import com.sbbank.bankmanagement.service.DepositService;
import com.sbbank.bankmanagement.service.LoanService;
import com.sbbank.bankmanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private DepositService depositService;

    @Autowired
    private LoanService loanService;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(@RequestAttribute("email") String email, @RequestAttribute("role") String role) {
        if (!"CUSTOMER".equals(role)) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "You do not have permission to access this feature"));
        }
        try {
            User user = userService.getUserByEmail(email);
            List<Transaction> transactions = userService.getRecentTransactions(user.getAccountId());
            java.util.Map<String, Object> resp = new java.util.HashMap<>();
            resp.put("user", user);
            resp.put("transactions", transactions);
            return ResponseEntity.ok().body(resp);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transferMoney(@RequestAttribute("email") String email, @RequestAttribute("role") String role, @RequestBody TransferRequest request) {
        if (!"CUSTOMER".equals(role)) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "You do not have permission to access this feature"));
        }
        try {
            String message = userService.transferMoney(email, request);
            return ResponseEntity.ok().body(java.util.Map.of("message", message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/deposit")
    public ResponseEntity<?> createDeposit(@RequestAttribute("email") String email, @RequestAttribute("role") String role, @RequestBody DepositRequest request) {
        if (!"CUSTOMER".equals(role)) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "You do not have permission to access this feature"));
        }
        try {
            String message = depositService.createDeposit(email, request);
            return ResponseEntity.ok().body(java.util.Map.of("message", message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/deposits")
    public ResponseEntity<?> getDeposits(@RequestAttribute("email") String email, @RequestAttribute("role") String role) {
        if (!"CUSTOMER".equals(role)) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "You do not have permission to access this feature"));
        }
        try {
            User user = userService.getUserByEmail(email);
            List<Deposit> deposits = depositService.getDepositsByUser(user.getId());
            return ResponseEntity.ok().body(deposits);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/loan")
    public ResponseEntity<?> applyLoan(@RequestAttribute("email") String email, @RequestAttribute("role") String role, @RequestBody LoanRequest request) {
        if (!"CUSTOMER".equals(role)) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "You do not have permission to access this feature"));
        }
        try {
            String message = loanService.applyLoan(email, request);
            return ResponseEntity.ok().body(java.util.Map.of("message", message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/add-funds")
    public ResponseEntity<?> addFunds(@RequestAttribute("email") String email, @RequestAttribute("role") String role, @RequestBody com.sbbank.bankmanagement.dto.AddFundsRequest request) {
        if (!"CUSTOMER".equals(role)) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "You do not have permission to access this feature"));
        }
        try {
            String message = userService.addFunds(email, request.getAmount());
            return ResponseEntity.ok().body(java.util.Map.of("message", message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/loans")
    public ResponseEntity<?> getLoans(@RequestAttribute("email") String email, @RequestAttribute("role") String role) {
        if (!"CUSTOMER".equals(role)) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "You do not have permission to access this feature"));
        }
        try {
            User user = userService.getUserByEmail(email);
            List<Loan> loans = loanService.getLoansByUser(user.getId());
            return ResponseEntity.ok().body(loans);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }
}
