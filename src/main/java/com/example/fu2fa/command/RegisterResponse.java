package com.example.fu2fa.command;

public record RegisterResponse(String totpSecret, String qrCodeUri) {
}
