package com.uasz.reactifs_management.dto;

import com.uasz.reactifs_management.entity.Role;
import com.uasz.reactifs_management.entity.StatutDemandeCompte;

import java.time.LocalDateTime;

public record DemandeCompteResponse(
        Long id,
        String nom,
        String prenom,
        String email,
        Role roledemande,
        String motif,
        StatutDemandeCompte statut,
        String commentaireRejet,
        LocalDateTime dateCreation
) {}
