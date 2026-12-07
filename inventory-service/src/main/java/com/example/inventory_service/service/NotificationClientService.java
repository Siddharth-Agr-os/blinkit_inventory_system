package com.example.inventory_service.service;

import com.example.inventory_service.dto.ItemAddNotificationRequest;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class NotificationClientService {
    private final RestClient restClient;

    public NotificationClientService() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8082")
                .build();
    }

    public void mailSender(ItemAddNotificationRequest request) {
        restClient.post()
                .uri("/api/notifications/item-added")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}