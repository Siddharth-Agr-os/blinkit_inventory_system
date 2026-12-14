package com.example.notification_service.service;


import com.example.notification_service.dto.ItemAddNotificationRequest;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {
    private final JavaMailSender mailSender;
    private final String senderEmail;
    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
        this.senderEmail = "siddharth07agrawal@gmail.com";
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
            System.out.println("Inventory Notification is sent successfully to: " + request.recipientEmail());
        } catch (MailException ex) {
            System.err.println("Failed to send notification email: " + ex.getMessage());
        }
    }
}
