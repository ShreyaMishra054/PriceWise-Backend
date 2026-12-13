package com.pricewise.user.config;

import com.pricewise.common.enums.Role;
import com.pricewise.user.entity.User;
import com.pricewise.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmailIgnoreCase("admin@pricewise.in")) {
            userRepository.save(User.builder()
                    .name("PriceWise Admin")
                    .email("admin@pricewise.in")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role(Role.ADMIN)
                    .enabled(true)
                    .build());
        }
        if (!userRepository.existsByEmailIgnoreCase("priya@pricewise.in")) {
            userRepository.save(User.builder()
                    .name("Priya Sharma")
                    .email("priya@pricewise.in")
                    .password(passwordEncoder.encode("User@123"))
                    .role(Role.USER)
                    .enabled(true)
                    .build());
        }
    }
}
