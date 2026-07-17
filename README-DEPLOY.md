# Guide de déploiement — Réactifs UASZ

## Variables d'environnement requises

En production, définir ces variables sur le serveur (jamais dans le code) :

```env
# Base de données PostgreSQL
DB_URL=jdbc:postgresql://HOST:5432/reactifs_db
DB_USERNAME=postgres
DB_PASSWORD=mot_de_passe_bd

# JWT (clé secrète longue et aléatoire)
JWT_SECRET=une-cle-tres-longue-et-aleatoire-de-minimum-32-caracteres

# Email SMTP (voir section Brevo ci-dessous)
MAIL_HOST=smtp-relay.brevo.com
MAIL_PORT=587
MAIL_USERNAME=votre.email@domaine.com
MAIL_PASSWORD=cle_api_brevo

# URL du frontend déployé
FRONTEND_URL=https://votre-domaine.com
```

## Lancer en mode production

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
# ou
java -jar target/reactifs-management-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

---

## Configuration email professionnel avec Brevo (recommandé)

Brevo (ex-Sendinblue) est gratuit jusqu'à 300 emails/jour et garantit une délivrabilité
en boîte principale (pas en spam).

### Étapes :

1. Créer un compte sur https://www.brevo.com (gratuit)
2. Aller dans **Paramètres → SMTP & API**
3. Cliquer **Générer un nouveau mot de passe SMTP**
4. Copier les informations SMTP affichées :
   - Host : `smtp-relay.brevo.com`
   - Port : `587`
   - Login : votre email Brevo
   - Password : la clé générée
5. Définir les variables d'environnement ci-dessus

### Pourquoi Brevo et pas Gmail en production ?
- Gmail limite à 500 emails/jour et finit en spam
- Brevo a une réputation d'expéditeur certifiée (SPF, DKIM, DMARC)
- Brevo fournit des statistiques d'ouverture des emails
- Le plan gratuit couvre largement les besoins d'un labo universitaire

---

## Frontend React (Vite)

```bash
cd frontend
npm install
npm run build
# Le dossier dist/ contient les fichiers statiques à déployer
```

Configurer `vite.config.js` pour pointer vers l'URL du backend en production :

```js
server: {
  proxy: {
    '/api': process.env.VITE_API_URL || 'http://localhost:8080'
  }
}
```

---

## Checklist avant déploiement

- [ ] Toutes les variables d'environnement définies
- [ ] `spring.jpa.hibernate.ddl-auto=validate` (ne pas modifier le schéma en prod)
- [ ] Mot de passe admin changé (ne pas utiliser `Admin@1234`)
- [ ] HTTPS configuré sur le serveur web
- [ ] Backup de la base de données configuré
- [ ] Compte Brevo créé et SMTP testé
