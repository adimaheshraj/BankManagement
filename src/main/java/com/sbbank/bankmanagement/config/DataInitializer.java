package com.sbbank.bankmanagement.config;

import com.sbbank.bankmanagement.model.Admin;
import com.sbbank.bankmanagement.repository.AdminRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner init(AdminRepository adminRepository) {
        return args -> {
            if (adminRepository.findByEmail("admin@sbbank.com").isEmpty()) {
                Admin admin = new Admin();
                admin.setEmail("admin@sbbank.com");
                admin.setPassword(BCrypt.hashpw("admin123", BCrypt.gensalt()));
                adminRepository.save(admin);
                System.out.println("Created default admin: admin@sbbank.com / admin123");
            }
        };
    }
}
