package com.petmily.domain.notification.event;

public record NotificationEvent(Long receiverId, NotificationType type, String title, String message) {}
