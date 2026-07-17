package com.uasz.reactifs_management.service;

import com.uasz.reactifs_management.dto.DemandeCompteRequest;
import com.uasz.reactifs_management.dto.DemandeCompteResponse;
import com.uasz.reactifs_management.entity.*;
import com.uasz.reactifs_management.entity.TypeNotification;
import com.uasz.reactifs_management.repository.DemandeCompteRepository;
import com.uasz.reactifs_management.repository.UtilisateurRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DemandeCompteService {

    private final DemandeCompteRepository demandeCompteRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final NotificationService notificationService;

    private static final String CHARS = "ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789@#$!";

    /** Génère un mot de passe temporaire lisible de 10 caractères */
    private String genererMotDePasse() {
        SecureRandom rng = new SecureRandom();
        StringBuilder sb = new StringBuilder(10);
        for (int i = 0; i < 10; i++) sb.append(CHARS.charAt(rng.nextInt(CHARS.length())));
        return sb.toString();
    }

    @Transactional
    public DemandeCompteResponse soumettre(DemandeCompteRequest req) {
        // 1. Bloquer si demande EN_ATTENTE pour cet email
        if (demandeCompteRepository.existsByEmailAndStatut(req.email(), StatutDemandeCompte.EN_ATTENTE)) {
            throw new IllegalArgumentException("Une demande avec cet email est déjà en attente de traitement.");
        }

        // 2. Bloquer si compte existe encore en BD (demande approuvée + utilisateur actif)
        if (utilisateurRepository.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Un compte actif avec cet email existe déjà.");
        }

        // Dans tous les autres cas (REJETEE ou utilisateur supprimé après approbation) → autorisé
        if (utilisateurRepository.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Un compte avec cet email existe déjà.");
        }
        DemandeCompte dc = DemandeCompte.builder()
                .nom(req.nom())
                .prenom(req.prenom())
                .email(req.email())
                .roledemande(req.roledemande())
                .motif(req.motif())
                .dateCreation(LocalDateTime.now())
                .build();
        DemandeCompteResponse response = toResponse(demandeCompteRepository.save(dc));

        // Email de confirmation au demandeur
        String roleLabel = switch (req.roledemande()) {
            case ROLE_TECHNICIEN -> "Technicien de laboratoire";
            case ROLE_MAJOR      -> "Major / Chef de service";
            case ROLE_MAGASINIER -> "Magasinier / Chef des services généraux";
            default              -> req.roledemande().name();
        };
        emailService.envoyerConfirmationSoumission(req.email(), req.prenom(), roleLabel);

        // Email + notification cloche à tous les admins actifs
        utilisateurRepository.findAll().stream()
            .filter(u -> u.isActif() && u.getRole() == Role.ROLE_ADMIN)
            .forEach(admin -> emailService.envoyerNouvelleDemandeCompteAdmin(
                admin.getEmail(), admin.getPrenom(),
                req.prenom(), req.nom(), req.email(),
                roleLabel, req.motif()));

        // Notifier l'Admin dans sa cloche
        notificationService.creerPourRole(Role.ROLE_ADMIN,
            "Nouvelle demande de compte : " + req.prenom() + " " + req.nom() + " (" + roleLabel + ")",
            "/demandes-compte", TypeNotification.COMPTE);

        return response;
    }

    public List<DemandeCompteResponse> getEnAttente() {
        return demandeCompteRepository
                .findByStatutOrderByDateCreationDesc(StatutDemandeCompte.EN_ATTENTE)
                .stream().map(this::toResponse).toList();
    }

    public List<DemandeCompteResponse> getAll() {
        return demandeCompteRepository.findAll().stream()
                .sorted((a, b) -> b.getDateCreation().compareTo(a.getDateCreation()))
                .map(this::toResponse).toList();
    }

    /**
     * Admin approuve → génère mdp temporaire, crée le compte,
     * envoie l'email, marque premierConnexion = true.
     * @param roleChoisi rôle optionnel (peut différer du rôle demandé)
     */
    @Transactional
    public DemandeCompteResponse approuver(Long id, Role roleChoisi) {
        DemandeCompte dc = findById(id);
        if (dc.getStatut() != StatutDemandeCompte.EN_ATTENTE) {
            throw new IllegalStateException("Cette demande a déjà été traitée.");
        }

        Role roleFinal = (roleChoisi != null) ? roleChoisi : dc.getRoledemande();
        String motDePasseTemp = genererMotDePasse();

        Utilisateur u = Utilisateur.builder()
                .nom(dc.getNom())
                .prenom(dc.getPrenom())
                .email(dc.getEmail())
                .motDePasse(passwordEncoder.encode(motDePasseTemp))
                .role(roleFinal)
                .premierConnexion(true)
                .build();
        utilisateurRepository.save(u);

        // Envoyer le mot de passe temporaire par email
        emailService.envoyerCompteApprouve(dc.getEmail(), dc.getPrenom(), motDePasseTemp);

        dc.setStatut(StatutDemandeCompte.APPROUVEE);
        return toResponse(demandeCompteRepository.save(dc));
    }

    @Transactional
    public DemandeCompteResponse rejeter(Long id, String commentaire) {
        DemandeCompte dc = findById(id);
        if (dc.getStatut() != StatutDemandeCompte.EN_ATTENTE) {
            throw new IllegalStateException("Cette demande a déjà été traitée.");
        }
        dc.setStatut(StatutDemandeCompte.REJETEE);
        dc.setCommentaireRejet(commentaire);

        // Notifier l'utilisateur par email
        emailService.envoyerCompteRejete(dc.getEmail(), dc.getPrenom(), commentaire);

        return toResponse(demandeCompteRepository.save(dc));
    }

    private DemandeCompte findById(Long id) {
        return demandeCompteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Demande introuvable : " + id));
    }

    private DemandeCompteResponse toResponse(DemandeCompte dc) {
        return new DemandeCompteResponse(
                dc.getId(), dc.getNom(), dc.getPrenom(), dc.getEmail(),
                dc.getRoledemande(), dc.getMotif(), dc.getStatut(),
                dc.getCommentaireRejet(), dc.getDateCreation()
        );
    }
}
