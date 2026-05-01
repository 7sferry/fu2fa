package com.example.fu2fa.handler;

import com.example.fu2fa.command.VerifyTotpCommandHandler;
import com.example.fu2fa.command.VerifyTotpRequest;
import com.example.fu2fa.model.User;
import com.example.fu2fa.repository.UserRepository;
import dev.samstevens.totp.code.CodeVerifier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VerifyTotpHandler implements VerifyTotpCommandHandler {

    private final UserRepository userRepository;
    private final CodeVerifier codeVerifier;

    @Override
    public void handle(VerifyTotpRequest req) {
        User user = userRepository.findByUsername(req.username())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.isTotpEnabled()) {
            throw new IllegalArgumentException("2FA is already enabled");
        }

        if (!codeVerifier.isValidCode(user.getTotpSecret(), req.code())) {
            throw new IllegalArgumentException("Invalid TOTP code");
        }

        user.setTotpEnabled(true);
        user.setStatus(User.Status.ACTIVE);
        userRepository.save(user);
    }
}
