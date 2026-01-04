package com.example.authentication.service;

public interface EmailService {
    void sendVerificationCode(String toEmail, String code);
}