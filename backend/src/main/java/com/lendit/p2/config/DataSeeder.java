package com.lendit.p2.config;

import com.lendit.p2.model.User;
import com.lendit.p2.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedUsers(UserRepository userRepository) {
        return args -> {
            BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
            seed(userRepository, enc, "2024001", "Test Student",
                    "student@test.com", "password123", User.Role.STUDENT);
            seed(userRepository, enc, "2024002", "Test Staff",
                    "staff@test.com", "password123", User.Role.STAFF);
        };
    }

    private void seed(UserRepository repo, BCryptPasswordEncoder enc,
                      String cardId, String name, String email, String password, User.Role role) {
        if (!repo.existsByCardId(cardId)) {
            repo.save(new User(cardId, name, email, enc.encode(password), role));
            System.out.println("Seeded library card: " + cardId + " (" + name + ", " + role + ")");
        }
    }
}
