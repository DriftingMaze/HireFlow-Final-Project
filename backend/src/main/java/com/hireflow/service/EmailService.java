package com.hireflow.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${email.from}")
    private String fromAddress;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public boolean sendPasswordResetEmail(String toEmail, String resetLink) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromAddress, "HireFlow");
            helper.setTo(toEmail);
            helper.setSubject("Reset Your HireFlow Password");

            String html = "<div style='font-family:sans-serif;max-width:600px;margin:0 auto'>"
                    + "<h2 style='color:#0d6efd'>HireFlow Password Reset</h2>"
                    + "<p>You requested a password reset. Click the link below:</p>"
                    + "<a href='" + resetLink + "' style='background:#0d6efd;color:white;padding:12px 24px;text-decoration:none;border-radius:6px;display:inline-block;margin:16px 0'>"
                    + "Reset Password</a>"
                    + "<p style='color:#666'>This link expires in 1 hour. If you didn't request this, ignore this email.</p>"
                    + "</div>";

            helper.setText(html, true);
            mailSender.send(message);
            return true;
        } catch (Exception e) {
            log.error("Failed to send password reset email to {}", toEmail, e);
            return false;
        }
    }

    public boolean sendContactMessage(String fromName, String fromEmail, String subject, String messageText) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

            helper.setFrom(fromAddress, "HireFlow Contact Form");
            helper.setTo(fromAddress);
            helper.setReplyTo(fromEmail, fromName);
            helper.setSubject("[HireFlow Contact] " + subject);

            String html = "<div style='font-family:sans-serif;max-width:600px;margin:0 auto'>"
                    + "<h2 style='color:#0d6efd'>New Contact Form Submission</h2>"
                    + "<p><strong>From:</strong> " + HtmlUtils.htmlEscape(fromName) + " (" + HtmlUtils.htmlEscape(fromEmail) + ")</p>"
                    + "<p><strong>Subject:</strong> " + HtmlUtils.htmlEscape(subject) + "</p>"
                    + "<hr />"
                    + "<p style='white-space:pre-wrap'>" + HtmlUtils.htmlEscape(messageText) + "</p>"
                    + "</div>";

            helper.setText(html, true);
            mailSender.send(mimeMessage);
            return true;
        } catch (Exception e) {
            log.error("Failed to send contact form email from {}", fromEmail, e);
            return false;
        }
    }
}
