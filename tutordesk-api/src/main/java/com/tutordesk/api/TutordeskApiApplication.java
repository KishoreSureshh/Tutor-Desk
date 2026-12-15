package com.tutordesk.api;

import com.tutordesk.api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class TutordeskApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(TutordeskApiApplication.class, args);
    }

    @Bean
    CommandLineRunner syncOwnerPassword(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> userRepository.findByEmailOrPhone("admin@tutordesk.com", "9999999999")
                .ifPresent(owner -> {
                    if (!passwordEncoder.matches("Admin@123", owner.getPasswordHash())) {
                        owner.setPasswordHash(passwordEncoder.encode("Admin@123"));
                        userRepository.save(owner);
                    }
                });
    }
}