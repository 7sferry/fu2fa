package com.example.fu2fa.handler;

import com.example.fu2fa.command.ValidateTokenCommandHandler;
import com.example.fu2fa.command.ValidateTokenRequest;
import com.example.fu2fa.model.User;
import com.example.fu2fa.repository.AuthTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TokenValidationHandler implements ValidateTokenCommandHandler {

    private final AuthTokenRepository authTokenRepository;

    @Override
    public User handle(ValidateTokenRequest req) {
        return authTokenRepository.findByTokenWithUser(req.token())
                .filter(t -> t.getExpiresAt().isAfter(Instant.now()))
                .map(t -> t.getUser())
                .orElse(null);
    }
}
