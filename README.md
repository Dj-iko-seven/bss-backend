# BSS Backend

API REST du projet **Burundi Smart Service (BSS)**. Le backend fournit les
services nécessaires aux applications citoyennes, aux entreprises, aux agents
publics, au Super Admin et aux applications frontend.

- Java 21
- Spring Boot 4.2.0
- Spring Security + JWT
- PostgreSQL / PostGIS
- Flyway
- Spring Data JPA / Hibernate
- Swagger / OpenAPI
- Maven
- Docker / Docker Compose
- Neon PostgreSQL et stockage objet compatible S3

## Sommaire

- [Fonctionnalités](#fonctionnalités)
- [Référentiel géographique du Burundi](#référentiel-géographique-du-burundi)
- [Architecture du projet](#architecture-du-projet)
- [Technologies](#technologies)
- [Sécurité](#sécurité)
- [API REST](#api-rest)
- [CMS et page d'accueil](#cms-et-page-daccueil)
- [Base de données](#base-de-données)
- [Configuration](#configuration)
- [Démarrage local](#démarrage-local)
- [Docker](#docker)
- [Tests](#tests)
- [Documentation OpenAPI](#documentation-openapi)
- [Paiements et remboursements](#paiements-et-remboursements)
- [Déploiement](#déploiement)
- [Journal des modifications](#journal-des-modifications)

## Fonctionnalités

### Comptes, authentification et sécurité

- Inscription citoyen, entreprise et agent public.
- Connexion JWT et déconnexion.
- Gestion du compte authentifié.
- Changement de mot de passe.
- Mot de passe oublié et réinitialisation.
- Vérification email et téléphone.
- Sessions utilisateur.
- Rôles, permissions et contrôle d'accès par méthode.
- Gestion administrative des utilisateurs.
- Initialisation sécurisée du compte Super Admin.

### Citoyens

- Création et consultation du profil citoyen.
- Informations personnelles.
- Photo de profil.
- Date de naissance et coordonnées géographiques.
- Compétences et expériences.
- Documents personnels.
- Préférences de langue.
- Notifications.
- Historique des démarches.

### Entreprises

- Création et mise à jour du profil entreprise.
- Inscription avec secteur d'activité, adresse, province/commune, logo et
  documents justificatifs.
- Profil public.
- Logo et documents justificatifs.
- Coordonnées professionnelles.
- Secteurs d'activité.
- Informations complémentaires.
- Activités.
- Spécialités.
- Zones d'intervention.
- Statut de vérification.
- Soumission à la vérification.
- Workflow de vérification, historique et décision administrative.
- Tableau de bord entreprise, recommandations et demandes clients.

### Administrations publiques

- Gestion des institutions publiques.
- Gestion des catégories et services publics.
- Publication des services.
- Horaires.
- Contacts.
- Informations officielles.
- Profils des agents publics.
- Traitement des demandes des agents publics.
- Affectation et décisions.

### Services publics

- Catalogue public des services.
- Procédures administratives.
- Étapes.
- Exigences.
- Documents requis.
- Délais.
- Coûts.
- Localisation.
- Liens officiels.
- Informations publiques.

### Démarches administratives

- Création d'une demande.
- Consultation des demandes.
- Modification selon les autorisations.
- Soumission.
- Vérification.
- Demande de complément.
- Validation.
- Affectation.
- Traitement.
- Résultat.
- Confirmation de réception.
- Historique des statuts.
- Clôture.

### Assistance

- Création de demandes d'assistance.
- Messages.
- Pièces jointes.
- Historique des statuts.
- Consultation par utilisateur.
- Consultation administrative.
- Réponses et clôture.
- Réclamations.

### CMS

- Pages CMS.
- Sections.
- Cartes.
- Médias.
- Page d'accueil `ACCUEIL`.
- Création automatique de la structure initiale en brouillon.
- Brouillons.
- Publication.
- Dépublication.
- Archivage.
- Historique des versions.
- Restauration d'une version.
- Suppression logique.
- Contenus publics visibles uniquement lorsqu'ils sont publiés.
- Recherche insensible à la casse du code CMS.
- Support préparé pour le français, le kirundi, l'anglais et le kiswahili
  via les mécanismes de langue et de traduction.

### Géographie et géolocalisation

- Référentiel administratif du **Burundi uniquement** (`pays = "BI"`, ISO `BDI`) :
  5 provinces, 42 communes, 451 zones et 3044 collines/quartiers.
- Cascade stricte `Province → Commune → Zone → Colline`, validée à la lecture et
  à l'écriture (inscription citoyen, entreprise, agent public et mise à jour des
  profils/localisations).
- Champ `countryCode` (`"BI"`) exposé dans les réponses et optionnellement
  accepté dans les requêtes.
- Provinces.
- Communes.
- Zones.
- Collines.
- Localisations avec latitude et longitude.
- Point géographique PostgreSQL/PostGIS.
- Liste des établissements géolocalisés.
- Détail d'un établissement.
- Entreprises vérifiées géolocalisées.
- Administrations géolocalisées.
- Services publics géolocalisés.
- Recherche dans un rayon géographique.
- Filtres par province et commune.
- Préparation pour l'intégration avec Leaflet ou Mapbox côté frontend.

### BSS Market

- Catégories de produits.
- Création des annonces.
- Modification.
- Suppression.
- Images.
- Prix.
- Disponibilité.
- Catalogue public.
- Favoris.
- Signalements.
- Modération.
- Décisions de modération.
- Workflow de publication.

### Abonnements

- Formules d'abonnement.
- Souscription.
- Abonnement courant.
- Historique.
- Statut.
- Période de validité.
- Alertes d'expiration des abonnements actifs.
- Administration des souscriptions (liste filtrable par statut et changement de
  statut avec calcul des dates de début et de fin).

### Paiements

- Initiation de paiement.
- Suivi des transactions.
- Paiement Mobile Money Lumicash/Ecocash.
- Webhooks.
- Vérification des statuts.
- Gestion des échecs.
- Remboursements.
- Historique des remboursements.
- Paiement Stripe test.
- Protection des références internes.
- Reçu textuel d'une transaction pour son propriétaire.
- Liste administrative et export CSV des transactions (Super Admin).

Les fonctions simulées sont explicitement séparées des fonctions de paiement
réel. Aucun paiement ne doit être déclaré réussi sans confirmation du
prestataire configuré.

### Opportunités et appels d'offres

- Création des opportunités.
- Modification.
- Suppression.
- Publication.
- Candidatures et cycle de statuts.
- Rappels d'échéances sur les opportunités.
- Appels d'offres.
- Soumission des offres.
- Documents des appels d'offres, modification et archivage.
- Gestion des statuts.

### Messagerie

- Conversations entre utilisateurs.
- Messages.
- Historique.
- Protection des ressources privées.

### Notifications

- Notifications utilisateurs.
- Notifications non lues.
- Compteur.
- Lecture.
- Préférences de notification.
- Modèles.
- Historique d'envoi.

### Audit

- Événements d'audit.
- Journaux d'activité.
- Événements de sécurité.
- Actions administratives sensibles.
- Consultation réservée aux rôles autorisés.

### Chatbot

- Conversations.
- Messages.
- Base de connaissances.
- Sources documentaires.
- Publication des connaissances.
- Validation.
- Signalements.
- Historique des connaissances.
- Informations provenant de la base PostgreSQL.

### Statistiques

- Tableau de bord administrateur.
- Indicateurs agrégés.
- Géographie.
- Services.
- Entreprises.
- Utilisateurs.
- Opportunités.
- Paiements et activités disponibles selon les données persistées.

## Référentiel géographique du Burundi

La migration [V40](src/main/resources/db/migration/V40__referentiel_geographique_burundi.sql)
installe le référentiel officiel en vigueur depuis la loi organique n°1/05 du
16 mars 2023, **uniquement pour le Burundi** (`pays = 'BI'`, contraintes
`CHECK`, index et insertion idempotente `ON CONFLICT DO NOTHING`) :

| Niveau | Effectif | Exemple de code |
|---|---:|---|
| Provinces | 5 | `BH`, `BJ`, `BR`, `BT`, `GT` |
| Communes | 42 | `BH-C01` |
| Zones | 451 | `BH-C01-Z01` |
| Collines / quartiers | 3044 | `BH-C01-Z01-H01` |

Les lectures sont publiques (aucun JWT requis) et les écritures restent réservées
aux rôles administratifs. Tout identifiant parent inconnu renvoie `404` et toute
incohérence de cascade ou de pays renvoie `400`.

Endpoints publics `GET` :

```http
GET /api/geo/provinces
GET /api/geo/provinces/{provinceId}/communes
GET /api/geo/communes?provinceId={id}
GET /api/geo/communes/{communeId}/zones
GET /api/geo/zones?communeId={id}
GET /api/geo/zones/{zoneId}/collines
GET /api/geo/collines?zoneId={id}
GET /api/geo/search?q={terme}&level=PROVINCE|COMMUNE|ZONE|COLLINE
GET /api/geo/localisations?communeId={id}
```

Les anciens endpoints `/api/public/geographie/**` restent compatibles et
appliquent désormais le même périmètre Burundi. Les écritures administratives
`/api/geographie/**` imposent `pays = "BI"`.

## Architecture du projet

Chaque domaine utilise autant que possible une architecture cohérente :

```text
module/
├── controller/     API REST
├── dto/            Contrats d'entrée et de sortie
├── entity/         Entités JPA
├── repository/     Accès aux données
├── service/        Règles métier
└── exception/      Exceptions spécifiques
```

Modules principaux :

| Module | Packages |
|---|---|
| Authentification | `securite` |
| Profils | `profil`, `profilprofessionnel` |
| Entreprises | `entreprise`, `verificationentreprise` |
| Institutions | `institution`, `administrateur` |
| Géographie | `geographie`, `geolocalisation` |
| Services | `service` |
| Demandes | `assistance` |
| Documents | `document` |
| CMS | `cms` |
| Langues | `langue` |
| Marché | `marche` |
| Abonnements | `abonnement` |
| Paiements | `paiement` |
| Opportunités | `opportunite`, `appeldoffres` |
| Notifications | `notification` |
| Audit | `audit` |
| Messagerie | `messagerie` |
| Assistance IA | `chatbot` |
| Statistiques | `statistique` |

## Technologies

| Composant | Technologie |
|---|---|
| Runtime | Java 21 |
| Framework | Spring Boot 4.2.0 |
| Build | Maven / Maven Wrapper |
| API | Spring Web MVC |
| Sécurité | Spring Security |
| Jetons | JJWT 0.12.6 |
| Base de données | PostgreSQL / PostGIS |
| ORM | Spring Data JPA / Hibernate |
| Migrations | Flyway |
| Documentation | SpringDoc OpenAPI 3 |
| Stockage objet | Client MinIO / S3 compatible |
| Conteneurisation | Docker |
| Reverse proxy | Caddy ou Cloudflare Tunnel |
| Monitoring | Actuator, Prometheus |
| Tests | JUnit, Spring Boot Test, H2, Surefire |

## Sécurité

- Authentification stateless.
- Jeton JWT attendu dans `Authorization: Bearer <token>`.
- Sessions JWT vérifiées côté serveur avec identifiant de session haché.
- Rôles :
  - `CITOYEN`
  - `ENTREPRISE`
  - `PUBLIC_AGENT`
  - `SUPER_ADMINISTRATEUR`
- Permissions granulaires pour certaines opérations administratives.
- Protection des ressources personnelles.
- Contrôle d'accès sur les contrôleurs et les méthodes.
- Un utilisateur ne doit pas accéder aux données privées d'un autre utilisateur.
- Les opérations CMS, administratives et sensibles sont réservées aux rôles
  autorisés.
- CSRF désactivé pour l'API stateless.
- Sessions HTTP désactivées.
- Erreurs REST standardisées autant que possible.
- Webhooks Stripe vérifiés par signature lorsque le secret est configuré.

## API REST

Le contrat complet est disponible via Swagger :

- Swagger UI : `/swagger-ui.html`
- OpenAPI JSON : `/v3/api-docs`

Familles d'endpoints principales :

| Domaine | Préfixe |
|---|---|
| Authentification | `/api/auth/**` |
| Utilisateurs | `/api/utilisateurs/**` |
| Rôles et permissions | `/api/roles/**`, `/api/permissions/**` |
| Citoyens | `/api/citoyens/**` |
| Entreprises | `/api/entreprises/**` |
| Vérifications entreprises | `/api/verifications-entreprises/**` |
| Géographie | `/api/geo/**`, `/api/geographie/**`, `/api/public/geographie/**` |
| Géolocalisation | `/api/geolocalisation/**` |
| Institutions | `/api/institutions/**` |
| Services publics | `/api/services/**`, `/api/public/services/**` |
| Procédures | `/api/procedures/**`, `/api/public/procedures/**` |
| Demandes administratives | `/api/demandes-administratives/**` |
| Assistance | `/api/assistance/**` |
| Agents publics | `/api/admin-public/**` |
| Documents | `/api/documents/**`, `/api/public/types-documents` |
| CMS | `/api/cms/**`, `/api/public/cms/**` |
| Langues | `/api/langues/**`, `/api/public/langues/**`, `/api/traductions/**` |
| Notifications | `/api/notifications/**` |
| Audit | `/api/audit/**` |
| Marché | `/api/marche/**` |
| Abonnements | `/api/abonnements/**` |
| Paiements | `/api/paiements/**`, `/api/payments/**` |
| Remboursements | `/api/remboursements/**`, `/api/admin/remboursements/**` |
| Opportunités | `/api/opportunites/**` |
| Appels d'offres | `/api/appels-offres/**` |
| Profils professionnels | `/api/profils-professionnels/**` |
| Recommandations | `/api/recommandations/**` |
| Messagerie | `/api/messagerie/**` |
| Chatbot | `/api/chatbot/**`, `/api/chatbot/connaissances/**` |
| Statistiques | `/api/statistiques/**` |
| Tableau de bord entreprise | `/api/entreprises/me/**` |
| Demandes clients | `/api/demandes-clients/**` |
| Santé | `/actuator/health`, `/actuator/info`, `/actuator/prometheus` |

Les endpoints ajoutés récemment incluent notamment :

```http
GET    /api/abonnements/alertes-expiration?dansLesJours=30
GET    /api/abonnements/admin/souscriptions?statut=ACTIVE
PATCH  /api/abonnements/admin/souscriptions/{id}/statut
GET    /api/paiements/{transactionId}/recu
GET    /api/paiements/admin
GET    /api/paiements/admin/export
GET    /api/statistiques/tableau-de-bord/institution
GET    /api/entreprises/me/tableau-de-bord
GET    /api/entreprises/me/recommandations
GET    /api/opportunites/rappels
GET    /api/geo/provinces
GET    /api/geo/provinces/{provinceId}/communes
GET    /api/geo/search?q={terme}&level=COLLINE
```

La liste détaillée des endpoints et les contrats du backend sont également
consultables dans [INVENTAIRE_API_BSS.md](INVENTAIRE_API_BSS.md) et via OpenAPI.

## CMS et page d'accueil

Endpoint public :

```http
GET /api/public/cms/pages/ACCUEIL
```

Réponse attendue :

```json
{
  "page": {
    "id": 1,
    "code": "ACCUEIL",
    "titre": "Page d'accueil BSS",
    "statut": "PUBLIE"
  },
  "sections": []
}
```

Le point `ACCUEIL` est initialisé automatiquement au démarrage.

- La page reste en `BROUILLON` si elle est créée automatiquement.
- Elle n'est pas exposée publiquement tant qu'elle n'a pas été publiée.
- Si `PAGE_ACCUEIL` existe sur une ancienne base, elle peut être migrée vers
  `ACCUEIL`.
- Une page déjà personnalisée n'est pas écrasée.
- Une page déjà publiée conserve son statut.
- Une deuxième exécution ne crée pas de doublon.
- La migration [V37](src/main/resources/db/migration/V37__initialiser_page_accueil_cms.sql)
  initialise les données initiales et les sections en brouillon.

Les opérations administratives du CMS sont sous
`/api/cms/pages/**` et réservées au Super Admin ou aux rôles disposant des
permissions CMS.

## Base de données

PostgreSQL est obligatoire. Le projet peut utiliser PostgreSQL local ou Neon,
mais l'environnement officiel peut être Neon PostgreSQL avec PostGIS.

Hibernate utilise `ddl-auto: validate`. Le schéma doit être créé et modifié
uniquement par les migrations Flyway.

Migrations disponibles :

| Versions | Contenu |
|---|---|
| V1 | Extensions PostgreSQL |
| V2 | Structures communes |
| V3 | Utilisateurs, rôles, permissions et sécurité |
| V4 | Géographie et localisations |
| V5 | Documents |
| V6 | Profils citoyens et entreprises |
| V7 | Institutions et services publics |
| V8 | Agents publics |
| V9 | Assistance |
| V10 | CMS |
| V11 | Notifications |
| V12 | Audit |
| V13 | Alignement du rôle Agent public |
| V14 | Extensions entreprises |
| V15 | Vérification entreprises |
| V16 | Produits et catégories |
| V17 | Favoris, signalements et modération |
| V18 | Abonnements |
| V19 | Paiements |
| V20 | Opportunités |
| V21 | Appels d'offres |
| V22 | Profils professionnels |
| V23 | Transactions de simulation |
| V24 | Références internes de paiement |
| V29 | Workflow de modération |
| V30 | Expériences et formations professionnelles |
| V31 | Messagerie |
| V32 | Remboursements |
| V33 | Connaissances, conversations et chatbot |
| V34 | Rôle responsable institutionnel |
| V35 | Modes Stripe test |
| V36 | Suppression du rôle responsable institutionnel |
| V37 | Initialisation de la page CMS `ACCUEIL` |
| V38 | Compléments API frontend (champs PUBLIC_ADMIN/BUSINESS, documents appels d'offres et entreprises, rappels d'opportunités) |
| V39 | Table `demandes_clients_entreprise` |
| V40 | Référentiel géographique du Burundi (`pays = 'BI'`, 5/42/451/3044) |

Les versions V25 à V28 ne sont pas présentes dans l'arborescence actuelle.
Une nouvelle migration doit toujours utiliser le prochain numéro disponible
sans modifier les migrations déjà exécutées.

## Configuration

Copiez `.env.example` vers `.env` puis renseignez les secrets.

Variables principales :

| Variable | Description |
|---|---|
| `SPRING_PROFILES_ACTIVE` | Profil Spring : `dev`, `test` ou `prod` |
| `DB_URL` | URL PostgreSQL complète, optionnelle |
| `DB_HOST` | Hôte PostgreSQL |
| `DB_PORT` | Port PostgreSQL |
| `DB_NAME` | Nom de la base |
| `DB_USERNAME` | Utilisateur PostgreSQL |
| `DB_PASSWORD` | Mot de passe PostgreSQL |
| `DB_SSLMODE` | Mode SSL, généralement `require` |
| `DB_TEST_URL` | URL PostgreSQL de test, optionnelle |
| `DB_TEST_HOST` | Hôte PostgreSQL de test |
| `DB_TEST_USERNAME` | Utilisateur de test |
| `DB_TEST_PASSWORD` | Mot de passe de test |
| `SERVER_PORT` | Port HTTP, `8081` par défaut |
| `JWT_SECRET` | Secret JWT HS256, au moins 32 caractères |
| `JWT_EXPIRATION_MINUTES` | Durée du jeton JWT |
| `SUPER_ADMIN_EMAIL` | Email initial du Super Admin |
| `SUPER_ADMIN_PASSWORD` | Mot de passe initial du Super Admin |
| `MINIO_URL` | Endpoint S3 / stockage objet |
| `MINIO_ACCESS_KEY` | Clé d'accès |
| `MINIO_SECRET_KEY` | Secret d'accès |
| `MINIO_BUCKET` | Bucket de stockage |
| `CORS_ALLOWED_ORIGINS` | Origines frontend séparées par des virgules |
| `FRONTEND_URL` | URL publique du frontend |
| `STRIPE_SECRET_KEY` | Clé secrète Stripe |
| `STRIPE_PUBLISHABLE_KEY` | Clé publique Stripe |
| `STRIPE_WEBHOOK_SECRET` | Secret du webhook Stripe |
| `STRIPE_SUCCESS_URL` | URL de retour après paiement réussi |
| `STRIPE_CANCEL_URL` | URL de retour après annulation |
| `API_BIND_ADDRESS` | Interface Docker exposée |
| `API_PORT` | Port publié en Docker |

Ne jamais committer `.env`, les secrets JWT ou les clés Stripe.

## Démarrage local

Prérequis :

- Java 21.
- Maven intégré au wrapper.
- PostgreSQL/PostGIS accessible.
- Secrets JWT configurés.

Sous Windows :

```powershell
Copy-Item .env.example .env
.\mvnw.cmd spring-boot:run
```

Sous Linux/macOS :

```bash
cp .env.example .env
./mvnw spring-boot:run
```

L'API utilise `PORT` lorsqu'il est fourni par la plateforme d'hébergement (Render), puis `SERVER_PORT` en local (8081 par défaut). Les services principaux sont :

- API : `http://localhost:<SERVER_PORT>`
- Swagger : `http://localhost:<SERVER_PORT>/swagger-ui.html`
- OpenAPI : `http://localhost:<SERVER_PORT>/v3/api-docs`
- Santé : `http://localhost:<SERVER_PORT>/actuator/health`
- Readiness Render : `http://localhost:<SERVER_PORT>/actuator/health/readiness`
- Métriques Prometheus : `http://localhost:<SERVER_PORT>/actuator/prometheus`

### Monitoring sur Render

Dans **Render Dashboard > service web > Settings > Health Checks**, configure le chemin :

```text
/actuator/health/readiness
```

Après le déploiement, les métriques CPU, mémoire et trafic HTTP sont visibles dans l'onglet **Metrics** du service. Les métriques applicatives Spring Boot/JVM sont exposées à `/actuator/prometheus` pour un collecteur Prometheus; elles ne sont pas ajoutées automatiquement aux graphiques natifs de Render.

## Docker

Build et démarrage :

```bash
docker compose up -d --build
```

Arrêt :

```bash
docker compose down
```

Le fichier `docker-compose.yml` démarre l'API dans un conteneur. PostgreSQL et
le stockage objet doivent être accessibles via les variables d'environnement.

Les configurations supplémentaires disponibles sont :

- `docker-compose.prod.yml` : Caddy et HTTPS.
- `docker-compose.tunnel.yml` : Cloudflare Tunnel.
- `docker-compose.monitoring.yml` : Prometheus, Grafana et Blackbox.

Exemple de déploiement avec Caddy :

```bash
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d --build
```

## Tests

Exécuter tous les tests :

```bash
./mvnw test
```

Sous Windows :

```powershell
.\mvnw.cmd test
```

Nettoyage, compilation et tests complets :

```powershell
.\mvnw.cmd clean test
```

Les tests utilisent le profil `test` et une base H2 PostgreSQL-compatible.
Les tests d'intégration démarrent le serveur sur un port aléatoire.

Classes principales :

- `BssBackendApplicationTests` : chargement du contexte.
- `GeographieBurundiIntegrationTests` : périmètre Burundi, cascade stricte,
  recherche, validation à l'inscription et au profil, contenu de la migration V40.
- `ModulesIntegrationTests` : authentification, géographie, profils, services,
  documents, CMS, audit, langues et modules intégrés.
- `OpenApiExportTest` : vérification et export optionnel de `bss-openapi.json`.
- `SimulationRefundProviderTest` : remboursement simulé.
- `StripeTestClientAmountTest` : calcul des montants Stripe.

Résultat connu :

- 17 tests réussis.
- 0 échec.
- 0 erreur.

Les tests locaux ne remplacent pas une validation sur PostgreSQL Render/Neon
ou une validation réelle avec les prestataires externes.

## Documentation OpenAPI

SpringDoc génère automatiquement la documentation depuis les contrôleurs,
DTO et annotations Spring.

Après démarrage :

- Swagger UI : `/swagger-ui.html`
- JSON OpenAPI : `/v3/api-docs`

La documentation doit être utilisée pour vérifier les méthodes, paramètres,
codes HTTP, schémas et rôles autorisés.

L'authentification interactive utilise le schéma HTTP Bearer JWT.

Le contrat complet généré est versionné à la racine dans
[`bss-openapi.json`](bss-openapi.json). Pour le régénérer depuis le profil `test` :

```powershell
.\mvnw.cmd test -Dtest=OpenApiExportTest -DgenerateOpenApi=true
```

## Paiements et remboursements

La documentation détaillée est disponible dans
[PAIEMENTS_REMBOURSEMENTS.md](PAIEMENTS_REMBOURSEMENTS.md).

Modes présents :

| Mode | Utilisation |
|---|---|
| Mobile Money simulation | Tests internes Lumicash/Ecocash |
| Stripe test | Paiement test, webhook signé et remboursement test |
| Remboursement simulation | Aucun transfert réel |
| Prestataire réel | Nécessite des identifiants et une configuration de production |

Ne jamais déclarer réussi un paiement sans confirmation du prestataire.

## Déploiement

Avant un déploiement :

1. Configurer la base PostgreSQL.
2. Configurer `JWT_SECRET`.
3. Configurer les identifiants du Super Admin.
4. Configurer CORS pour le frontend réel.
5. Configurer `FRONTEND_URL`.
6. Configurer le stockage objet.
7. Configurer les clés Stripe si le module est utilisé.
8. Vérifier les migrations Flyway.
9. Vérifier les logs de démarrage.
10. Vérifier les endpoints publics.
11. Vérifier la création de `ACCUEIL`.
12. Publier `ACCUEIL` depuis un compte Super Admin réel.

Sur Render, Flyway doit avoir accès à la base configurée avec les migrations
dans `src/main/resources/db/migration`. Une modification locale du schéma ne
suffit pas : elle doit être enregistrée dans une nouvelle migration et déployée.

Validation Render minimale :

```http
GET /actuator/health
GET /api/public/cms/pages
GET /api/public/cms/pages/ACCUEIL
GET /api/geolocalisation/provinces
GET /api/geo/provinces
GET /swagger-ui.html
```

## Gestion des erreurs

Les exceptions métier sont centralisées dans `common/exception`.

Codes principaux :

| Code | Signification |
|---:|---|
| 400 | Requête invalide |
| 401 | Authentification requise ou jeton invalide |
| 403 | Permission insuffisante |
| 404 | Ressource introuvable |
| 409 | Conflit métier |
| 500 | Erreur interne |
| 503 | Dépendance ou ressource indisponible |

Pour les ressources privées, les contrôles doivent toujours être effectués
avec l'identifiant provenant du principal JWT.

## Journal des modifications

### CMS

- Création des pages, sections, cartes et médias.
- Historique des versions et restauration.
- Initialisation automatique de la page `ACCUEIL`.
- Conversion automatique de `PAGE_ACCUEIL` vers `ACCUEIL`.
- Ajout de la migration V37.
- Recherche publique insensible à la casse.

### Géolocalisation

- Référentiel géographique.
- Localisations avec coordonnées.
- Endpoints des établissements.
- Recherche des entreprises vérifiées.
- Recherche des administrations.
- Recherche des services publics.
- Recherche par rayon, province et commune.

### Entreprises

- Activités.
- Spécialités.
- Zones d'intervention.
- Endpoint `/api/entreprises/me/zones-intervention`.
- Ajout de l'opération `PUT` sur une zone de l'entreprise authentifiée.

### Marché

- Produits.
- Images.
- Favoris.
- Signalements.
- Modération.

### Paiements

- Abonnements.
- Transactions.
- Simulation Mobile Money.
- Stripe test.
- Remboursements.
- Références internes pour l'idempotence.
- Reçu texte et export CSV des paiements.
- Administration des statuts de souscription.

### Compléments API frontend (V38)

- Inscription agent public : ministère, catégorie d'institution, adresse,
  province/commune et justificatifs.
- Inscription entreprise : secteur, adresse, province/commune, logo,
  informations complémentaires et justificatifs.
- Suivi des demandes personnelles des agents publics avec documents,
  vérifications et décisions.
- Édition des services publics et filtre par institution.
- Appels d'offres : `institutionId`, `estOfficielPublic`, modification,
  archivage et documents.
- Historique des échanges d'assistance, notifications et préférences.
- Tableau de bord limité à l'institution de l'agent public.
- Candidatures, favoris, rappels d'échéances et tableau de bord entreprise.
- Migration V39 : table `demandes_clients_entreprise` pour les demandes clients
  envoyées aux entreprises.

### Référentiel géographique du Burundi (V40)

- Migration V40 : `pays = 'BI'`, contraintes `CHECK`, index et seed idempotent.
- 5 provinces, 42 communes, 451 zones et 3044 collines/quartiers.
- Endpoints publics `/api/geo/**` et compatibilité `/api/public/geographie/**`.
- Validation hiérarchique `GeographieValidationService` (404 parent absent,
  400 cascade incohérente ou pays autre que `BI`).
- `countryCode` ajouté aux DTO de géographie, d'inscription et de profil citoyen.
- Export du contrat complet dans `bss-openapi.json`.
- Tests d'intégration `GeographieBurundiIntegrationTests` et `OpenApiExportTest`.

### Modules complémentaires

- Opportunités.
- Appels d'offres.
- Profils professionnels.
- Messagerie.
- Chatbot.
- Connaissances documentées.
- Audit.
- Statistiques.

## Limitations actuelles

- Les connexions aux prestataires externes nécessitent des identifiants réels.
- Les prestataires doivent confirmer les paiements et remboursements.
- Une page CMS créée automatiquement reste en brouillon.
- Certaines fonctionnalités avancées doivent être validées avec les données
  réelles de production.
- Le frontend React et l'application Kotlin doivent utiliser les contrats
  OpenAPI actualisés.

## Licence

Projet interne Burundi Smart Service. La licence de diffusion doit être ajoutée
avant toute publication publique du dépôt.*** End Patch
