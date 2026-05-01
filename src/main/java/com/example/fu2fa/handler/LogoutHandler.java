package com.example.fu2fa.handler;

import com.example.fu2fa.command.LogoutCommandHandler;
import com.example.fu2fa.command.LogoutRequest;
import com.example.fu2fa.repository.AuthTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LogoutHandler implements LogoutCommandHandler {

    private final AuthTokenRepository authTokenRepository;

    @Override
    @Transactional
    public void handle(LogoutRequest req) {
        authTokenRepository.deleteByToken(req.token());
    }
}
