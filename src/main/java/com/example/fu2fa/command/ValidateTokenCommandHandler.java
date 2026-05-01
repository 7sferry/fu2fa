package com.example.fu2fa.command;

import com.example.fu2fa.model.User;

public interface ValidateTokenCommandHandler {
    User handle(ValidateTokenRequest request);
}
