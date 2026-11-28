package com.uasz.reactifs_management.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.Year;

@Service
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final String expediteur;
    private final String frontendUrl;

    public EmailService(org.springframework.beans.factory.ObjectProvider<JavaMailSender> mailSenderProvider,
                        @Value("${spring.mail.username:non-configure}") String expediteur,
                        @Value("${app.frontend.url:http://localhost:3000}") String frontendUrl) {
        this.mailSender = mailSenderProvider.getIfAvailable();
        this.expediteur = expediteur;
        this.frontendUrl = frontendUrl;
    }

    private boolean isConfigured() {
        return mailSender != null
               && expediteur != null
               && !expediteur.isBlank()
               && !expediteur.equals("non-configure");
    }

    private void envoyer(String to, String sujet, String html) {
        if (!isConfigured()) {
            log.warn("=== EMAIL NON ENVOYÉ (SMTP non configuré) ===");
            log.warn("À     : {}", to);
            log.warn("Sujet : {}", sujet);
            log.warn("=============================================");
            return;
        }
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setFrom("Réactifs UASZ <" + expediteur + ">");
            helper.setTo(to);
            // Encoder le sujet en UTF-8 pour éviter les caractères corrompus
            helper.setSubject(jakarta.mail.internet.MimeUtility.encodeText(sujet, "UTF-8", "B"));
            helper.setText(html, true);
            mailSender.send(msg);
            log.info("Email envoyé à {} : {}", to, sujet);
        } catch (Exception e) {
            log.error("Échec envoi email à {} : {}", to, e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────
    // 3. Réinitialisation mot de passe oublié
    // ─────────────────────────────────────────────────────────
    public void envoyerResetPassword(String email, String prenom, String lienReset) {
        envoyer(email, "Réactifs UASZ — Réinitialisation de votre mot de passe",
            htmlBase(
                "Réinitialisation du mot de passe 🔒",
                "Bonjour " + prenom + ",",
                "<p style='" + pStyle() + "'>Vous avez demandé la réinitialisation de votre mot de passe sur la plateforme <strong>Réactifs UASZ</strong>.</p>" +
                "<p style='" + pStyle() + "'>Cliquez sur le bouton ci-dessous pour choisir un nouveau mot de passe :</p>" +
                ctaBtn("Réinitialiser mon mot de passe →", lienReset) +
                warnBox("⚠️ Ce lien est valable <strong>30 minutes</strong>. Passé ce délai, vous devrez soumettre une nouvelle demande.") +
                "<p style='" + pStyle() + "'>Si vous n'êtes pas à l'origine de cette demande, ignorez simplement cet email — votre mot de passe ne sera pas modifié.</p>"
            ));
    }

    // ─────────────────────────────────────────────────────────
    // 1. Confirmation de soumission de demande de compte
    // ─────────────────────────────────────────────────────────
    public void envoyerConfirmationSoumission(String email, String prenom, String roleLabel) {
        envoyer(email, "Réactifs UASZ — Demande de compte reçue",
            htmlBase(
                "Demande reçue ✓",
                "Bonjour " + prenom + ",",
                "<p style='" + pStyle() + "'>Nous avons bien reçu votre demande d'accès à la plateforme <strong>Réactifs UASZ</strong>.</p>" +
                detailBox(new String[][]{
                    {"Rôle demandé", roleLabel},
                    {"Statut", "En attente d'examen"},
                }) +
                infoBox("🕐 Votre demande est en cours d'examen par l'administrateur. Vous recevrez un email dès qu'une décision aura été prise.") +
                "<p style='" + pStyle() + "'>Si vous n'êtes pas à l'origine de cette demande, ignorez simplement cet email.</p>"
            ));
    }

    // ─────────────────────────────────────────────────────────
    // Nouvelle demande de compte — notification Admin
    // ─────────────────────────────────────────────────────────
    public void envoyerNouvelleDemandeCompteAdmin(String adminEmail, String adminPrenom,
                                                   String demandeurPrenom, String demandeurNom,
                                                   String demandeurEmail, String roleLabel,
                                                   String motif) {
        String motifSection = (motif != null && !motif.isBlank())
            ? detailBox(new String[][]{
                {"Nom complet", demandeurPrenom + " " + demandeurNom},
                {"Email", demandeurEmail},
                {"Rôle demandé", roleLabel},
                {"Motif", motif},
              })
            : detailBox(new String[][]{
                {"Nom complet", demandeurPrenom + " " + demandeurNom},
                {"Email", demandeurEmail},
                {"Rôle demandé", roleLabel},
              });
        envoyer(adminEmail, "Réactifs UASZ — Nouvelle demande de compte à traiter",
            htmlBase(
                "Nouvelle demande de compte",
                "Bonjour " + adminPrenom + ",",
                "<p style='" + pStyle() + "'>Une nouvelle demande d'accès à la plateforme <strong>Réactifs UASZ</strong> vient d'être soumise et attend votre validation.</p>" +
                motifSection +
                infoBox("🔔 Connectez-vous à la plateforme pour approuver ou rejeter cette demande.") +
                ctaBtn("Gérer les demandes →", frontendUrl + "/demandes-compte")
            ));
    }

    // ─────────────────────────────────────────────────────────
    // 2. Compte approuvé (mot de passe temporaire)
    // ─────────────────────────────────────────────────────────
    public void envoyerCompteApprouve(String email, String prenom, String motDePasse) {
        envoyer(email, "Réactifs UASZ — Votre compte a été approuvé",
            htmlBase(
                "Compte approuvé ✓",
                "Bonjour " + prenom + ",",
                "<p style='" + pStyle() + "'>Votre demande d'accès à la plateforme <strong>Réactifs UASZ</strong> a été <strong style='color:#27ae60;'>approuvée</strong>.</p>" +
                credBox(email, motDePasse) +
                warnBox("⚠️ Ce mot de passe est temporaire. Vous devrez obligatoirement le modifier dès votre première connexion.") +
                ctaBtn("Se connecter →", frontendUrl + "/login")
            ));
    }

    // ─────────────────────────────────────────────────────────
    // 2. Compte rejeté
    // ─────────────────────────────────────────────────────────
    public void envoyerCompteRejete(String email, String prenom, String commentaire) {
        String motifSection = (commentaire != null && !commentaire.isBlank())
            ? "<div style='background:#fdecea;border-left:4px solid #e74c3c;border-radius:8px;padding:14px 18px;margin:20px 0;'>" +
              "<p style='color:#c0392b;margin:0;font-size:14px;'><strong>Motif :</strong> " + commentaire + "</p></div>"
            : "";
        envoyer(email, "Réactifs UASZ — Votre demande de compte",
            htmlBase(
                "Demande non approuvée",
                "Bonjour " + prenom + ",",
                "<p style='" + pStyle() + "'>Nous avons bien reçu votre demande d'accès à la plateforme <strong>Réactifs UASZ</strong>.</p>" +
                "<p style='" + pStyle() + "'>Après examen, votre demande n'a pas pu être <strong style='color:#e74c3c;'>approuvée</strong>.</p>" +
                motifSection +
                "<p style='" + pStyle() + "'>Pour toute question, contactez l'administrateur du laboratoire.</p>"
            ));
    }

    // ─────────────────────────────────────────────────────────
    // 4. Demande de réactif validée par le Major
    // ─────────────────────────────────────────────────────────
    public void envoyerDemandeValidee(String email, String prenom,
                                       String produitNom, int quantite, String valideurNom,
                                       String commentaire) {
        String commentSection = (commentaire != null && !commentaire.isBlank())
            ? infoBox("💬 Note du Major : " + commentaire)
            : "";
        envoyer(email, "Réactifs UASZ — Votre demande de réactif a été validée",
            htmlBase(
                "Demande validée ✓",
                "Bonjour " + prenom + ",",
                "<p style='" + pStyle() + "'>Bonne nouvelle ! Votre demande de réactif a été <strong style='color:#27ae60;'>validée</strong> par " + valideurNom + ".</p>" +
                detailBox(new String[][]{
                    {"Produit demandé", produitNom},
                    {"Quantité accordée", quantite + " unité(s)"},
                    {"Validé par", valideurNom},
                }) +
                commentSection +
                warnBox("📦 La distribution sera effectuée prochainement par le Magasinier. Vous recevrez une confirmation dès que le stock sera disponible.") +
                ctaBtn("Suivre mes demandes →", frontendUrl + "/demandes")
            ));
    }

    // ─────────────────────────────────────────────────────────
    // 5. Demande de réactif rejetée par le Major
    // ─────────────────────────────────────────────────────────
    public void envoyerDemandeRejetee(String email, String prenom,
                                       String produitNom, int quantite,
                                       String rejeteePar, String commentaire) {
        String commentSection = (commentaire != null && !commentaire.isBlank())
            ? "<div style='background:#fdecea;border-left:4px solid #e74c3c;border-radius:8px;padding:14px 18px;margin:20px 0;'>" +
              "<p style='color:#c0392b;margin:0;font-size:14px;'><strong>Motif de rejet :</strong> " + commentaire + "</p></div>"
            : "";
        envoyer(email, "Réactifs UASZ — Votre demande de réactif",
            htmlBase(
                "Demande non accordée",
                "Bonjour " + prenom + ",",
                "<p style='" + pStyle() + "'>Votre demande de réactif a été <strong style='color:#e74c3c;'>rejetée</strong> par " + rejeteePar + ".</p>" +
                detailBox(new String[][]{
                    {"Produit demandé", produitNom},
                    {"Quantité demandée", quantite + " unité(s)"},
                    {"Examiné par", rejeteePar},
                }) +
                commentSection +
                "<p style='" + pStyle() + "'>Vous pouvez soumettre une nouvelle demande ou contacter votre responsable de service.</p>" +
                ctaBtn("Mes demandes →", frontendUrl + "/demandes")
            ));
    }

    // ─────────────────────────────────────────────────────────
    // 6. Stock distribué — réactif disponible
    // ─────────────────────────────────────────────────────────
    public void envoyerStockDistribue(String email, String prenom,
                                       String produitNom, int quantite, String magasinierNom) {
        envoyer(email, "Réactifs UASZ — Votre réactif est disponible",
            htmlBase(
                "Réactif disponible 📦",
                "Bonjour " + prenom + ",",
                "<p style='" + pStyle() + "'>Votre réactif a été <strong style='color:#2563eb;'>distribué</strong> et est maintenant disponible au laboratoire.</p>" +
                detailBox(new String[][]{
                    {"Produit", produitNom},
                    {"Quantité distribuée", quantite + " unité(s)"},
                    {"Distribué par", magasinierNom},
                }) +
                infoBox("✅ Vous pouvez récupérer votre réactif auprès du Magasinier.") +
                ctaBtn("Voir mes demandes →", frontendUrl + "/demandes")
            ));
    }

    // ─────────────────────────────────────────────────────────
    // 7. Alerte stock faible (envoyé aux admins/magasiniers)
    // ─────────────────────────────────────────────────────────
    public void envoyerAlerteStockFaible(String email, String destinatairePrenom,
                                          java.util.List<String[]> produits) {
        // produits : liste de [nom, stockActuel, unite, seuilAlerte]
        StringBuilder rows = new StringBuilder();
        for (String[] p : produits) {
            rows.append("<tr>")
                .append("<td style='padding:10px 14px;border-bottom:1px solid #f0f2f5;font-size:13px;color:#1a3c5e;font-weight:600;'>").append(p[0]).append("</td>")
                .append("<td style='padding:10px 14px;border-bottom:1px solid #f0f2f5;font-size:13px;color:#e74c3c;font-weight:700;text-align:center;'>").append(p[1]).append(" ").append(p[2]).append("</td>")
                .append("<td style='padding:10px 14px;border-bottom:1px solid #f0f2f5;font-size:13px;color:#888;text-align:center;'>").append(p[3]).append("</td>")
                .append("</tr>");
        }
        String tableau = "<table width='100%' cellpadding='0' cellspacing='0' style='border-collapse:collapse;border:1px solid #e2e8f0;border-radius:10px;overflow:hidden;margin:20px 0;'>" +
            "<thead><tr style='background:#f8faff;'>" +
            "<th style='padding:10px 14px;text-align:left;font-size:12px;color:#666;border-bottom:2px solid #e2e8f0;'>Produit</th>" +
            "<th style='padding:10px 14px;text-align:center;font-size:12px;color:#666;border-bottom:2px solid #e2e8f0;'>Stock actuel</th>" +
            "<th style='padding:10px 14px;text-align:center;font-size:12px;color:#666;border-bottom:2px solid #e2e8f0;'>Seuil alerte</th>" +
            "</tr></thead><tbody>" + rows + "</tbody></table>";

        envoyer(email, "⚠️ Réactifs UASZ — Alerte stock faible",
            htmlBase(
                "⚠️ Alerte : Stock faible",
                "Bonjour " + destinatairePrenom + ",",
                "<p style='" + pStyle() + "'>" + produits.size() + " produit(s) ont un stock inférieur ou égal au seuil d'alerte défini. Une commande de réapprovisionnement est recommandée.</p>" +
                tableau +
                ctaBtn("Voir les produits →", frontendUrl + "/produits")
            ));
    }

    // ─────────────────────────────────────────────────────────
    // 8. Rapport hebdomadaire péremption (envoyé les lundis)
    // ─────────────────────────────────────────────────────────
    public void envoyerRapportPeremption(String email, String destinatairePrenom,
                                          java.util.List<String[]> lotsUrgents,
                                          java.util.List<String[]> lotsProches) {
        // lots : [produitNom, numeroLot, datePeremption, quantiteRestante, joursRestants]
        StringBuilder rowsUrgents = new StringBuilder();
        for (String[] l : lotsUrgents) {
            rowsUrgents.append("<tr>")
                .append("<td style='padding:10px 14px;border-bottom:1px solid #f0f2f5;font-size:13px;color:#1a3c5e;'>").append(l[0]).append("</td>")
                .append("<td style='padding:10px 14px;border-bottom:1px solid #f0f2f5;font-size:13px;color:#888;'>").append(l[1]).append("</td>")
                .append("<td style='padding:10px 14px;border-bottom:1px solid #f0f2f5;font-size:13px;color:#e74c3c;font-weight:700;'>").append(l[2]).append("</td>")
                .append("<td style='padding:10px 14px;border-bottom:1px solid #f0f2f5;font-size:13px;color:#e74c3c;font-weight:700;text-align:center;'>").append(l[4]).append(" j</td>")
                .append("<td style='padding:10px 14px;border-bottom:1px solid #f0f2f5;font-size:13px;text-align:center;'>").append(l[3]).append("</td>")
                .append("</tr>");
        }

        StringBuilder rowsProches = new StringBuilder();
        for (String[] l : lotsProches) {
            rowsProches.append("<tr>")
                .append("<td style='padding:10px 14px;border-bottom:1px solid #f0f2f5;font-size:13px;color:#1a3c5e;'>").append(l[0]).append("</td>")
                .append("<td style='padding:10px 14px;border-bottom:1px solid #f0f2f5;font-size:13px;color:#888;'>").append(l[1]).append("</td>")
                .append("<td style='padding:10px 14px;border-bottom:1px solid #f0f2f5;font-size:13px;color:#e67e22;font-weight:600;'>").append(l[2]).append("</td>")
                .append("<td style='padding:10px 14px;border-bottom:1px solid #f0f2f5;font-size:13px;color:#e67e22;font-weight:600;text-align:center;'>").append(l[4]).append(" j</td>")
                .append("<td style='padding:10px 14px;border-bottom:1px solid #f0f2f5;font-size:13px;text-align:center;'>").append(l[3]).append("</td>")
                .append("</tr>");
        }

        String enTeteTableau = "<thead><tr style='background:#f8faff;'>" +
            "<th style='padding:10px 14px;text-align:left;font-size:12px;color:#666;border-bottom:2px solid #e2e8f0;'>Produit</th>" +
            "<th style='padding:10px 14px;text-align:left;font-size:12px;color:#666;border-bottom:2px solid #e2e8f0;'>N° Lot</th>" +
            "<th style='padding:10px 14px;text-align:left;font-size:12px;color:#666;border-bottom:2px solid #e2e8f0;'>Date péremption</th>" +
            "<th style='padding:10px 14px;text-align:center;font-size:12px;color:#666;border-bottom:2px solid #e2e8f0;'>Jours restants</th>" +
            "<th style='padding:10px 14px;text-align:center;font-size:12px;color:#666;border-bottom:2px solid #e2e8f0;'>Qté restante</th>" +
            "</tr></thead>";

        String sectionUrgents = lotsUrgents.isEmpty() ? "" :
            "<p style='color:#e74c3c;font-weight:700;margin:20px 0 8px;font-size:14px;'>🔴 Lots urgents (≤ 30 jours) — " + lotsUrgents.size() + " lot(s)</p>" +
            "<table width='100%' cellpadding='0' cellspacing='0' style='border-collapse:collapse;border:1px solid #fbd5d5;border-radius:10px;overflow:hidden;'>" +
            enTeteTableau + "<tbody>" + rowsUrgents + "</tbody></table>";

        String sectionProches = lotsProches.isEmpty() ? "" :
            "<p style='color:#e67e22;font-weight:700;margin:24px 0 8px;font-size:14px;'>🟠 Lots proches de la péremption (31–60 jours) — " + lotsProches.size() + " lot(s)</p>" +
            "<table width='100%' cellpadding='0' cellspacing='0' style='border-collapse:collapse;border:1px solid #fde8c8;border-radius:10px;overflow:hidden;'>" +
            enTeteTableau + "<tbody>" + rowsProches + "</tbody></table>";

        int total = lotsUrgents.size() + lotsProches.size();
        envoyer(email, "📅 Réactifs UASZ — Rapport hebdomadaire péremption",
            htmlBase(
                "📅 Rapport hebdomadaire — Péremption",
                "Bonjour " + destinatairePrenom + ",",
                "<p style='" + pStyle() + "'>Voici le rapport hebdomadaire des lots dont la date de péremption approche. <strong>" + total + " lot(s)</strong> nécessitent votre attention.</p>" +
                sectionUrgents +
                sectionProches +
                (total == 0 ? infoBox("✅ Aucun lot n'expire dans les 60 prochains jours.") : "") +
                warnBox("💡 Priorisez la consommation des lots urgents pour éviter les pertes. Contactez le service concerné si nécessaire.") +
                ctaBtn("Voir tous les lots périmants →", frontendUrl + "/lots/peremption-proche")
            ));
    }

    // ─────────────────────────────────────────────────────────
    // Composants HTML réutilisables
    // ─────────────────────────────────────────────────────────

    private String htmlBase(String titre, String salutation, String contenu) {
        int annee = Year.now().getValue();
        return "<!DOCTYPE html><html lang='fr'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1'></head>" +
            "<body style='margin:0;padding:0;background:#f0f4f8;font-family:Arial,Helvetica,sans-serif;'>" +
            "<table width='100%' cellpadding='0' cellspacing='0'><tr><td align='center' style='padding:40px 16px;'>" +
            "<table width='600' cellpadding='0' cellspacing='0' style='background:#ffffff;border-radius:16px;overflow:hidden;box-shadow:0 4px 24px rgba(0,0,0,0.08);'>" +
            // Header
            "<tr><td style='background:linear-gradient(135deg,#1d4ed8 0%,#1e3a8a 100%);padding:32px 40px;text-align:center;'>" +
            "<h1 style='color:#fff;margin:0 0 4px;font-size:20px;font-weight:700;'>🧪 Réactifs UASZ</h1>" +
            "<p style='color:rgba(255,255,255,0.75);margin:0;font-size:12px;'>Laboratoire UFR des Sciences de la Santé</p>" +
            "</td></tr>" +
            // Title band
            "<tr><td style='background:#f8faff;padding:20px 40px;border-bottom:1px solid #e8ecf0;'>" +
            "<h2 style='color:#1a3c5e;margin:0;font-size:18px;font-weight:700;'>" + titre + "</h2>" +
            "</td></tr>" +
            // Body
            "<tr><td style='padding:32px 40px;'>" +
            "<p style='color:#1a3c5e;font-size:15px;font-weight:600;margin:0 0 16px;'>" + salutation + "</p>" +
            contenu +
            "<p style='color:#aaa;font-size:11px;text-align:center;margin-top:28px;border-top:1px solid #f0f2f5;padding-top:16px;'>Cet email a été envoyé automatiquement — merci de ne pas y répondre directement.</p>" +
            "</td></tr>" +
            // Footer
            "<tr><td style='background:#f5f7fa;padding:18px 40px;text-align:center;border-top:1px solid #e8ecf0;'>" +
            "<p style='color:#aaa;font-size:11px;margin:0;'>© " + annee + " Réactifs UASZ — UFR des Sciences de la Santé — Université Assane Seck de Ziguinchor</p>" +
            "</td></tr>" +
            "</table></td></tr></table></body></html>";
    }

    private String pStyle() {
        return "color:#555;font-size:14px;line-height:1.7;margin:0 0 14px;";
    }

    private String credBox(String email, String motDePasse) {
        return "<div style='background:#f0f4ff;border:1px solid #c7d8ff;border-radius:10px;padding:20px 24px;margin:20px 0;'>" +
            "<p style='color:#1a3c5e;font-size:12px;font-weight:700;text-transform:uppercase;letter-spacing:1px;margin:0 0 14px;'>🔑 Vos identifiants</p>" +
            "<table cellpadding='0' cellspacing='0'>" +
            "<tr><td style='color:#888;font-size:13px;padding:5px 0;width:160px;'>Email</td>" +
            "<td style='color:#1a3c5e;font-size:13px;font-weight:600;'>" + email + "</td></tr>" +
            "<tr><td style='color:#888;font-size:13px;padding:5px 0;'>Mot de passe temporaire</td>" +
            "<td style='color:#2563eb;font-size:16px;font-weight:700;letter-spacing:3px;font-family:monospace;'>" + motDePasse + "</td></tr>" +
            "</table></div>";
    }

    private String detailBox(String[][] rows) {
        StringBuilder sb = new StringBuilder("<div style='background:#f8faff;border:1px solid #e2e8f0;border-radius:10px;padding:20px 24px;margin:20px 0;'>");
        for (String[] row : rows) {
            sb.append("<div style='display:flex;justify-content:space-between;padding:8px 0;border-bottom:1px solid #f0f2f5;'>")
              .append("<span style='color:#888;font-size:13px;'>").append(row[0]).append("</span>")
              .append("<span style='color:#1a3c5e;font-size:13px;font-weight:600;'>").append(row[1]).append("</span>")
              .append("</div>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    private String warnBox(String message) {
        return "<div style='background:#fef3e2;border-left:4px solid #e67e22;border-radius:8px;padding:14px 18px;margin:20px 0;'>" +
            "<p style='color:#9a5600;margin:0;font-size:13px;line-height:1.6;'>" + message + "</p></div>";
    }

    private String infoBox(String message) {
        return "<div style='background:#e8f4fd;border-left:4px solid #2563eb;border-radius:8px;padding:14px 18px;margin:20px 0;'>" +
            "<p style='color:#1a3c5e;margin:0;font-size:13px;line-height:1.6;'>" + message + "</p></div>";
    }

    private String ctaBtn(String texte, String url) {
        return "<div style='text-align:center;margin:28px 0 8px;'>" +
            "<a href='" + url + "' style='display:inline-block;background:linear-gradient(135deg,#2563eb,#1e40af);color:#fff;text-decoration:none;" +
            "padding:14px 36px;border-radius:10px;font-size:14px;font-weight:700;letter-spacing:0.3px;'>" + texte + "</a></div>";
    }
}
