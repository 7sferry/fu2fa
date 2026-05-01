package com.example.fu2fa.command;

public record VerifyTotpRequest(String username, String code) {
}
