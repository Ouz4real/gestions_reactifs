package com.uasz.reactifs_management.controller;

import com.uasz.reactifs_management.dto.NouveauPasswordRequest;
import com.uasz.reactifs_management.dto.ResetPasswordRequest;
import com.uasz.reactifs_management.service.PasswordResetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth/password")
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetService service;

    /** Étape 1 — Demander le lien de reset (public) */
    @PostMapping("/demander-reset")
    public ResponseEntity<Map<String, String>> demanderReset(
            @Valid @RequestBody ResetPasswordRequest req) {
        service.demanderReset(req.email());
        // Toujours retourner le même message (anti-énumération)
        return ResponseEntity.ok(Map.of("message",
            "Si un compte existe avec cet email, vous recevrez un lien de réinitialisation."));
    }

    /** Vérifier si le token est encore valide (public) */
    @GetMapping("/verifier-token")
    public ResponseEntity<Map<String, Boolean>> verifierToken(@RequestParam String token) {
        return ResponseEntity.ok(Map.of("valide", service.tokenEstValide(token)));
    }

    /** Étape 2 — Définir le nouveau mot de passe (public) */
    @PostMapping("/confirmer-reset")
    public ResponseEntity<Map<String, String>> confirmerReset(
            @Valid @RequestBody NouveauPasswordRequest req) {
        service.confirmerReset(req.token(), req.nouveauMotDePasse());
        return ResponseEntity.ok(Map.of("message", "Mot de passe réinitialisé avec succès."));
    }
}
