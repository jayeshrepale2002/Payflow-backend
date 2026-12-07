package com.payflow.user.config;

import com.payflow.user.entity.Role;
import com.payflow.user.entity.User;
import com.payflow.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DemoDataSeeder {

    @Bean
    @ConditionalOnProperty(name = "app.seed-demo-users", havingValue = "true")
    CommandLineRunner seedUsers(UserRepository users, PasswordEncoder encoder) {
        return args -> {
            createIfMissing(users, encoder, "Demo User", "user@payflow.com", "user123", Role.USER);
            createIfMissing(users, encoder, "Admin", "admin@payflow.com", "admin123", Role.ADMIN);
        };
    }

    private static void createIfMissing(UserRepository users, PasswordEncoder encoder,
                                        String name, String email, String password, Role role) {
        if (!users.existsByEmail(email)) {
            users.save(new User(name, email, encoder.encode(password), role));
        }
    }
}