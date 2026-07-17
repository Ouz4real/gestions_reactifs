package com.uasz.reactifs_management.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "demandes_compte")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DemandeCompte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role roledemande;

    @Column(nullable = false)
    private String motif;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private StatutDemandeCompte statut = StatutDemandeCompte.EN_ATTENTE;

    private String commentaireRejet;

    @Column(nullable = false)
    private LocalDateTime dateCreation;
}
