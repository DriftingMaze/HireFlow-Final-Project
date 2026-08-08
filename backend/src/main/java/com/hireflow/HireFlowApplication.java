package com.hireflow;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.hireflow.entities.User;
import com.hireflow.enums.UserRole;
import com.hireflow.repository.UserRepository;

@SpringBootApplication
public class HireFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(HireFlowApplication.class, args);
        System.out.println("HireFlow Application Started Successfully!");
    }

    @Bean
    CommandLineRunner seedAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            boolean adminExists = userRepository.findAll().stream()
                    .anyMatch(u -> u.getRole() == UserRole.Admin);

            if (!adminExists) {
                User admin = new User();
                admin.setFullName("Super Admin");
                admin.setEmail("admin@hireflow.com");
                admin.setPassword(passwordEncoder.encode("Admin@123"));
                admin.setPhone("9999999999");
                admin.setRole(UserRole.Admin);
                userRepository.save(admin);
                System.out.println("✅ Default admin account seeded: admin@hireflow.com / Admin@123");
            }
        };
    }
}
