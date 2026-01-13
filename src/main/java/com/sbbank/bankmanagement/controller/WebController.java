package com.sbbank.bankmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    @GetMapping("/")
    public String index() { return "index"; }

    @GetMapping("/register")
    public String register() { return "user-register"; }

    @GetMapping("/login/user")
    public String userLogin() { return "user-login"; }

    @GetMapping("/login/admin")
    public String adminLogin() { return "admin-login"; }

    @GetMapping("/dashboard")
    public String userDashboard() { return "user-dashboard"; }

    @GetMapping("/transfer")
    public String transfer() { return "transfer"; }

    @GetMapping("/deposits")
    public String deposits() { return "deposits"; }

    @GetMapping("/loans")
    public String loans() { return "loans"; }

    @GetMapping("/admin/dashboard")
    public String adminDashboard() { return "admin-dashboard"; }

    @GetMapping("/admin/users")
    public String adminUsers() { return "admin-users"; }

    @GetMapping("/admin/transactions")
    public String adminTransactions() { return "admin-transactions"; }

    @GetMapping("/admin/deposits")
    public String adminDeposits() { return "admin-deposits"; }

    @GetMapping("/admin/loans")
    public String adminLoans() { return "admin-loans"; }

    @GetMapping("/logout")
    public String logout() { return "redirect:/"; }
}
