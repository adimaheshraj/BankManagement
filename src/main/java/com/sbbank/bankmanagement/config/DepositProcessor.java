package com.sbbank.bankmanagement.config;

import com.sbbank.bankmanagement.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DepositProcessor {

    @Autowired
    private AdminService adminService;

    // Run every minute to process matured deposits (safe for demo)
    @Scheduled(fixedDelayString = "PT60S")
    public void process() {
        try {
            adminService.processMaturedDeposits();
        } catch (Exception e) {
            System.err.println("Error processing matured deposits: " + e.getMessage());
        }
    }
}
