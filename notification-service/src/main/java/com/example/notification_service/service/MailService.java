package com.example.notification_service.service;


import com.example.notification_service.dto.ItemAddNotificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {
    private static final Logger log = LoggerFactory.getLogger(MailService.class);
    private final JavaMailSender mailSender;
    private final String senderEmail;
    public MailService(JavaMailSender mailSender, @Value("${spring.mail.username}") String senderEmail) {
        this.mailSender = mailSender;
        this.senderEmail = senderEmail;
    }

    private String buildEmailBody(ItemAddNotificationRequest request) {
        return "A new item has been added to your inventory: " + request.name() + " Category: " + request.category() + " Quantity:  " + request.stockQuantity() + " Price: " + request.price();
    }

    public void SendItemNotification(ItemAddNotificationRequest request) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(request.recipientEmail());
        message.setSubject("New item added to the inventory");
        message.setText(buildEmailBody(request));

        try {
            mailSender.send(message);
            log.info("Inventory notification email sent to {}", request.recipientEmail());
        } catch (MailException ex) {
            log.error("Failed to send notification email to {}: {}", request.recipientEmail(), ex.getMessage());
        }
    }
}
