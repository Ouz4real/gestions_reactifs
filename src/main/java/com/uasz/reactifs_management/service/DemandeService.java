package com.uasz.reactifs_management.service;

import com.uasz.reactifs_management.dto.ConsommationRequest;
import com.uasz.reactifs_management.dto.DemandeRequest;
import com.uasz.reactifs_management.dto.DemandeResponse;
import com.uasz.reactifs_management.entity.Demande;
import com.uasz.reactifs_management.entity.Produit;
import com.uasz.reactifs_management.entity.Role;
import com.uasz.reactifs_management.entity.StatutDemande;
import com.uasz.reactifs_management.entity.TypeNotification;
import com.uasz.reactifs_management.entity.Utilisateur;
import com.uasz.reactifs_management.repository.DemandeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DemandeService {

    private final DemandeRepository demandeRepository;
    private final ProduitService produitService;
    private final StockService stockService;
    private final EmailService emailService;
    private final NotificationService notificationService;

    @Transactional
    public DemandeResponse creer(DemandeRequest req, Utilisateur demandeur) {
        if (demandeur.getRole() != Role.ROLE_TECHNICIEN && demandeur.getRole() != Role.ROLE_ADMIN) {
            throw new IllegalStateException("Seuls les techniciens et l'admin peuvent créer une demande.");
        }
        Produit produit = produitService.findById(req.produitId());
        Demande demande = Demande.builder()
                .produit(produit)
                .quantiteDemandee(req.quantiteDemandee())
                .motif(req.motif())
                .demandeur(demandeur)
                .dateCreation(LocalDateTime.now())
                .build();
        DemandeResponse response = toResponse(demandeRepository.save(demande));

        // Notifier le Major et l'Admin qu'une nouvelle demande est en attente
        notificationService.creerPourRoles(
            "Nouvelle demande de réactif : " + produit.getNom() +
            " (" + req.quantiteDemandee() + " unité(s)) — " + demandeur.getPrenom() + " " + demandeur.getNom(),
            "/demandes/validation",
            TypeNotification.DEMANDE,
            Role.ROLE_MAJOR, Role.ROLE_ADMIN
        );
        return response;
    }

    @Transactional
    public DemandeResponse valider(Long id, boolean approuver,
                                   String commentaire, Utilisateur valideur) {
        if (valideur.getRole() != Role.ROLE_MAJOR && valideur.getRole() != Role.ROLE_ADMIN) {
            throw new IllegalStateException("Seuls les majors et admins peuvent valider une demande.");
        }
        Demande demande = findById(id);

        if (demande.getStatut() != StatutDemande.EN_ATTENTE) {
            throw new IllegalStateException("Cette demande a déjà été traitée.");
        }

        demande.setValideur(valideur);
        demande.setDateValidation(LocalDateTime.now());
        demande.setCommentaireValidation(commentaire);
        demande.setStatut(approuver ? StatutDemande.VALIDEE : StatutDemande.REJETEE);

        DemandeResponse response = toResponse(demandeRepository.save(demande));

        // ── Notification email au technicien ──
        String demandeurEmail  = demande.getDemandeur().getEmail();
        String demandeurPrenom = demande.getDemandeur().getPrenom();
        String produitNom      = demande.getProduit().getNom();
        int    quantite        = demande.getQuantiteDemandee();
        String valideurNom     = valideur.getPrenom() + " " + valideur.getNom();

        if (approuver) {
            emailService.envoyerDemandeValidee(
                demandeurEmail, demandeurPrenom, produitNom, quantite, valideurNom, commentaire);
            // Notifier le technicien : demande validée
            notificationService.creer(demande.getDemandeur(),
                "Votre demande de " + produitNom + " (" + quantite + " unité(s)) a été validée par " + valideurNom,
                "/demandes", TypeNotification.VALIDATION);
            // Notifier Magasinier + Admin : demande à distribuer
            notificationService.creerPourRoles(
                "Demande validée à distribuer : " + produitNom + " (" + quantite + " unité(s)) — " + demande.getDemandeur().getPrenom() + " " + demande.getDemandeur().getNom(),
                "/demandes/traitement", TypeNotification.DEMANDE,
                Role.ROLE_MAGASINIER, Role.ROLE_ADMIN);
        } else {
            emailService.envoyerDemandeRejetee(
                demandeurEmail, demandeurPrenom, produitNom, quantite, valideurNom, commentaire);
            // Notifier le technicien : demande rejetée
            notificationService.creer(demande.getDemandeur(),
                "Votre demande de " + produitNom + " a été rejetée" + (commentaire != null ? " : " + commentaire : ""),
                "/demandes", TypeNotification.VALIDATION);
        }

        return response;
    }

    /**
     * Le magasinier distribue le stock — déclenche la consommation FIFO
     * puis notifie le technicien par email
     */
    @Transactional
    public DemandeResponse traiter(Long id, Utilisateur magasinier) {
        if (magasinier.getRole() != Role.ROLE_MAGASINIER && magasinier.getRole() != Role.ROLE_ADMIN) {
            throw new IllegalStateException("Seuls les magasiniers et admins peuvent traiter une demande.");
        }
        Demande demande = findById(id);

        if (demande.getStatut() != StatutDemande.VALIDEE) {
            throw new IllegalStateException("La demande doit être validée avant traitement.");
        }

        stockService.consommer(
                new ConsommationRequest(
                        demande.getProduit().getId(),
                        demande.getQuantiteDemandee(),
                        "Distribution demande #" + demande.getId()
                ),
                magasinier
        );

        demande.setStatut(StatutDemande.TRAITEE);
        DemandeResponse response = toResponse(demandeRepository.save(demande));

        // ── Notification email au technicien : réactif disponible ──
        emailService.envoyerStockDistribue(
            demande.getDemandeur().getEmail(),
            demande.getDemandeur().getPrenom(),
            demande.getProduit().getNom(),
            demande.getQuantiteDemandee(),
            magasinier.getPrenom() + " " + magasinier.getNom()
        );
        // ── Notification cloche au technicien : réactif prêt ──
        notificationService.creer(demande.getDemandeur(),
            demande.getProduit().getNom() + " (" + demande.getQuantiteDemandee() + " unité(s)) est disponible — récupérez votre réactif",
            "/demandes", TypeNotification.DISTRIBUTION);

        return response;
    }

    public List<DemandeResponse> getMesDemandes(Long demandeurId) {
        return demandeRepository.findByDemandeurIdOrderByDateCreationDesc(demandeurId)
                .stream().map(this::toResponse).toList();
    }

    public List<DemandeResponse> getDemandesEnAttente() {
        return demandeRepository.findByStatutOrderByDateCreationDesc(StatutDemande.EN_ATTENTE)
                .stream().map(this::toResponse).toList();
    }

    public List<DemandeResponse> getDemandesValidees() {
        return demandeRepository.findByStatutOrderByDateCreationDesc(StatutDemande.VALIDEE)
                .stream().map(this::toResponse).toList();
    }

    private Demande findById(Long id) {
        return demandeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Demande introuvable : " + id));
    }

    private DemandeResponse toResponse(Demande d) {
        String valideurNom = d.getValideur() != null
                ? d.getValideur().getPrenom() + " " + d.getValideur().getNom() : null;
        return new DemandeResponse(
                d.getId(), d.getProduit().getId(), d.getProduit().getNom(),
                d.getQuantiteDemandee(), d.getMotif(), d.getStatut(),
                d.getDemandeur().getPrenom() + " " + d.getDemandeur().getNom(),
                valideurNom, d.getDateCreation(), d.getDateValidation(),
                d.getCommentaireValidation()
        );
    }
}
