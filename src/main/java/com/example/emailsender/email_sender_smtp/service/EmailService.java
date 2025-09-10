package com.example.emailsender.email_sender_smtp.service;



import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender javaMailSender;
    public String loadTemplate(String templateName) throws IOException {
        ClassPathResource resource = new ClassPathResource("templates/" + templateName);
        byte[] bytes = Files.readAllBytes(resource.getFile().toPath());
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public void sendSimpleEmail(String to, String subject, String body) throws MessagingException {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body, false);
        javaMailSender.send(message);
    }


    public void sendEmailWithAttachment(String to, String subject, String body, MultipartFile attachment)
            throws MessagingException, IOException {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body, false);
        if (attachment != null && !attachment.isEmpty()) {
            helper.addAttachment(attachment.getOriginalFilename(), attachment);
        }
        javaMailSender.send(message);
    }
    public void sendHtmlEmail(String[] to, String subject, String templateName, File attachmentFile)
            throws MessagingException, IOException {

        // Load HTML template
        String htmlContent = loadTemplate(templateName);

        MimeMessage message = javaMailSender.createMimeMessage();

        // 'true' enables multipart (needed for both inline images & attachments)
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        // Basic details
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true); // true = HTML content

        // Inline logo (used in template as <img src="cid:logoImage">)
        File logoFile = new File("src/main/resources/static/images/logo.png");
        if (logoFile.exists()) {
            helper.addInline("logoImage", logoFile);
        }

        //  Optional attachment
        if (attachmentFile != null && attachmentFile.exists()) {
            helper.addAttachment(attachmentFile.getName(), attachmentFile);
        }

        // Send mail
        javaMailSender.send(message);
    }


}
