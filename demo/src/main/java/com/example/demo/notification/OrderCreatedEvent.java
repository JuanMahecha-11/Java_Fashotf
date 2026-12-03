package com.example.demo.notification;

public record OrderCreatedEvent(Long orderId, String customerName) {
}
