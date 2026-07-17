package com.uasz.reactifs_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NouveauPasswordRequest(
        @NotBlank String token,
        @NotBlank @Size(min = 6) String nouveauMotDePasse
) {}
