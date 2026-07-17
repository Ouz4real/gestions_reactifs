package com.uasz.reactifs_management.service;

import com.uasz.reactifs_management.entity.Lot;
import com.uasz.reactifs_management.entity.Role;
import com.uasz.reactifs_management.entity.TypeNotification;
import com.uasz.reactifs_management.entity.Utilisateur;
import com.uasz.reactifs_management.repository.LotRepository;
import com.uasz.reactifs_management.repository.ProduitRepository;
import com.uasz.reactifs_management.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlerteSchedulerService {

    private final ProduitRepository produitRepository;
    private final LotRepository lotRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;

    /**
     * Email 7 — Alerte stock faible
     * Vérification toutes les nuits à 07h00
     * N'envoie que s'il y a des produits sous le seuil
     */
    @Scheduled(cron = "0 0 7 * * *")
    @Transactional(readOnly = true)
    public void envoyerAlertesStockFaible() {
        var produitsEnAlerte = produitRepository.findProduitsEnAlerte();
        if (produitsEnAlerte.isEmpty()) {
            log.info("[Scheduler] Aucun produit en alerte stock.");
            return;
        }

        log.info("[Scheduler] {} produit(s) en alerte stock — envoi emails", produitsEnAlerte.size());

        // Construire la liste des données pour l'email
        List<String[]> donnees = new ArrayList<>();
        for (var p : produitsEnAlerte) {
            Integer stock = lotRepository.getStockTotalByProduit(p.getId());
            donnees.add(new String[]{
                p.getNom(),
                stock != null ? String.valueOf(stock) : "0",
                p.getUnite() != null ? p.getUnite() : "unité(s)",
                String.valueOf(p.getSeuilAlerte())
            });
        }

        // Envoyer aux admins et magasiniers
        getDestinataires().forEach(u ->
            emailService.envoyerAlerteStockFaible(
                u.getEmail(),
                u.getPrenom(),
                donnees
            )
        );

        // Notifications in-app pour chaque produit en alerte
        for (var p : produitsEnAlerte) {
            Integer stock = lotRepository.getStockTotalByProduit(p.getId());
            String msg = "Stock faible : " + p.getNom() + " — " +
                         (stock != null ? stock : 0) + " " +
                         (p.getUnite() != null ? p.getUnite() : "unité(s)") +
                         " (seuil : " + p.getSeuilAlerte() + ")";
            notificationService.creerPourRoles(msg, "/produits/" + p.getId(),
                TypeNotification.STOCK, Role.ROLE_ADMIN, Role.ROLE_MAGASINIER, Role.ROLE_MAJOR);
        }
    }

    /**
     * Email 8 — Rapport hebdomadaire péremption
     * Envoyé chaque lundi à 08h00
     */
    @Scheduled(cron = "0 0 8 * * MON")
    @Transactional(readOnly = true)
    public void envoyerRapportPeremptionHebdomadaire() {
        LocalDate maintenant = LocalDate.now();
        LocalDate limite30j  = maintenant.plusDays(30);
        LocalDate limite60j  = maintenant.plusDays(60);

        List<Lot> tousLots = lotRepository.findLotsPerimantAvant(limite60j);
        if (tousLots.isEmpty()) {
            log.info("[Scheduler] Aucun lot ne périme dans les 60 prochains jours.");
            return;
        }

        log.info("[Scheduler] {} lot(s) à risque péremption — envoi rapport", tousLots.size());

        List<String[]> urgents = new ArrayList<>();
        List<String[]> proches = new ArrayList<>();

        for (Lot l : tousLots) {
            long jours = LocalDate.now().until(l.getDatePeremption()).getDays();
            String[] row = {
                l.getProduit().getNom(),
                l.getNumeroLot(),
                l.getDatePeremption().toString(),
                String.valueOf(l.getQuantiteRestante()),
                String.valueOf(jours)
            };
            if (jours <= 30) urgents.add(row);
            else proches.add(row);
        }

        // Envoyer aux admins et magasiniers
        getDestinataires().forEach(u ->
            emailService.envoyerRapportPeremption(
                u.getEmail(),
                u.getPrenom(),
                urgents,
                proches
            )
        );

        // Notifications in-app péremption urgente (≤30j)
        for (String[] row : urgents) {
            String msg = "⚠ Lot " + row[1] + " de " + row[0] + " périme dans " + row[4] + " jour(s) — " + row[3] + " unité(s) restante(s)";
            notificationService.creerPourRoles(msg, "/lots/peremption-proche",
                TypeNotification.LOT, Role.ROLE_ADMIN, Role.ROLE_MAGASINIER, Role.ROLE_MAJOR);
        }
        // Notifications in-app péremption proche (31-60j)
        for (String[] row : proches) {
            String msg = "Lot " + row[1] + " de " + row[0] + " périme dans " + row[4] + " jour(s)";
            notificationService.creerPourRoles(msg, "/lots/peremption-proche",
                TypeNotification.LOT, Role.ROLE_ADMIN, Role.ROLE_MAGASINIER, Role.ROLE_MAJOR);
        }
    }

    private Stream<Utilisateur> getDestinataires() {
        return utilisateurRepository.findAll().stream()
            .filter(u -> u.isActif() &&
                (u.getRole() == Role.ROLE_ADMIN || u.getRole() == Role.ROLE_MAGASINIER));
    }
}
