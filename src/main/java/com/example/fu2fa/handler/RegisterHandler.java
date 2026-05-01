package com.example.fu2fa.handler;

import com.example.fu2fa.command.RegisterCommandHandler;
import com.example.fu2fa.command.RegisterRequest;
import com.example.fu2fa.command.RegisterResponse;
import com.example.fu2fa.model.User;
import com.example.fu2fa.repository.UserRepository;
import dev.samstevens.totp.secret.SecretGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegisterHandler implements RegisterCommandHandler {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecretGenerator secretGenerator;

    @Override
    @Transactional
    public RegisterResponse handle(RegisterRequest req) {
        if (userRepository.existsByUsernameAndStatus(req.username(), User.Status.ACTIVE)) {
            throw new IllegalArgumentException("Username already taken");
        }
        if (userRepository.existsByEmailAndStatus(req.email(), User.Status.ACTIVE)) {
            throw new IllegalArgumentException("Email already taken");
        }

        userRepository.deleteByUsernameAndStatus(req.username(), User.Status.INACTIVE);
        userRepository.deleteByEmailAndStatus(req.email(), User.Status.INACTIVE);

        String totpSecret = secretGenerator.generate();

        User user = new User();
        user.setUsername(req.username());
        user.setEmail(req.email());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setTotpSecret(totpSecret);
        user.setTotpEnabled(false);
        user.setStatus(User.Status.INACTIVE);
        userRepository.save(user);

        String qrCodeUri = String.format(
                "otpauth://totp/fu2fa:%s?secret=%s&issuer=fu2fa&algorithm=SHA1&digits=6&period=30",
                req.username(), totpSecret
        );

        return new RegisterResponse(totpSecret, qrCodeUri);
    }
}
