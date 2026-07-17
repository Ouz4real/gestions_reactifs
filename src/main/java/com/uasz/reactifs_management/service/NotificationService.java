package com.uasz.reactifs_management.service;

import com.uasz.reactifs_management.dto.NotificationResponse;
import com.uasz.reactifs_management.entity.*;
import com.uasz.reactifs_management.repository.NotificationRepository;
import com.uasz.reactifs_management.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notifRepo;
    private final UtilisateurRepository utilisateurRepo;

    // ── Créer une notification pour un utilisateur précis ──
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void creer(Utilisateur destinataire, String message,
                      String lien, TypeNotification type) {
        Notification n = Notification.builder()
                .utilisateur(destinataire)
                .message(message)
                .lien(lien)
                .type(type)
                .dateCreation(LocalDateTime.now())
                .build();
        notifRepo.save(n);
        log.debug("Notification créée pour {} : {}", destinataire.getEmail(), message);
    }

    // ── Créer une notification pour tous les utilisateurs d'un rôle ──
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void creerPourRole(Role role, String message,
                               String lien, TypeNotification type) {
        utilisateurRepo.findAll().stream()
            .filter(u -> u.isActif() && u.getRole() == role)
            .forEach(u -> {
                Notification n = Notification.builder()
                        .utilisateur(u)
                        .message(message)
                        .lien(lien)
                        .type(type)
                        .dateCreation(LocalDateTime.now())
                        .build();
                notifRepo.save(n);
                log.debug("Notification créée pour {} [{}] : {}", u.getEmail(), role, message);
            });
    }

    // ── Créer pour plusieurs rôles ──
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void creerPourRoles(String message, String lien,
                                TypeNotification type, Role... roles) {
        for (Role role : roles) {
            utilisateurRepo.findAll().stream()
                .filter(u -> u.isActif() && u.getRole() == role)
                .forEach(u -> {
                    Notification n = Notification.builder()
                            .utilisateur(u)
                            .message(message)
                            .lien(lien)
                            .type(type)
                            .dateCreation(LocalDateTime.now())
                            .build();
                    notifRepo.save(n);
                    log.debug("Notification créée pour {} [{}] : {}", u.getEmail(), role, message);
                });
        }
    }

    // ── Lire mes notifications ──
    @Transactional(readOnly = true)
    public List<NotificationResponse> getMesNotifications(Long utilisateurId) {
        return notifRepo.findByUtilisateurIdOrderByDateCreationDesc(utilisateurId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getMesNotificationsNonLues(Long utilisateurId) {
        return notifRepo.findByUtilisateurIdAndLuFalseOrderByDateCreationDesc(utilisateurId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public long countNonLues(Long utilisateurId) {
        return notifRepo.countByUtilisateurIdAndLuFalse(utilisateurId);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void marquerLue(Long notifId) {
        notifRepo.marquerLue(notifId);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void marquerToutesLues(Long utilisateurId) {
        notifRepo.marquerToutesLues(utilisateurId);
    }

    private NotificationResponse toResponse(Notification n) {
        return new NotificationResponse(
                n.getId(), n.getMessage(), n.getLien(),
                n.getType(), n.isLu(), n.getDateCreation()
        );
    }
}
