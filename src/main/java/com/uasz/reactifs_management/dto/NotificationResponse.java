package com.uasz.reactifs_management.dto;

import com.uasz.reactifs_management.entity.TypeNotification;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        String message,
        String lien,
        TypeNotification type,
        boolean lu,
        LocalDateTime dateCreation
) {}
