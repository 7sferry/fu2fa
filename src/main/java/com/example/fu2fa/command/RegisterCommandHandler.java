package com.example.fu2fa.command;

public interface RegisterCommandHandler {
    RegisterResponse handle(RegisterRequest request);
}
