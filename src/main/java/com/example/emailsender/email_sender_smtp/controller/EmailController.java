package com.example.emailsender.email_sender_smtp.controller;

import com.example.emailsender.email_sender_smtp.dto.EmailRequest;
import com.example.emailsender.email_sender_smtp.service.EmailService;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("api/email")
public class EmailController {

    @Autowired
    private EmailService emailService;

    // Endpoint to send simple email with JSON body
    @PostMapping("/send")
    public String sendEmail(@RequestBody EmailRequest emailRequest) {
        try {
            emailService.sendSimpleEmail(
                    emailRequest.getTo(),
                    emailRequest.getSubject(),
                    emailRequest.getBody()
            );
            return "Email Sent Successfully";
        } catch (MessagingException e) {
            return "Error sending email: " + e.getMessage();
        }
    }

    // Endpoint to send email with attachment via multipart/form-data
    @PostMapping("/send-with-attachment")
    public String sendEmailWithAttachment(
            @RequestParam String to,
            @RequestParam String subject,
            @RequestParam String body,
            @RequestParam("attachment") MultipartFile attachment) {
        try {
            emailService.sendEmailWithAttachment(to, subject, body, attachment);
            return "Email with attachment Sent Successfully";
        } catch (MessagingException | IOException e) {
            return "Error sending email with attachment: " + e.getMessage();
        }
    }

    @PostMapping("/send-welcome")
    public String sendWelcomeEmail(@RequestParam String[] to,
                                   @RequestParam(required = false) MultipartFile attachment) {
        try {
            File file = null;
            if (attachment != null && !attachment.isEmpty()) {
                file = new File(System.getProperty("java.io.tmpdir"), attachment.getOriginalFilename());
                attachment.transferTo(file);
            }

            emailService.sendHtmlEmail(to, "Welcome to Our Service!", "welcome-email.html", file);

            return "Welcome email sent successfully";
        } catch (Exception e) {
            return "Error sending welcome email: " + e.getMessage();
        }
    }

}




