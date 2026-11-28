package com.uasz.reactifs_management.service;

import com.uasz.reactifs_management.entity.TokenReset;
import com.uasz.reactifs_management.entity.Utilisateur;
import com.uasz.reactifs_management.repository.TokenResetRepository;
import com.uasz.reactifs_management.repository.UtilisateurRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
@Transactional
public class PasswordResetService {

    private final UtilisateurRepository utilisateurRepository;
    private final TokenResetRepository tokenResetRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final String frontendUrl;

    public PasswordResetService(UtilisateurRepository utilisateurRepository,
                                 TokenResetRepository tokenResetRepository,
                                 PasswordEncoder passwordEncoder,
                                 EmailService emailService,
                                 @Value("${app.frontend.url:http://localhost:3000}") String frontendUrl) {
        this.utilisateurRepository = utilisateurRepository;
        this.tokenResetRepository = tokenResetRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.frontendUrl = frontendUrl;
    }

    /**
     * Étape 1 — L'utilisateur saisit son email.
     * On génère un token, on l'envoie par email.
     * On ne révèle PAS si l'email existe ou non (sécurité anti-énumération).
     */
    public void demanderReset(String email) {
        utilisateurRepository.findByEmail(email).ifPresent(user -> {
            // Supprimer les anciens tokens de cet utilisateur
            tokenResetRepository.deleteByUtilisateurId(user.getId());

            // Générer un token unique
            String token = UUID.randomUUID().toString();

            TokenReset tr = TokenReset.builder()
                    .token(token)
                    .utilisateur(user)
                    .expiration(LocalDateTime.now().plusMinutes(30))
                    .build();
            tokenResetRepository.save(tr);

            String lien = frontendUrl + "/reset-password?token=" + token;
            emailService.envoyerResetPassword(user.getEmail(), user.getPrenom(), lien);
            log.info("Token reset envoyé à {}", email);
        });
        // Si l'email n'existe pas → on ne fait rien mais on renvoie OK (anti-énumération)
    }

    /**
     * Étape 2 — L'utilisateur clique le lien, saisit le nouveau mot de passe.
     */
    public void confirmerReset(String token, String nouveauMotDePasse) {
        TokenReset tr = tokenResetRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Lien de réinitialisation invalide ou expiré."));

        if (tr.isUtilise()) {
            throw new IllegalStateException("Ce lien a déjà été utilisé.");
        }
        if (tr.getExpiration().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Ce lien a expiré. Veuillez soumettre une nouvelle demande.");
        }

        Utilisateur user = tr.getUtilisateur();
        user.setMotDePasse(passwordEncoder.encode(nouveauMotDePasse));
        user.setPremierConnexion(false);
        utilisateurRepository.save(user);

        tr.setUtilise(true);
        tokenResetRepository.save(tr);

        log.info("Mot de passe réinitialisé pour {}", user.getEmail());
    }

    /**
     * Vérifier si un token est valide (pour afficher le formulaire ou une erreur côté frontend)
     */
    @Transactional(readOnly = true)
    public boolean tokenEstValide(String token) {
        return tokenResetRepository.findByToken(token)
                .map(tr -> !tr.isUtilise() && tr.getExpiration().isAfter(LocalDateTime.now()))
                .orElse(false);
    }
}
