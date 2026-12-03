package com.ipn.mx.email.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.IOException;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Construye un MimeMessage multipart y envía un correo electrónico con archivo adjunto obligatorio.
     */
    public String sendEmailWithAttachment(String to, String subject, String body, MultipartFile attachment)
            throws MessagingException, IOException {

        if (attachment == null || attachment.isEmpty()) {
            throw new IllegalArgumentException("El archivo adjunto es obligatorio y no puede estar vacío.");
        }

        String originalFilename = Objects.requireNonNullElse(attachment.getOriginalFilename(), "adjunto");

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body, false);
        helper.addAttachment(originalFilename, new ByteArrayResource(attachment.getBytes()));

        mailSender.send(mimeMessage);
        return originalFilename;
    }
}
