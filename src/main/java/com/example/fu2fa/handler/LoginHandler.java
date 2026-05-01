package com.example.fu2fa.handler;

import com.example.fu2fa.command.LoginCommandHandler;
import com.example.fu2fa.command.LoginRequest;
import com.example.fu2fa.model.AuthToken;
import com.example.fu2fa.model.User;
import com.example.fu2fa.repository.AuthTokenRepository;
import com.example.fu2fa.repository.UserRepository;
import dev.samstevens.totp.code.CodeVerifier;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoginHandler implements LoginCommandHandler {

    private final UserRepository userRepository;
    private final AuthTokenRepository authTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final CodeVerifier codeVerifier;

    @Override
    public String handle(LoginRequest req) {
        User user = userRepository.findByUsername(req.username())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (user.getStatus() != User.Status.ACTIVE) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        if (req.totpCode() == null || req.totpCode().isBlank()) {
            throw new IllegalArgumentException("TOTP code is required");
        }

        if (!codeVerifier.isValidCode(user.getTotpSecret(), req.totpCode())) {
            throw new IllegalArgumentException("Invalid TOTP code");
        }

        String tokenValue = UUID.randomUUID().toString();
        AuthToken token = new AuthToken();
        token.setToken(tokenValue);
        token.setUser(user);
        token.setExpiresAt(Instant.now().plus(1, ChronoUnit.DAYS));
        authTokenRepository.save(token);

        return tokenValue;
    }
}
