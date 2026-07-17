package com.uasz.reactifs_management.controller;

import com.uasz.reactifs_management.dto.NotificationResponse;
import com.uasz.reactifs_management.entity.Utilisateur;
import com.uasz.reactifs_management.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getMesNotifications(
            @AuthenticationPrincipal Utilisateur user) {
        return ResponseEntity.ok(notificationService.getMesNotifications(user.getId()));
    }

    @GetMapping("/non-lues")
    public ResponseEntity<List<NotificationResponse>> getNonLues(
            @AuthenticationPrincipal Utilisateur user) {
        return ResponseEntity.ok(notificationService.getMesNotificationsNonLues(user.getId()));
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> countNonLues(
            @AuthenticationPrincipal Utilisateur user) {
        return ResponseEntity.ok(Map.of("count", notificationService.countNonLues(user.getId())));
    }

    @PutMapping("/{id}/lire")
    public ResponseEntity<Void> marquerLue(@PathVariable Long id,
                                            @AuthenticationPrincipal Utilisateur user) {
        notificationService.marquerLue(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/tout-lire")
    public ResponseEntity<Void> marquerToutesLues(
            @AuthenticationPrincipal Utilisateur user) {
        notificationService.marquerToutesLues(user.getId());
        return ResponseEntity.ok().build();
    }
}
