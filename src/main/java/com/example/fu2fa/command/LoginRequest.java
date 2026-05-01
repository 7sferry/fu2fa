package com.example.fu2fa.command;

public record LoginRequest(String username, String password, String totpCode) {
}
