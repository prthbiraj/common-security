package com.common.security.service;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    public void sendMfaCode(String email, String code) {
        String subject = "Your MFA Verification Code";
        String body = "Your Multi-Factor Authentication (MFA) code is: " + code +
                "\n\nThis code will expire in 5 minutes.";
        sendEmail(email, subject, body);
    }

    public void sendPasswordResetLink(String email, String resetLink) {
        String subject = "Password Reset Request";
        String body = "You requested a password reset. Use the following link to reset your password:\n\n"
                + resetLink + "\n\nIf you didn’t request this, please ignore this email.";
        sendEmail(email, subject, body);
    }
}

