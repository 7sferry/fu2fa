package com.example.fu2fa.repository;

import com.example.fu2fa.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsernameAndStatus(String username, User.Status status);
    boolean existsByEmailAndStatus(String email, User.Status status);
    void deleteByUsernameAndStatus(String username, User.Status status);
    void deleteByEmailAndStatus(String email, User.Status status);
}
