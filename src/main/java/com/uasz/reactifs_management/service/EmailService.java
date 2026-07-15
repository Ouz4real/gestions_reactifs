package com.uasz.reactifs_management.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:non-configure}")
    private String expediteur;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    public EmailService(org.springframework.beans.factory.ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSender = mailSenderProvider.getIfAvailable();
    }

    private boolean isConfigured() {
        return mailSender != null
               && expediteur != null
               && !expediteur.isBlank()
               && !expediteur.equals("non-configure");
    }

    public void envoyerCompteApprouve(String email, String prenom, String motDePasse) {
        String sujet = "Réactifs UASZ — Votre compte a été approuvé";
        String html = htmlApprouve(prenom, email, motDePasse);

        if (!isConfigured()) {
            log.warn("=== EMAIL NON ENVOYÉ (SMTP non configuré) ===");
            log.warn("À        : {}", email);
            log.warn("Sujet    : {}", sujet);
            log.warn("MDP temp : {}", motDePasse);
            log.warn("=============================================");
            return;
        }

        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setFrom("Réactifs UASZ <" + expediteur + ">");
            helper.setTo(email);
            helper.setSubject(sujet);
            helper.setText(html, true); // true = HTML
            mailSender.send(msg);
            log.info("Email d'approbation envoyé à {}", email);
        } catch (MessagingException e) {
            log.error("Échec envoi email à {} : {}", email, e.getMessage());
        }
    }

    public void envoyerCompteRejete(String email, String prenom, String commentaire) {
        String sujet = "Réactifs UASZ — Votre demande de compte";
        String html = htmlRejete(prenom, commentaire);

        if (!isConfigured()) {
            log.warn("=== EMAIL NON ENVOYÉ (SMTP non configuré) ===");
            log.warn("À        : {}", email);
            log.warn("Sujet    : {}", sujet);
            log.warn("=============================================");
            return;
        }

        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setFrom("Réactifs UASZ <" + expediteur + ">");
            helper.setTo(email);
            helper.setSubject(sujet);
            helper.setText(html, true);
            mailSender.send(msg);
            log.info("Email de rejet envoyé à {}", email);
        } catch (MessagingException e) {
            log.error("Échec envoi email à {} : {}", email, e.getMessage());
        }
    }

    // ── Templates HTML ──

    private String htmlApprouve(String prenom, String email, String motDePasse) {
        return "<!DOCTYPE html><html lang='fr'><head><meta charset='UTF-8'></head><body style='margin:0;padding:0;background:#f0f4f8;font-family:Arial,sans-serif;'>" +
            "<table width='100%' cellpadding='0' cellspacing='0'><tr><td align='center' style='padding:40px 16px;'>" +
            "<table width='580' cellpadding='0' cellspacing='0' style='background:#ffffff;border-radius:12px;overflow:hidden;box-shadow:0 4px 20px rgba(0,0,0,0.08);'>" +
            // Header
            "<tr><td style='background:linear-gradient(135deg,#1d4ed8,#1e3a8a);padding:32px 40px;text-align:center;'>" +
            "<h1 style='color:#fff;margin:0;font-size:22px;'>🧪 Réactifs UASZ</h1>" +
            "<p style='color:rgba(255,255,255,0.8);margin:6px 0 0;font-size:13px;'>Laboratoire UFR des Sciences de la Santé</p>" +
            "</td></tr>" +
            // Body
            "<tr><td style='padding:40px;'>" +
            "<p style='color:#1a3c5e;font-size:16px;font-weight:bold;margin:0 0 8px;'>Bonjour " + prenom + ",</p>" +
            "<p style='color:#555;font-size:14px;line-height:1.6;margin:0 0 24px;'>Votre demande d'accès à la plateforme de gestion des réactifs a été <strong style='color:#27ae60;'>approuvée</strong>.</p>" +
            // Credentials box
            "<div style='background:#f0f4ff;border:1px solid #c7d8ff;border-radius:10px;padding:20px 24px;margin-bottom:24px;'>" +
            "<p style='color:#1a3c5e;font-size:13px;font-weight:bold;margin:0 0 12px;'>🔑 Vos identifiants de connexion</p>" +
            "<table cellpadding='0' cellspacing='0'>" +
            "<tr><td style='color:#888;font-size:13px;padding:4px 0;width:140px;'>Email</td>" +
            "<td style='color:#1a3c5e;font-size:13px;font-weight:bold;'>" + email + "</td></tr>" +
            "<tr><td style='color:#888;font-size:13px;padding:4px 0;'>Mot de passe</td>" +
            "<td style='color:#2563eb;font-size:15px;font-weight:bold;letter-spacing:2px;'>" + motDePasse + "</td></tr>" +
            "</table></div>" +
            // Warning
            "<div style='background:#fef3e2;border-left:4px solid #e67e22;border-radius:6px;padding:12px 16px;margin-bottom:24px;'>" +
            "<p style='color:#e67e22;font-size:13px;margin:0;'><strong>⚠️ Important :</strong> Ce mot de passe est temporaire. Vous devrez le modifier dès votre première connexion.</p>" +
            "</div>" +
            // CTA Button
            "<div style='text-align:center;margin-bottom:24px;'>" +
            "<a href='" + frontendUrl + "/login' style='display:inline-block;background:linear-gradient(135deg,#2563eb,#1e40af);color:#fff;text-decoration:none;padding:14px 32px;border-radius:10px;font-size:15px;font-weight:bold;'>Se connecter →</a>" +
            "</div>" +
            "<p style='color:#aaa;font-size:12px;text-align:center;margin:0;'>Si vous avez des questions, contactez l'administrateur de l'UFR.</p>" +
            "</td></tr>" +
            // Footer
            "<tr><td style='background:#f5f7fa;padding:20px 40px;text-align:center;border-top:1px solid #e8ecf0;'>" +
            "<p style='color:#aaa;font-size:12px;margin:0;'>© " + java.time.Year.now() + " Réactifs UASZ — UFR des Sciences de la Santé — Université Assane Seck de Ziguinchor</p>" +
            "</td></tr>" +
            "</table></td></tr></table></body></html>";
    }

    private String htmlRejete(String prenom, String commentaire) {
        String motifSection = (commentaire != null && !commentaire.isBlank())
            ? "<div style='background:#fdecea;border-left:4px solid #e74c3c;border-radius:6px;padding:12px 16px;margin:20px 0;'>" +
              "<p style='color:#c0392b;font-size:13px;margin:0;'><strong>Motif :</strong> " + commentaire + "</p></div>"
            : "";

        return "<!DOCTYPE html><html lang='fr'><head><meta charset='UTF-8'></head><body style='margin:0;padding:0;background:#f0f4f8;font-family:Arial,sans-serif;'>" +
            "<table width='100%' cellpadding='0' cellspacing='0'><tr><td align='center' style='padding:40px 16px;'>" +
            "<table width='580' cellpadding='0' cellspacing='0' style='background:#ffffff;border-radius:12px;overflow:hidden;box-shadow:0 4px 20px rgba(0,0,0,0.08);'>" +
            "<tr><td style='background:linear-gradient(135deg,#1d4ed8,#1e3a8a);padding:32px 40px;text-align:center;'>" +
            "<h1 style='color:#fff;margin:0;font-size:22px;'>🧪 Réactifs UASZ</h1>" +
            "<p style='color:rgba(255,255,255,0.8);margin:6px 0 0;font-size:13px;'>Laboratoire UFR des Sciences de la Santé</p>" +
            "</td></tr>" +
            "<tr><td style='padding:40px;'>" +
            "<p style='color:#1a3c5e;font-size:16px;font-weight:bold;margin:0 0 8px;'>Bonjour " + prenom + ",</p>" +
            "<p style='color:#555;font-size:14px;line-height:1.6;margin:0 0 8px;'>Nous avons bien reçu votre demande d'accès à la plateforme Réactifs UASZ.</p>" +
            "<p style='color:#555;font-size:14px;line-height:1.6;margin:0;'>Après examen, votre demande n'a pas pu être <strong style='color:#e74c3c;'>approuvée</strong>.</p>" +
            motifSection +
            "<p style='color:#555;font-size:14px;line-height:1.6;'>Pour toute question, contactez l'administrateur du laboratoire.</p>" +
            "<p style='color:#aaa;font-size:12px;text-align:center;margin-top:24px;'>Cet email a été envoyé automatiquement, merci de ne pas y répondre.</p>" +
            "</td></tr>" +
            "<tr><td style='background:#f5f7fa;padding:20px 40px;text-align:center;border-top:1px solid #e8ecf0;'>" +
            "<p style='color:#aaa;font-size:12px;margin:0;'>© " + java.time.Year.now() + " Réactifs UASZ — UFR des Sciences de la Santé — Université Assane Seck de Ziguinchor</p>" +
            "</td></tr>" +
            "</table></td></tr></table></body></html>";
    }
}
