package com.uasz.reactifs_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangerMotDePasseRequest(
        @NotBlank String ancienMotDePasse,
        @NotBlank @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
        String nouveauMotDePasse
) {}
