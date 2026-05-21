package com.example.springcommerce;

import com.example.springcommerce.entity.Role;
import com.example.springcommerce.entity.User;
import com.example.springcommerce.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminSeeder {

    @Bean
    public CommandLineRunner seedAdmin(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepo.existsByEmail("admin@shop.com")) {
                User admin = User.builder()
                        .name("Admin")
                        .email("admin@shop.com")
                        .password(passwordEncoder.encode("admin123"))
                        .role(Role.ADMIN)
                        .build();
                userRepo.save(admin);
            }
        };
    }
}