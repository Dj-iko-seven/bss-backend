# bss-backend

API Backend Spring Boot de la plateforme **Burundi Smart Service (BSS)**.

Ce document retrace l'ensemble des réalisations du projet. Il est mis à jour à
chaque nouveau point/étape terminé (voir la section [Journal des réalisations](#journal-des-réalisations)).

---

## Sommaire

- [Stack technique](#stack-technique)
- [Architecture](#architecture)
- [Base de données](#base-de-données)
- [Sécurité](#sécurité)
- [Stockage des documents](#stockage-des-documents)
- [Configuration](#configuration)
- [Lancement local](#lancement-local)
- [CI/CD](#cicd)
- [Workflow Git](#workflow-git)
- [Journal des réalisations](#journal-des-réalisations)
- [Prochaines étapes](#prochaines-étapes)

---

## Stack technique

| Élément | Version / détail |
|---|---|
| Langage | Java 21 |
| Framework | Spring Boot 4.2.0 |
| Build | Maven (wrapper `mvnw` / `mvnw.cmd`) |
| Base de données | PostgreSQL 16 + PostGIS 3.4 (image `postgis/postgis:16-3.4-alpine`) |
| Migrations | Flyway |
| ORM | Spring Data JPA / Hibernate |
| Sécurité | Spring Security + JWT (`jjwt` 0.12.6) |
| Stockage objet | MinIO (`minio` 8.5.12) |
| Validation | Spring Boot Starter Validation |
| Monitoring | Spring Boot Actuator (`health`, `info`) |
| Outils | Lombok |

Dépendances principales (voir `pom.xml`) : `actuator`, `data-jpa`, `flyway`,
`security`, `validation`, `webmvc`, `postgresql`, `lombok`, `jjwt-api/impl/jackson`,
`minio`.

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
| `administrateur` | Demandes et profils d'administrateurs publics, vérifications, décisions |
| `assistance` | Demandes d'assistance, messages, pièces jointes, historique des statuts |
| `document` | Types de documents, documents, règles d'accès |
| `notification` | Notifications, préférences, modèles, envois, historique |
| `cms` | Pages, sections, cartes, médias, versions CMS |
| `audit` | Journaux d'activité, événements d'audit et de sécurité |
| `langue` | Langues, traductions, préférences de langue |
| `enums` | Énumérations métier (statuts, types, décisions, rôles, etc.) |

Chaque module suit la structure `entity/` + `repository/` (couche JPA).

---

## Base de données

Migrations Flyway dans `src/main/resources/db/migration` (V1 → V12) :

| Version | Contenu |
|---|---|
| `V1` | Extensions PostgreSQL (dont PostGIS) |
| `V2` | Structures communes |
| `V3` | Utilisateurs et sécurité (utilisateurs, rôles, permissions, sessions, vérifications, traductions, langues) |
| `V4` | Géographie et localisations (provinces, communes, zones, collines, localisations) |
| `V5` | Documents et règles d'accès |
| `V6` | Profils et compétences (citoyen, entreprise, spécialités, vérifications) |
| `V7` | Institutions et services publics (catégories, services, procédures, étapes, exigences, documents, horaires, contacts, informations officielles) |
| `V8` | Administrateurs publics (demandes, vérifications, décisions, documents, profils) |
| `V9` | Assistance et réclamations (demandes, messages, pièces jointes, historique) |
| `V10` | CMS — page d'accueil (pages, sections, cartes, médias, versions) |
| `V11` | Notifications (notifications, préférences, modèles, envois, historique) |
| `V12` | Audit et journaux (journaux d'activité, événements d'audit et de sécurité) |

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
- Monitoring Actuator limité à `health` et `info`.

---

## Stockage des documents

Stockage objet **MinIO** configuré via la section `bss.stockage.minio` :

- URL du serveur, `access-key`, `secret-key`, `bucket`.
- Upload multipart limité (10 MB par fichier, 15 MB par requête).

---

## Configuration

Variables d'environnement (avec valeurs par défaut entre parenthèses) :

| Variable | Description |
|---|---|
| `SPRING_PROFILES_ACTIVE` | Profil actif (`dev` par défaut ; `test`, `prod` disponibles) |
| `DB_URL` / `DB_HOST` / `DB_PORT` / `DB_NAME` | Connexion PostgreSQL |
| `DB_USERNAME` / `DB_PASSWORD` | Identifiants PostgreSQL |
| `DB_TEST_URL` / `DB_TEST_USERNAME` / `DB_TEST_PASSWORD` | Base de test |
| `SERVER_PORT` | Port HTTP (`8080` par défaut) |
| `JWT_SECRET` | Secret de signature JWT (**obligatoire**) |
| `JWT_EXPIRATION_MINUTES` | Durée du JWT (`60` par défaut) |
| `MINIO_URL` / `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` / `MINIO_BUCKET` | Stockage MinIO |
| `DB_PASSWORD` | Obligatoire pour `docker-compose` |

Profils Spring : `dev` (SQL affiché), `test`, `prod`.

---

## Docker : deux niveaux d'accès

Le projet fournit une configuration Docker à deux niveaux. La base n'est **jamais**
exposée sur Internet.

Fichiers :

| Fichier | Rôle |
|---|---|
| `docker-compose.yml` | Base : réseau `bss-net`, `postgres` (volume + healthcheck, **aucun port publié**) et `api` |
| `docker-compose.lan.yml` | Override **LAN** : publie Postgres `5432` et l'API `8080` sur l'adresse locale |
| `docker-compose.prod.yml` | Override **Internet** : Caddy HTTPS (`80`/`443`) en reverse proxy, aucun port DB |
| `docker-compose.tunnel.yml` | Override **Internet** alternatif : tunnel Cloudflare, aucun port publié |
| `Dockerfile` | Build multi-stage Maven → JRE 21, exécution en utilisateur non-root |
| `docker/initdb/` | Création initiale de `bss_db_test` |
| `.env.example` | Modèle de variables d'environnement (`.env` ignoré par git) |

### 1) Accès réseau local (LAN — `192.168.28.167`)

```bash
cp .env.example .env   # puis renseigner les secrets
docker compose -f docker-compose.yml -f docker-compose.lan.yml up -d --build
```

Avec `DB_BIND_ADDRESS=192.168.28.167` et `API_BIND_ADDRESS=192.168.28.167`, les
services sont accessibles sur le LAN :

- PostgreSQL : `192.168.28.167:5432` (bases `bss_db` et `bss_db_test`)
- API : `http://192.168.28.167:8080`

En mono-machine, mettre les deux adresses à `127.0.0.1`.

### 2) Accès Internet sécurisé

**Option A — Caddy (HTTPS automatique), recommandé si un domaine pointe vers le serveur :**

```bash
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d --build
```

Seuls `80`/`443` sont exposés ; Caddy termine le TLS et proxifie vers `api:8080`.
Renseigner `BSS_DOMAIN` et `ACME_EMAIL` dans `.env`.

**Option B — Cloudflare Tunnel (aucun port ouvert) :**

```bash
docker compose -f docker-compose.yml -f docker-compose.tunnel.yml up -d --build
```

Configurer dans Cloudflare le routage du domaine vers `http://api:8080` et fournir
`CLOUDFLARE_TUNNEL_TOKEN`.

### Vérifications

```bash
docker compose -f docker-compose.yml -f docker-compose.lan.yml config   # validation
docker compose -f docker-compose.yml -f docker-compose.lan.yml ps
# PostGIS présent + base de test
docker exec -it bss-postgres psql -U bss_user -d bss_db -c "SELECT PostGIS_Version();"
docker exec -it bss-postgres psql -U bss_user -d bss_db_test -c "SELECT 1;"
# Santé API
curl http://192.168.28.167:8080/actuator/health
# Le port DB ne doit PAS répondre depuis Internet :
# Test-NetConnection <IP_PUBLIQUE> -Port 5432   (doit échouer)
```

## Lancement local

1. Copier le modèle d'environnement et renseigner les secrets :

   ```bash
   cp .env.example .env
   ```

2. Démarrer la base via l'override LAN (en mono-machine, mettre
   `DB_BIND_ADDRESS=127.0.0.1` pour exposer Postgres sur `127.0.0.1:5432`) :

   ```bash
   docker compose -f docker-compose.yml -f docker-compose.lan.yml up -d postgres
   ```

   > Sans l'override LAN, le service `postgres` n'expose aucun port sur l'hôte : il
   > n'est joignable que dans le réseau `bss-net` (cas du déploiement Internet).

3. Lancer l'application en local (IDE / Maven) :

   ```bash
   ./mvnw spring-boot:run
   ```

4. L'API écoute sur `http://localhost:8080`. Santé : `GET /actuator/health`.

Ports par défaut : PostgreSQL `5432` et API `8080` (via `docker-compose.lan.yml`).
Dans le réseau Docker, l'API joint la base via l'hôte `postgres:5432`.

---

## CI/CD

Deux workflows GitHub Actions :

### `.github/workflows/ci.yml` — Sécurité & Qualité
- **Gitleaks** : détection de secrets.
- **Build + tests** (`mvn -B clean verify`) sur JDK 21 avec service PostgreSQL/PostGIS.
- **OWASP Dependency-Check** (audit CVE, si `NVD_API_KEY` fourni).
- **SonarQube / SonarCloud** (si `SONAR_TOKEN` et `SONAR_HOST_URL` fournis).
- Déclenché sur `push` et `pull_request` vers `main` et `develop`.

### `.github/workflows/ci-et-auto-pr.yml` — Vérification & Auto PR
- Build, migrations Flyway et tests (`./mvnw verify`) sur JDK 21.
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

### Changelog

| Date | Changement |
|---|---|
| 2026-12-03 | Configuration Docker deux niveaux (LAN `192.168.28.167` + Internet sécurisé) |
| 2026-12-03 | Image `bss-backend:local` validée (build multi-stage non-root) |
| 2026-12-03 | Auto-PR : passage à `AUTO_PR_TOKEN` |

### Prochaines étapes

- [ ] Couche services (logique métier).
- [ ] Couche controllers / API REST.
- [ ] Authentification et endpoints de sécurité.
- [ ] Tests unitaires et d'intégration par module.
- [ ] Documentation des endpoints (OpenAPI/Swagger).
