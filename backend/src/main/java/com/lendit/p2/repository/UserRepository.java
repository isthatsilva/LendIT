package com.lendit.p2.repository;

import com.lendit.p2.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByCardId(String cardId);
    Optional<User> findByEmail(String email);
    boolean existsByCardId(String cardId);
    boolean existsByEmail(String email);
}
