package com.uasz.reactifs_management.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Utilisateur utilisateur;

    @Column(nullable = false)
    private String message;

    // Lien de redirection au clic (ex: /demandes, /demandes/validation)
    private String lien;

    // Type pour l'icône : DEMANDE, VALIDATION, DISTRIBUTION, LOT, STOCK, COMPTE
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeNotification type;

    @Builder.Default
    private boolean lu = false;

    @Column(nullable = false)
    private LocalDateTime dateCreation;
}
