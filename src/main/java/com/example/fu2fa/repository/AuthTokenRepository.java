package com.example.fu2fa.repository;

import com.example.fu2fa.model.AuthToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AuthTokenRepository extends JpaRepository<AuthToken, Long> {
    @Query("SELECT t FROM AuthToken t JOIN FETCH t.user WHERE t.token = :token")
    Optional<AuthToken> findByTokenWithUser(String token);

    void deleteByToken(String token);
}
