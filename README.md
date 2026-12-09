# bss-backend

API Backend Spring Boot de la plateforme **Burundi Smart Service (BSS)**.

Ce document retrace l'ensemble des réalisations du projet. Il est mis à jour à
chaque nouveau point/étape terminé (voir la section [Journal des réalisations](#journal-des-réalisations)).

---

## Sommaire

- [Vue d'ensemble](#vue-densemble)
- [Stack technique](#stack-technique)
- [Architecture](#architecture)
- [Fonctionnalités par module](#fonctionnalités-par-module)
- [Base de données](#base-de-données)
- [Sécurité](#sécurité)
- [Stockage des documents](#stockage-des-documents)
- [Configuration](#configuration)
- [Docker](#docker)
- [Lancement local](#lancement-local)
- [Tests](#tests)
- [CI/CD](#cicd)
- [Workflow Git](#workflow-git)
- [Journal des réalisations](#journal-des-réalisations)
- [Prochaines étapes](#prochaines-étapes)

---

## Vue d'ensemble

**Burundi Smart Service (BSS)** est une plateforme de digitalisation des services
publics. Ce dépôt contient l'API backend qui expose les services aux citoyens,
aux entreprises et aux administrations.

Périmètre fonctionnel couvert par le backend, depuis l'initialisation du projet :

- identité et accès (inscription, connexion JWT, rôles/permissions, sessions) ;
- profils citoyens et entreprises, compétences et vérifications ;
- référentiel géographique (provinces, communes, zones, collines) ;
- institutions et catalogue de services publics (procédures, étapes, exigences,
  horaires, contacts, informations officielles) ;
- demandes et gestion des agents publics ;
- assistance / réclamations avec messages et historique ;
- gestion documentaire (dépôt, téléchargement, règles d'accès) ;
- notifications, CMS de la page d'accueil, traductions multilingues ;
- audit, journaux d'activité et événements de sécurité ;
- profils entreprises étendus (activités, spécialités, zones d'intervention) et
  workflow de vérification entreprise ;
- place de marché (BSS Market) : produits, images, favoris, signalements, modération ;
- abonnements, paiements Mobile Money (Lumicash/Ecocash), remboursements et webhooks ;
- opportunités et candidatures, appels d'offres ;
- profils professionnels, recommandations, statistiques et géolocalisation publique.

La chronologie complète du projet (de son initialisation à aujourd'hui) est
retracée dans le [Journal des réalisations](#journal-des-réalisations).

---

## Stack technique

| Élément | Version / détail |
|---|---|
| Langage | Java 21 |
| Framework | Spring Boot 4.2.0 |
| Build | Maven (wrapper `mvnw` / `mvnw.cmd`) |
| Base de données | Neon PostgreSQL (PostGIS) — branches `production` et `test` |
| Migrations | Flyway |
| ORM | Spring Data JPA / Hibernate |
| Sécurité | Spring Security + JWT (`jjwt` 0.12.6) |
| Stockage objet | Neon Object Storage (S3 compatible, client `minio` 8.5.12) |
| Validation | Spring Boot Starter Validation |
| Monitoring | Spring Boot Actuator (`health`, `info`) |
| Documentation API | OpenAPI 3 / Swagger UI (`springdoc-openapi` 2.8.6) |
| Outils | Lombok |

Dépendances principales (voir `pom.xml`) : `actuator`, `data-jpa`, `flyway`,
`security`, `validation`, `webmvc`, `postgresql`, `lombok`, `springdoc-openapi`,
`jjwt-api/impl/jackson`, `minio`.

Aucune base PostgreSQL ni stockage MinIO local n'est utilisé : **tout est hébergé
sur Neon** (base de données et stockage objet), en développement, en CI et en
production.

---

## Architecture

Organisation par domaine métier sous `src/main/java/bi/bss/backend` :

| Module | Rôle |
|---|---|
| `securite` | Utilisateurs, rôles, permissions, sessions, vérification email/téléphone, réinitialisation mot de passe |
| `profil` | Profils citoyen et entreprise, spécialités, compétences, vérifications d'entreprise |
| `geographie` | Provinces, communes, zones, collines, localisations |
| `institution` | Institutions publiques |
| `service` | Catégories, services publics, procédures, étapes, exigences, documents, horaires, contacts, informations officielles |
| `administrateur` | Demandes et profils d'agents publics, vérifications, décisions |
| `assistance` | Demandes d'assistance, messages, pièces jointes, historique des statuts |
| `document` | Types de documents, documents, règles d'accès |
| `notification` | Notifications, préférences, modèles, envois, historique |
| `cms` | Pages, sections, cartes, médias, versions CMS |
| `audit` | Journaux d'activité, événements d'audit et de sécurité |
| `langue` | Langues, traductions, préférences de langue |
| `entreprise` | Profil entreprise étendu : activités, spécialités, zones d'intervention |
| `verificationentreprise` | Workflow de vérification entreprise : demandes, documents, historique, décisions |
| `marche` | BSS Market : catégories, produits, images, favoris, signalements, modération |
| `abonnement` | Formules d'abonnement (STARTER/BUSINESS/PREMIUM) et souscriptions |
| `paiement` | Transactions, remboursements, webhooks et simulation Mobile Money |
| `opportunite` | Opportunités et candidatures |
| `appeldoffres` | Appels d'offres (publication, clôture) |
| `profilprofessionnel` | Profils professionnels et expériences |
| `recommandation` | Recommandations personnalisées (`/api/recommandations/pour-moi`) |
| `statistique` | Tableau de bord statistique (`/api/statistiques/tableau-de-bord`) |
| `geolocalisation` | Endpoints publics de géolocalisation (provinces, communes) |
| `enums` | Énumérations métier (statuts, types, décisions, rôles, etc.) |

Chaque module suit la structure `entity/` + `repository/` (couche JPA) et, pour
les modules exposés, `dto/` + `service/` + `controller/` (couche métier et API REST).
Les modules A → F sont implémentés de bout en bout (services, contrôleurs, DTO,
contrôle d'accès, audit et notifications).

---

## Fonctionnalités par module

| Domaine | Fonctionnalités réalisées |
|---|---|
| A — Sécurité / Identité | Inscription unifiée (citoyen/entreprise/agent public), connexion JWT, déconnexion, mot de passe oublié, rôles et permissions, sessions, vérification email/téléphone |
| B — Géographie / Profils | CRUD provinces/communes/zones/collines, localisation du citoyen, compétences, profils citoyen et entreprise, vérifications et décisions |
| C — Services publics | Catégories, services, procédures, étapes, exigences, horaires, contacts, informations officielles, publication |
| D — Agents publics | Demandes d'agent public, vérifications, décisions, promotion automatique en `PUBLIC_AGENT` |
| E — Assistance | Demandes/réclamations, messages publics ou internes, historique des statuts |
| F — Documents / CMS / Audit / Langues | Types de documents, dépôt et téléchargement (Neon Object Storage), règles d'accès, CMS (pages/sections/cartes/médias/versions), audit et journaux, notifications, langues et traductions |
| G — Entreprise étendue | Profil entreprise (`/api/entreprises/me`), activités, spécialités, zones d'intervention |
| H — Vérification entreprise | Demandes de vérification, documents, historique et décisions (`/api/verifications-entreprises`) |
| I — BSS Market | Catégories, produits, images, favoris, signalements et modération (`/api/marche/**`) |
| J — Abonnements | Formules `STARTER`/`BUSINESS`/`PREMIUM`, souscription (`/api/abonnements`) |
| K — Paiements | Transactions, remboursements, webhooks et simulation Mobile Money Lumicash/Ecocash (`/api/paiements`, `/api/payments`) |
| L — Opportunités / Appels d'offres | Publication d'opportunités et de candidatures (`/api/opportunites`), appels d'offres (`/api/appels-offres`) |
| M — Profils pro / Reco / Stats | Profils professionnels, recommandations personnalisées, tableau de bord statistique, géolocalisation publique |

---

## Base de données

La base est hébergée sur **Neon** (PostgreSQL serverless + PostGIS), avec deux
branches distinctes :

- `production` : base principale, variables `DB_*`, SSL `require` ;
- `test` : base de test, variables `DB_TEST_*`, SSL `require`, utilisée par les
  tests d'intégration et la CI.

Aucune base PostgreSQL locale n'est utilisée. La connexion se fait toujours via
un endpoint Neon (`*.neon.tech`) en `sslmode=require`, avec un pool HikariCP
adapté au serverless (`minimum-idle: 0`, `keepalive-time`).

Migrations Flyway dans `src/main/resources/db/migration` (V1 → V24) :

| Version | Contenu |
|---|---|
| `V1` | Extensions PostgreSQL (dont PostGIS) |
| `V2` | Structures communes |
| `V3` | Utilisateurs et sécurité (utilisateurs, rôles, permissions, sessions, vérifications, traductions, langues) |
| `V4` | Géographie et localisations (provinces, communes, zones, collines, localisations) |
| `V5` | Documents et règles d'accès |
| `V6` | Profils et compétences (citoyen, entreprise, spécialités, vérifications) |
| `V7` | Institutions et services publics (catégories, services, procédures, étapes, exigences, documents, horaires, contacts, informations officielles) |
| `V8` | Agents publics (demandes, vérifications, décisions, documents, profils) |
| `V9` | Assistance et réclamations (demandes, messages, pièces jointes, historique) |
| `V10` | CMS — page d'accueil (pages, sections, cartes, médias, versions) |
| `V11` | Notifications (notifications, préférences, modèles, envois, historique) |
| `V12` | Audit et journaux (journaux d'activité, événements d'audit et de sécurité) |
| `V13` | Renommage du rôle `ADMIN_PUBLIC` → `PUBLIC_AGENT` (Agent public), permissions et type de document alignés |
| `V14` | Entreprises : secteurs d'activité, activités, spécialités et zones d'intervention |
| `V15` | Workflow de vérification entreprise : demandes, documents et historique des décisions |
| `V16` | BSS Market : catégories de produits, produits et images |
| `V17` | BSS Market : favoris, signalements de produits et modération |
| `V18` | Abonnements : formules `STARTER`/`BUSINESS`/`PREMIUM` et souscriptions |
| `V19` | Paiements : transactions de paiement et remboursements |
| `V20` | Opportunités : catégories d'opportunités et opportunités |
| `V21` | Appels d'offres |
| `V22` | Profils professionnels, expériences et recommandations |
| `V23` | Simulation Mobile Money (Lumicash/Ecocash) : table `transactions` |
| `V24` | Ajout de `reference_interne` + index unique sur `transactions_paiement` (idempotence webhook) |

Hibernate est configuré en `ddl-auto: validate` : le schéma est géré exclusivement
par Flyway, jamais par Hibernate.

---

## Sécurité

- Spring Security activé.
- Authentification par **JWT** (`jjwt` 0.12.6), secret et durée configurables.
- Modèle **rôles / permissions** (tables `roles`, `permissions`, `utilisateurs_roles`, `roles_permissions`).
- Gestion des **sessions utilisateurs**.
- **Vérification email et téléphone**.
- **Réinitialisation de mot de passe** via jetons dédiés.
- **Documentation OpenAPI/Swagger** exposée en lecture publique (`/swagger-ui`, `/v3/api-docs`), avec schéma d'authentification bearer JWT.
- Monitoring Actuator limité à `health` et `info`.

---

## Stockage des documents

Stockage objet **Neon Object Storage** (compatible S3), configuré via la section
`bss.stockage.minio` :

- `MINIO_URL` : endpoint HTTPS externe fourni par Neon Console ;
- `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` : identifiants de stockage Neon ;
- `MINIO_BUCKET` : bucket `bss-documents-prives` (créé automatiquement s'il
  n'existe pas déjà) ;
- accès en **path-style** : le client MinIO interroge `endpoint/bucket/clé` ;
- upload multipart limité (10 MB par fichier, 15 MB par requête) ;
- téléchargement protégé par les règles d'accès documents (rôle, type de
  document, action `TELECHARGER`).

---

## Configuration

Variables d'environnement (voir `.env.example`) :

| Variable | Description |
|---|---|
| `SPRING_PROFILES_ACTIVE` | Profil actif (`dev` par défaut ; `test`, `prod` disponibles) |
| `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_SSLMODE` | Connexion Neon (branche `production`) |
| `DB_USERNAME` / `DB_PASSWORD` | Identifiants Neon (branche `production`) |
| `DB_TEST_HOST` / `DB_TEST_PORT` / `DB_TEST_NAME` / `DB_TEST_SSLMODE` | Connexion Neon (branche `test`) |
| `DB_TEST_USERNAME` / `DB_TEST_PASSWORD` | Identifiants Neon (branche `test`) |
| `SERVER_PORT` | Port HTTP (`8080` par défaut) |
| `API_BIND_ADDRESS` / `API_PORT` | Adresse et port publiés de l'API en développement (`127.0.0.1:8080`) |
| `JWT_SECRET` | Secret de signature JWT (**obligatoire**) |
| `JWT_EXPIRATION_MINUTES` | Durée du JWT (`60` par défaut) |
| `MINIO_URL` / `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` / `MINIO_BUCKET` | Stockage objet Neon (S3) |
| `BSS_DOMAIN` / `ACME_EMAIL` | Domaine et email ACME pour Caddy |
| `CLOUDFLARE_TUNNEL_TOKEN` | Jeton du tunnel Cloudflare |

Profils Spring : `dev` (SQL affiché), `test`, `prod`. Tous se connectent à Neon.

---

## Docker

Une seule dépendance externe : **Neon** (base de données + stockage objet).
Aucun service PostgreSQL/MinIO local n'est lancé, ni en développement, ni en
production.

Fichiers :

| Fichier | Rôle |
|---|---|
| `docker-compose.yml` | Développement / exécution conteneurisée : service `api` seul, connecté à Neon via `.env`, port `API_BIND_ADDRESS:API_PORT` publié, healthcheck Actuator |
| `docker-compose.prod.yml` | Production : `api` (réseau interne `bss-internal`, aucun port publié) + `caddy` HTTPS (`80`/`443`) |
| `docker-compose.tunnel.yml` | Production alternative : `api` (réseau `bss-tunnel`, aucun port publié) + `cloudflared` |
| `Dockerfile` | Build multi-stage Maven → JRE 21 (avec `curl` pour les healthchecks), exécution en utilisateur non-root |
| `.env.example` | Modèle de variables d'environnement (`.env` ignoré par Git) |

### 1) Développement (API conteneurisée, base Neon)

```bash
cp .env.example .env   # renseigner les identifiants Neon + JWT + stockage objet
docker compose up -d --build
```

L'API est exposée sur `${API_BIND_ADDRESS:-127.0.0.1}:${API_PORT:-8080}` et se
connecte directement à la branche Neon `production`. Santé : `GET /actuator/health`.

### 2) Production — Caddy (HTTPS automatique)

```bash
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d --build
```

Seuls `80`/`443` sont exposés ; Caddy termine le TLS et proxifie vers `api:8080`
sur le réseau interne `bss-internal`. Renseigner `BSS_DOMAIN` et `ACME_EMAIL`.

### 3) Production — Cloudflare Tunnel (aucun port ouvert)

```bash
docker compose -f docker-compose.yml -f docker-compose.tunnel.yml up -d --build
```

Configurer dans Cloudflare le routage du domaine vers `http://api:8080` et fournir
`CLOUDFLARE_TUNNEL_TOKEN`.

### Vérifications

```bash
docker compose config --quiet
docker compose -f docker-compose.yml -f docker-compose.prod.yml config --quiet
docker compose -f docker-compose.yml -f docker-compose.tunnel.yml config --quiet
curl http://localhost:8080/actuator/health
```

---

## Lancement local

Prérequis : un fichier `.env` renseigné (identifiants Neon, `JWT_SECRET` et
stockage objet). Aucune base ni MinIO local n'est nécessaire.

1. Copier le modèle et renseigner les secrets :

   ```bash
   cp .env.example .env
   ```

2. Charger les variables puis lancer l'application :

   ```bash
   export $(grep -v '^#' .env | xargs)   # ou configurer .env dans l'IDE
   ./mvnw spring-boot:run
   ```

3. L'API écoute sur `http://localhost:8080` (surchargez `SERVER_PORT` si besoin).
   Santé : `GET /actuator/health`.

> Sur Windows PowerShell, chargez les variables via l'IDE ou un script, puis
> lancez `.\mvnw.cmd spring-boot:run`.

---

## Tests

Prérequis : accès à la branche Neon `test` et variables `DB_TEST_*`, `MINIO_*`,
`JWT_SECRET` chargées depuis `.env`. Aucun PostgreSQL/MinIO local.

```bash
# Test de chargement du contexte + validation Flyway/Hibernate
./mvnw test -Dtest=BssBackendApplicationTests

# Tests d'intégration bout-en-bout des modules A → F
./mvnw test -Dtest=ModulesIntegrationTests

# Vérification complète (tests + packaging)
./mvnw verify
```

`ModulesIntegrationTests` couvre : authentification/RBAC, inscription unifiée
(citoyen/entreprise/agent public), géographie et profils, services publics/procédures,
demandes d'agent public, assistance, documents (Neon Object Storage), règles d'accès,
CMS, audit, langues et notifications.

---

## CI/CD

Deux workflows GitHub Actions, exécutés **uniquement contre Neon** (aucun service
PostgreSQL/MinIO local dans les runners).

Secrets GitHub requis : `DB_TEST_HOST`, `DB_TEST_PORT`, `DB_TEST_NAME`,
`DB_TEST_USERNAME`, `DB_TEST_PASSWORD`, `DB_TEST_SSLMODE`, `MINIO_URL`,
`MINIO_ACCESS_KEY`, `MINIO_SECRET_KEY`, `MINIO_BUCKET`, `JWT_SECRET`.

### `.github/workflows/ci.yml` — Sécurité & Qualité
- **Gitleaks** : détection de secrets.
- **Build + tests** (`mvn -B clean verify`) sur JDK 21, directement contre la
  branche Neon `test` et le stockage objet Neon.
- Un step vérifie la présence des secrets Neon et échoue explicitement s'ils
  manquent.
- **OWASP Dependency-Check** (audit CVE, si `NVD_API_KEY` fourni).
- **SonarQube / SonarCloud** (si `SONAR_TOKEN` et `SONAR_HOST_URL` fournis).
- Déclenché sur `push` et `pull_request` vers `main` et `develop`.

### `.github/workflows/ci-et-auto-pr.yml` — Vérification & Auto PR
- Build, migrations Flyway et tests (`./mvnw verify`) sur JDK 21 contre Neon
  (branche `test`).
- Vérification préalable des secrets Neon.
- Tests d'intégration bout-en-bout des modules A → F.
- Création et fusion automatique des PR :
  - `dev-seth` / `dev-benisse` → `develop`
  - `develop` → `main`
- Nécessite le secret `AUTO_PR_TOKEN` (droits de création/fusion de PR).

---

## Workflow Git

Branches : `main`, `develop`, `dev-seth`, `dev-benisse`.

Flux : `dev-*` → `develop` → `main` (avec PR automatiques via la CI).

---

## Journal des réalisations

> Cette section est mise à jour à chaque nouveau point terminé.

### Fait

- [x] Initialisation du projet backend Spring Boot (Burundi Smart Service).
- [x] Configuration Maven / Java 21 / Spring Boot 4.2.0.
- [x] Mise en place de `docker-compose` (PostgreSQL 16 + PostGIS 3.4).
- [x] Configuration `application.yaml` avec profils `dev`, `test`, `prod`.
- [x] Intégration Flyway (`ddl-auto: validate`).
- [x] Création du schéma de base de données complet (migrations V1 → V12).
- [x] Couche JPA : entités et repositories pour tous les modules métier.
- [x] Énumérations métier (statuts, types, décisions, rôles, etc.).
- [x] Configuration sécurité : JWT, rôles/permissions, sessions, vérifications, mot de passe.
- [x] Configuration stockage MinIO.
- [x] Configuration Actuator (`health`, `info`).
- [x] Mise en place de la CI (Gitleaks, build/tests, OWASP, SonarQube).
- [x] Mise en place de la CI de vérification + auto-PR.
- [x] Correction de la configuration des workflows (syntaxe, permissions, versions d'actions).
- [x] Configuration Docker à deux niveaux (LAN `192.168.28.167` + Internet sécurisé).
- [x] Dockerfile multi-stage non-root, `.dockerignore` et `.env.example`.
- [x] Réseau Docker dédié `bss-net`, healthcheck Postgres, création de `bss_db_test`.
- [x] Reverse proxy Caddy (HTTPS) et option tunnel Cloudflare ; base jamais exposée sur Internet.
- [x] CI auto-PR : utilisation d'un token dédié `AUTO_PR_TOKEN`.
- [x] README actualisé (section « Lancement local » alignée sur Docker deux niveaux).
- [x] Couche services (logique métier) et couche controllers / DTO pour tous les modules.
- [x] Authentification et endpoints de sécurité (inscription, connexion, JWT, RBAC, sessions).
- [x] Implémentation complète des modules A → F :
  - A : sécurité, authentification, rôles/permissions ;
  - B : géographie, profils citoyen/entreprise, vérifications ;
  - C : services publics, procédures, étapes, exigences, informations officielles ;
  - D : inscription unifiée et demandes d'agent public, vérifications, décisions ;
  - E : assistance, messages, historique ;
  - F : documents (stockage objet), règles d'accès, CMS, audit, langues, notifications.
- [x] Service MinIO ajouté au `docker-compose` (image épinglée, healthcheck, volume, console `9001`).
- [x] Tests d'intégration bout-en-bout des modules A → F (`ModulesIntegrationTests`).
- [x] Tests de chargement du contexte Spring (`contextLoads`).
- [x] Validation runtime : Flyway V1 → V13, Hibernate `ddl-auto=validate`, stockage objet opérationnel.
- [x] `./mvnw verify` vert : 8 tests, 0 échec, JAR repackagé.
- [x] Correction de la publication CMS : `contenu_snapshot` JSONB mappé et sérialisé dans `CmsService`.
- [x] CI mise à jour (MinIO + variables `JWT_SECRET`, `MINIO_*`, `DB_*`) dans les deux workflows.
- [x] **Bascule complète vers Neon** : base principale (`production`), base de test (`test`)
  et stockage objet Neon (S3) ; suppression totale de PostgreSQL/PostGIS et MinIO locaux.
- [x] Réécriture des 3 fichiers Docker Compose (`api` seule + Caddy / Cloudflare Tunnel),
  suppression de l'override LAN et de l'init SQL local.
- [x] `application.yaml` sans aucun fallback local (`jdbc:postgresql://${DB_HOST}...`,
  `sslmode=require`), HikariCP adapté au serverless (`minimum-idle: 0`, `keepalive-time`).
- [x] Client S3/MinIO aligné sur Neon Object Storage (endpoint HTTPS externe,
  path-style, validation stricte des identifiants, création du bucket seulement s'il est absent).
- [x] CI (les deux workflows) et README alignés sur Neon ; plus aucun conteneur
  PostgreSQL/MinIO local dans les runners.
- [x] Validation réelle sans conteneur : `docker compose config` OK sur les 3 fichiers,
  `mvnw test` vert (8 tests) contre la branche Neon `test`, démarrage `spring-boot:run`
  avec healthcheck `UP`.
- [x] Alignement sur le cahier des charges Étudiant 1 : rôle `PUBLIC_AGENT` (« Agent public »),
  permissions et type de document renommés par la migration `V13`.
- [x] Inscription unifiée à 3 choix : `GET /api/auth/inscription/options` et
  `POST /api/auth/inscription` (citoyen, entreprise, agent public) ; les anciens endpoints
  `/inscription/citoyen` et `/inscription/entreprise` restent compatibles.
- [x] Validation des demandes d'agent public réservée à `SUPER_ADMINISTRATEUR`, avec
  interdiction d'auto-approbation ; test d'intégration dédié à l'inscription unifiée.
- [x] Profil entreprise étendu : activités, spécialités et zones d'intervention
  (`/api/entreprises/me/...`).
- [x] Workflow de vérification entreprise : création de demandes, attachement de
  documents, historique et décision (`/api/verifications-entreprises`).
- [x] Place de marché BSS Market : catégories, produits, images, favoris,
  signalements et modération (`/api/marche/**`).
- [x] Abonnements (formules `STARTER`/`BUSINESS`/`PREMIUM` + souscriptions).
- [x] Paiements : transactions, remboursements, webhooks et simulation Mobile Money
  Lumicash/Ecocash (idempotence via `reference_interne`).
- [x] Opportunités et candidatures, appels d'offres.
- [x] Profils professionnels, recommandations personnalisées, tableau de bord
  statistique et géolocalisation publique.
- [x] Migrations Flyway **V14 → V24** pour l'ensemble des modules complémentaires.
- [x] Documentation des endpoints via **OpenAPI/Swagger** (`springdoc-openapi`), avec
  autorisation des endpoints de documentation dans `SecurityConfig`.
- [x] Correction du conflit de démarrage des beans `EntrepriseController`
  (noms de beans distincts pour les modules `profil` et `entreprise`).
- [x] `.gitignore` complété (logs de crash JVM `hs_err_pid*.log`, `replay_pid*.log`).

### Changelog

| Date | Changement |
|---|---|
| 2026-12-03 | Configuration Docker deux niveaux (LAN `192.168.28.167` + Internet sécurisé) |
| 2026-12-03 | Image `bss-backend:local` validée (build multi-stage non-root) |
| 2026-12-03 | Auto-PR : passage à `AUTO_PR_TOKEN` |
| 2026-12-05 | Implémentation complète des modules A → F (services, controllers, DTO) |
| 2026-12-05 | Tests d'intégration A → F + `contextLoads` ; `./mvnw verify` vert (7 tests) |
| 2026-12-05 | Correction snapshot JSONB des versions CMS |
| 2026-12-05 | Service MinIO dans docker-compose et démarrage MinIO en CI |
| 2026-12-05 | Validation Flyway V1 → V12 + Hibernate validate sur PostgreSQL/PostGIS |
| 2026-12-07 | Bascule 100 % Neon (base `production`/`test` + stockage objet S3) ; suppression des services locaux |
| 2026-12-07 | Réécriture des 3 Docker Compose, Dockerfile (`curl`), MinioConfig et `application.yaml` |
| 2026-12-07 | CI et README alignés sur Neon ; tests (8/8) et démarrage validés contre Neon |
| 2026-12-07 | Migration `V13` : `ADMIN_PUBLIC` → `PUBLIC_AGENT` (Agent public), permissions et type de document alignés |
| 2026-12-07 | Inscription unifiée à 3 choix (`/options` + `POST /api/auth/inscription`) ; création de la demande d'agent public en `EN_ATTENTE` sans rôle |
| 2026-12-07 | Décision d'agent public réservée à `SUPER_ADMINISTRATEUR` + garde anti auto-approbation ; test d'intégration ajouté |
| 2026-12-09 | Modules complémentaires : entreprise étendue, vérification entreprise, BSS Market, abonnements, paiements, opportunités, appels d'offres, profils professionnels, recommandations, statistiques, géolocalisation |
| 2026-12-09 | Migrations Flyway `V14` → `V24` |
| 2026-12-09 | Documentation OpenAPI/Swagger (`springdoc-openapi` 2.8.6) et endpoints de documentation publics |
| 2026-12-09 | Correctif démarrage : conflit de beans `EntrepriseController` (noms distincts) |

### Prochaines étapes

- [ ] Tests unitaires ciblés (Mockito) et mesure de couverture.
- [ ] Jeu de données de démonstration (seed) pour les environnements de test.
- [ ] Observabilité avancée (métriques, tracing) et alerting.
- [ ] Durcissement production (rotation des secrets, sauvegardes, supervision du stockage Neon).
