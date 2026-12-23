# INVENTAIRE COMPLET DES API REST — Burundi Smart Service (BSS)

> Périmètre : backend Spring Boot `bss-backend`. Analyse statique des contrôleurs, services, DTO, repositories, `SecurityConfig`, `JwtAuthenticationFilter`, `JwtService`, `GlobalExceptionHandler`, `OpenApiConfig`, `application.yaml`, migrations Flyway et tests.
> Résultat : **39 contrôleurs REST**, **251 endpoints détectés**.
> Date de l’audit : 2026-12-16.
> Aucun fichier applicatif n’a été créé, supprimé ou modifié pour cet audit ; seul ce rapport est produit.

---

## 1. Conventions de lecture

### 1.1 Rôles

| Code utilisé dans les tableaux | Signification dans le backend |
|---|---|
| `PUBLIC` | Endpoint `permitAll` ou `GET /api/public/**` : JWT non requis. |
| `MULTIPLE` | Tout utilisateur authentifié (`isAuthenticated()` ou route non `permitAll` sans restriction de rôle). |
| `CITOYEN` | `@PreAuthorize("hasRole('CITOYEN')")`. |
| `ENTREPRISE` | `@PreAuthorize("hasRole('ENTREPRISE')")`. |
| `ADMIN_PUB` | `@PreAuthorize("hasRole('PUBLIC_AGENT')")` ou autorité réservée aux agents publics. |
| `SUPER_ADMIN` | `@PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")`. |
| `AUTHORITÉ:x` | Contrôle par autorité fine (`hasAuthority('x')`) ; plusieurs rôles peuvent la posséder selon la base. |
| `MULTIPLE/RÔLES` | Plusieurs rôles ou combinaison rôle + autorité ; voir détail dans la note du endpoint. |

### 1.2 Statut

| Catégorie | Sens |
|---|---|
| `OK` | API développée et opérationnelle d’après le code statique. |
| `PROB` | API développée mais avec un problème : entité JPA exposée, sécurité incohérente, contrôle d’accès faible, endpoint « public » mais JWT requis, doublon fonctionnel, webhook non sécurisé, etc. |
| `NON_DEV` | Fonctionnalité absente ou incomplète : aucun contrôleur, stub, endpoint manquant. Aucun `TODO/FIXME/NotImplemented` explicite détecté dans `src/main/java`. |

### 1.3 JWT

- `Oui` : `Authorization: Bearer <token>` obligatoire (règle par défaut `anyRequest().authenticated()` ou `@PreAuthorize`).
- `Non` : endpoint dans `permitAll` : auth publique, webhooks, Swagger, actuator, `GET /api/public/**`.

### 1.4 Codes HTTP

Les codes listés sont ceux déductibles du code : `@ResponseStatus`, `ResponseStatusException`, `GlobalExceptionHandler`, validation Jakarta, sécurité Spring. Les erreurs 401/403 proviennent aussi des handlers de sécurité.

### 1.5 Schémas JSON réutilisés

```json
MessageResponse = { "message": "string" }
ErreurResponse  = { "horodatage": "instant", "statut": 400, "erreur": "Bad Request", "message": "string", "chemin": "/api/...", "details": { "champ": "message" } }
UtilisateurReponse = { "id": 1, "referencePublique": "uuid", "email": "string", "telephone": "string", "statutCompte": "ACTIF", "roles": ["ROLE"], "emailVerifie": true, "telephoneVerifie": false, "codeLangue": "FR", "dateCreation": "instant" }
JetonReponse = { "jeton": "jwt", "type": "Bearer", "expiresDansSecondes": 3600, "utilisateur": UtilisateurReponse }
SessionReponse = { "id": 1, "adresseIp": "string", "appareil": "string", "dateCreation": "instant", "dateExpiration": "instant" }
RoleReponse = { "id": 1, "code": "string", "libelle": "string", "description": "string", "permissions": [] }
PermissionReponse = { "id": 1, "code": "string", "libelle": "string", "module": "string" }
ProfilCitoyenReponse = { "id": 1, "utilisateurId": 1, "email": "string", "prenom": "string", "nom": "string", "telephone": "string", "dateNaissance": "date", "provinceId": 1, "communeId": 1, "zoneId": 1, "collineId": 1, "documentPhotoProfilId": 1, "dateCreation": "instant", "dateModification": "instant" }
ProfilEntrepriseReponse = { "id": 1, "utilisateurId": 1, "email": "string", "nomOfficiel": "string", "nomCommercial": "string", "numeroEnregistrement": "string", "identifiantFiscal": "string", "descriptionActivite": "string", "telephoneEntreprise": "string", "emailEntreprise": "string", "adresse": "string", "localisationId": 1, "statutVerification": "EN_ATTENTE", "documentLogoId": 1, "dateCreation": "instant", "dateModification": "instant" }
EntrepriseResponse = { "id": 1, "utilisateurId": 1, "nomOfficiel": "string", "nomCommercial": "string", "numeroEnregistrement": "string", "identifiantFiscal": "string", "descriptionActivite": "string", "telephoneEntreprise": "string", "emailEntreprise": "string", "adresse": "string", "localisationId": 1, "statutVerification": "EN_ATTENTE", "documentLogoId": 1, "estSupprime": false, "dateCreation": "instant", "dateModification": "instant" }
ServiceReponse = { "id": 1, "institutionId": 1, "institutionNom": "string", "categorieId": 1, "categorieLibelle": "string", "nom": "string", "description": "string", "conditionsAcces": "string", "cout": 0, "devise": "FBu", "localisationId": 1, "lienOfficiel": "string", "statut": "PUBLIE", "datePublication": "instant", "dateCreation": "instant", "dateModification": "instant" }
ServiceDetailReponse = { "service": ServiceReponse, "procedures": [], "horaires": [], "contacts": [] }
ProcedureReponse = { "id": 1, "serviceId": 1, "titre": "string", "description": "string", "delaiTraitement": "string", "cout": 0, "devise": "FBu", "statut": "BROUILLON", "dateCreation": "instant", "dateModification": "instant" }
ProcedureDetailReponse = { "procedure": ProcedureReponse, "etapes": [], "exigences": [], "documents": [] }
InformationReponse = { "id": 1, "institutionId": 1, "institutionNom": "string", "titre": "string", "contenu": "string", "typeInformation": "string", "datePublication": "instant", "statut": "PUBLIE", "auteurUtilisateurId": 1, "dateCreation": "instant", "dateModification": "instant" }
InstitutionReponse = { "id": 1, "nomOfficiel": "string", "typeInstitution": "string", "ministereRattachement": "string", "adresse": "string", "provinceId": 1, "communeId": 1, "localisationId": 1, "telephone": "string", "adresseEmail": "string", "statut": "ACTIF", "dateCreation": "instant", "dateModification": "instant" }
DemandeReponse = { "id": 1, "reference": "string", "utilisateurId": 1, "utilisateurEmail": "string", "institutionId": 1, "institutionNom": "string", "typeDemande": "string", "titre": "string", "description": "string", "statut": "EN_ATTENTE", "dateCloture": null, "dateCreation": "instant", "dateModification": "instant" }
DetailDemandeReponse = { "demande": DemandeReponse, "messages": [], "piecesJointes": [], "historique": [] }
DocumentReponse = { "id": 1, "proprietaireUtilisateurId": 1, "typeDocumentId": 1, "typeDocumentCode": "string", "nomOriginal": "string", "typeMime": "string", "taille": 1, "empreinteSha256": "string", "statut": "DISPONIBLE", "statutAntivirus": "SAIN", "dateDepot": "instant", "dateCreation": "instant" }
NotificationReponse = { "id": 1, "type": "string", "titre": "string", "message": "string", "canal": "string", "statut": "ENVOYE", "dateCreation": "instant", "dateEnvoi": "instant", "dateLecture": null }
TransactionPaiement = { "id": 1, "referenceInterne": "TXN-...", "referenceExterne": "string", "utilisateur": {}, "souscription": {}, "montant": 10000, "devise": "FBu", "prestataire": "LUMICASH", "statut": "PENDING", "payloadWebhook": "string", "dateCreation": "instant", "dateModification": "instant" }
SimulationTransaction = { "id": 1, "orderId": 1, "reference": "TXN-...", "provider": "LUMICASH", "phoneNumber": "257...", "amount": 10000, "status": "PENDING", "createdAt": "instant", "updatedAt": "instant" }
Souscription = { "id": 1, "utilisateur": {}, "formule": {}, "statut": "EN_ATTENTE", "dateDebut": null, "dateFin": null, "dateCreation": "instant", "dateModification": "instant" }
FormuleAbonnement = { "id": 1, "code": "STARTER", "libelle": "string", "prixMensuel": 10000, "devise": "FBu", "dureeJours": 30, "quotaProduits": 5, "description": "string", "actif": true }
PageReponse = { "id": 1, "code": "string", "titre": "string", "statut": "PUBLIE", "datePublication": "instant", "dateCreation": "instant", "dateModification": "instant" }
PageDetailReponse = { "page": PageReponse, "sections": [] }
```

---

## 2. Synthèse

| Catégorie | Nombre | Commentaire |
|---|---:|---|
| API opérationnelles (`OK`) | 165 environ | CRUD, lecture publique, profils, services, assistance, notifications, RBAC, auth, paiement interne avec réserves mineures. |
| API développées avec problèmes (`PROB`) | 86 environ | Entités JPA exposées, endpoints « publics » mais protégés par JWT, `/me` simulation non filtré, confirmation paiement non protégée, webhooks faibles, doublons fonctionnels. |
| API non développées / incomplètes (`NON_DEV`) | 0 endpoint explicite | Aucun stub `TODO/FIXME/NotImplemented`. Fonctionnalités manquantes : contrôleur `profilprofessionnel`, restauration version CMS, listing admin des demandes de vérification entreprise, intégration `Order` réelle absente. |

### Problèmes transversaux prioritaires

1. **Sécurité** : `confirmation SUCCESS` paiement exposée à tout authentifié ; `/api/payments/me` ne filtre pas par utilisateur ; webhook simulation sans signature ; webhook paiement ne vérifie secret/HMAC que si variables d’environnement présentes.
2. **Contrat de réponse** : plusieurs endpoints renvoient des entités JPA au lieu de DTO : favoris, signalements, décisions modération, candidatures, recommandations, abonnements, transactions, géolocalisation. Risque LazyInitializationException et fuite de champs.
3. **Cohérence publique/privée** : les Swagger disent « public » pour `/api/marche/produits`, `/api/marche/categories`, `/api/opportunites`, `/api/appels-offres`, mais `SecurityConfig` n’autorise que `GET /api/public/**`.
4. **Doublons** : `/api/entreprises/moi` vs `/api/entreprises/me`, deux workflows de vérification entreprise, `/api/geographie` vs `/api/geolocalisation`, `/api/assistance/demandes` vs `/api/demandes-administratives`, deux flux de paiement.
5. **Erreurs** : deux formats JSON d’erreur (401/403 manuels vs `ErreurResponse`).
6. **CORS** : `allowedOriginPatterns=*` trop permissif en production.
7. **Swagger** :.security requirement JWT globale appliquée même aux endpoints publics.

---

## 3. Configuration transverse

### 3.1 CORS

Fichier : `src/main/java/bi/bss/backend/config/SecurityConfig.java:61-71`

```yaml
allowedOriginPatterns: ["*"]
allowedMethods: [GET, POST, PUT, PATCH, DELETE, OPTIONS]
allowedHeaders: ["*"]
exposedHeaders: [Authorization, Content-Disposition]
mapping: /**
allowCredentials: non défini -> false par défaut Spring
activation: .cors(Customizer.withDefaults()) SecurityConfig.java:42
```

Aucun `@CrossOrigin`, `WebMvcConfigurer.addCorsMappings` ou `CorsFilter` supplémentaire détecté.

### 3.2 Gestion des erreurs

Fichier : `src/main/java/bi/bss/backend/common/exception/GlobalExceptionHandler.java:22-109`, record `ErreurResponse.java:6-13`.

| Exception | Statut |
|---|---:|
| `RessourceNotFoundException` | 404 |
| `ConflitException` | 409 |
| `AccesRefuseException`, `AccessDeniedException` | 403 |
| `AuthenticationException` | 401 |
| `RegleMetierException`, `IllegalArgumentException`, validation | 400 |
| `AsyncRequestTimeoutException`, `DataAccessResourceFailureException` | 503 |
| `Exception` | 500 |

Écarts :
- 401 : `RestAuthenticationEntryPoint.java:20-28` renvoie `{"statut":401,"erreur":"Non authentifie","message":"..."}`.
- 403 : `RestAccessDeniedHandler.java:20-28` renvoie `{"statut":403,"erreur":"Acces refuse","message":"..."}`.

### 3.3 Sécurité JWT

Fichiers :
- `config/SecurityConfig.java:38-59`
- `securite/security/JwtAuthenticationFilter.java:21-65`
- `securite/security/JwtService.java:20-68`
- `config/JwtProperties.java:5-7`
- `securite/service/SessionService.java:24-87`

Points clés :
- CSRF désactivé, sessions `STATELESS`, formLogin/httpBasic désactivés.
- Filtre JWT avant `UsernamePasswordAuthenticationFilter`.
- Bearer token HS256 ; claims `sub`, `jti`, `email`, `roles`, `permissions`, `iat`, `exp`.
- Session active vérifiée en DB via `jti` haché SHA-256.
- `@EnableMethodSecurity` actif.

Endpoints publics (`SecurityConfig.java:47-52`) :
```text
/api/auth/inscription, /api/auth/inscription/**, /api/auth/connexion,
/api/auth/mot-de-passe/**, /api/auth/deconnexion
POST /api/webhooks/payment, POST /api/paiements/webhook
/actuator/health, /actuator/health/**, /actuator/info, /actuator/prometheus
/swagger-ui/**, /swagger-ui.html, /v3/api-docs/**
GET /api/public/**
```

### 3.4 Swagger / OpenAPI

Fichier : `src/main/java/bi/bss/backend/config/OpenApiConfig.java:20-103`, dépendance `springdoc-openapi-starter-webmvc-ui:2.8.6` (`pom.xml:81-85`).

- UI : `/swagger-ui.html`
- Spec : `/v3/api-docs`
- Schéma : `bearerAuth` HTTP bearer JWT.
- `OperationCustomizer` : retagging automatique par module et summary par défaut.
- Lacunes : sécurité globale appliquée à toutes les opérations, tags avec caractères corrompus (`GǸographie`, etc.), annotations `@Operation` hétérogènes.

### 3.5 PostgreSQL

Fichier : `src/main/resources/application.yaml:10-52`.

```yaml
url: jdbc:postgresql://${DB_HOST}:${DB_PORT:5432}/${DB_NAME:bss_db}?sslmode=${DB_SSLMODE:require}
driver: org.postgresql.Driver
ddl-auto: validate
open-in-view: false
flyway:
  enabled: true
  locations: classpath:db/migration
  validate-on-migrate: true
  baseline-on-migrate: false
```

Migrations présentes : `V1__...` à `V24__add_reference_interne_to_transactions_paiement.sql`.
Tests : `BssBackendApplicationTests.java` et `ModulesIntegrationTests.java` (`@SpringBootTest(RANDOM_PORT)`, profil `test`).

---

## 4. Tableau récapitulatif des 251 endpoints

> Les URL sont la concaténation du `@RequestMapping` de classe et du mapping de méthode. Les paramètres `principal` sont obtenus depuis le JWT via `@AuthenticationPrincipal UtilisateurPrincipal` ou `SecuriteUtils`.

### 4.1 Authentification et sécurité

| Module | Méth. | URL exacte | Contrôleur | Rôle | JWT | Paramètres | Requête JSON | Réponse JSON | Codes | Statut |
|---|---|---|---|---|---|---|---|---|---|---|
| securite | POST | `/api/auth/inscription/citoyen` | `AuthController` | PUBLIC | Non | body | `{email,motDePasse,prenom,nom,telephone?,dateNaissance?,provinceId?,communeId?,zoneId?,collineId?,codeLangue?}` | `UtilisateurReponse` | 201,400,409,500 | OK |
| securite | POST | `/api/auth/inscription/entreprise` | `AuthController` | PUBLIC | Non | body | `{email,motDePasse,nomOfficiel,nomCommercial?,numeroEnregistrement?,identifiantFiscal?,telephone?,adresse?,codeLangue?}` | `UtilisateurReponse` | 201,400,409,500 | OK |
| securite | GET | `/api/auth/inscription/options` | `AuthController` | PUBLIC | Non | - | - | `[{type,libelle}]` | 200,500 | OK |
| securite | POST | `/api/auth/inscription` | `AuthController` | PUBLIC | Non | body | `{typeCompte,citoyen?,entreprise?,agentPublic?}` | `{utilisateur,demandeId?,statutDemande?}` | 201,400,404,409,500 | OK |
| securite | POST | `/api/auth/connexion` | `AuthController` | PUBLIC | Non | body, HttpServletRequest | `{email,motDePasse}` | `JetonReponse` | 200,400,401,403,500 | OK |
| securite | POST | `/api/auth/deconnexion` | `AuthController` | PUBLIC | Non | HttpServletRequest | - | `MessageResponse` | 200,500 | OK |
| securite | GET | `/api/auth/moi` | `AuthController` | MULTIPLE | Oui | - | - | `UtilisateurReponse` | 200,401,404,500 | OK |
| securite | PUT | `/api/auth/moi` | `AuthController` | MULTIPLE | Oui | body | `{telephone?,codeLangue?}` | `UtilisateurReponse` | 200,400,401,404,500 | OK |
| securite | PUT | `/api/auth/mot-de-passe` | `AuthController` | MULTIPLE | Oui | body | `{ancienMotDePasse,nouveauMotDePasse}` | `MessageResponse` | 200,400,401,500 | OK |
| securite | POST | `/api/auth/mot-de-passe/oublie` | `AuthController` | PUBLIC | Non | body | `{email}` | `MessageResponse` | 200,400,500 | PROB |
| securite | POST | `/api/auth/mot-de-passe/reinitialiser` | `AuthController` | PUBLIC | Non | body | `{jeton,nouveauMotDePasse}` | `MessageResponse` | 200,400,500 | OK |
| securite | POST | `/api/auth/verification/email/demander` | `AuthController` | MULTIPLE | Oui | - | - | `MessageResponse` | 200,401,500 | PROB |
| securite | POST | `/api/auth/verification/email/confirmer` | `AuthController` | MULTIPLE | Oui | body | `{code}` | `MessageResponse` | 200,400,401,500 | OK |
| securite | POST | `/api/auth/verification/telephone/demander` | `AuthController` | MULTIPLE | Oui | - | - | `MessageResponse` | 200,400,401,500 | PROB |
| securite | POST | `/api/auth/verification/telephone/confirmer` | `AuthController` | MULTIPLE | Oui | body | `{code}` | `MessageResponse` | 200,400,401,500 | OK |
| securite | GET | `/api/auth/sessions` | `AuthController` | MULTIPLE | Oui | - | - | `[SessionReponse]` | 200,401,500 | OK |
| securite | DELETE | `/api/auth/sessions/{id}` | `AuthController` | MULTIPLE | Oui | path `id` | - | `MessageResponse` | 200,401,404,500 | OK |
| securite | GET | `/api/roles` | `RbacController` | SUPER_ADMIN | Oui | - | - | `[RoleReponse]` | 200,401,403,500 | PROB |
| securite | GET | `/api/permissions` | `RbacController` | SUPER_ADMIN | Oui | - | - | `[PermissionReponse]` | 200,401,403,500 | OK |
| securite | PUT | `/api/roles/{id}/permissions` | `RbacController` | `AUTHORITÉ:ROLE_MODIFIER` | Oui | path `id`, body | `{permissions:["CODE"]}` | `RoleReponse` | 200,400,401,403,404,500 | PROB |
| securite | GET | `/api/utilisateurs` | `UtilisateurController` | `AUTHORITÉ:UTILISATEUR_CONSULTER` | Oui | query `statut?`,`recherche?` | - | `[UtilisateurReponse]` | 200,401,403,500 | OK |
| securite | GET | `/api/utilisateurs/{id}` | `UtilisateurController` | `AUTHORITÉ:UTILISATEUR_CONSULTER` | Oui | path `id` | - | `UtilisateurReponse` | 200,401,403,404,500 | OK |
| securite | PATCH | `/api/utilisateurs/{id}/statut` | `UtilisateurController` | `AUTHORITÉ:UTILISATEUR_SUSPENDRE` | Oui | path `id`, body | `{statut:"ACTIF|SUSPENDU"}` | `UtilisateurReponse` | 200,400,401,403,404,500 | PROB |
| securite | DELETE | `/api/utilisateurs/{id}` | `UtilisateurController` | `AUTHORITÉ:UTILISATEUR_MODIFIER` | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |

Notes :
- `mot-de-passe/oublie`, `verification/email/demander`, `verification/telephone/demander` : codes/OTP journalisés côté serveur ; à brancher sur un service d’envoi réel.
- `/api/roles` retaggé automatiquement pourrait écraser le tag personnalisé ;RBAC asymétrique : lecture SUPER_ADMIN, écriture autorité `ROLE_MODIFIER`.
- `/api/utilisateurs/{id}/statut` : l’annotation lue autorise `UTILISATEUR_CONSULTER` pour une modification de statut ; à vérifier/corriger côté backend.

### 4.2 Profils, entreprises, administration publique, vérification, audit

| Module | Méth. | URL exacte | Contrôleur | Rôle | JWT | Paramètres | Requête JSON | Réponse JSON | Codes | Statut |
|---|---|---|---|---|---|---|---|---|---|---|
| profil | GET | `/api/citoyens/moi` | `CitoyenController` | CITOYEN | Oui | - | - | `ProfilCitoyenReponse` | 200,401,403,404,500 | OK |
| profil | PUT | `/api/citoyens/moi` | `CitoyenController` | CITOYEN | Oui | body | `ProfilCitoyenRequete` | `ProfilCitoyenReponse` | 200,400,401,403,404,500 | OK |
| profil | PUT | `/api/citoyens/moi/localisation` | `CitoyenController` | CITOYEN | Oui | body | `{provinceId?,communeId?,zoneId?,collineId?}` | `ProfilCitoyenReponse` | 200,400,401,403,404,500 | OK |
| profil | GET | `/api/citoyens/moi/competences` | `CitoyenController` | CITOYEN | Oui | - | - | `[{id,libelle,niveau}]` | 200,401,403,500 | OK |
| profil | POST | `/api/citoyens/moi/competences` | `CitoyenController` | CITOYEN | Oui | body | `{libelle,niveau?}` | `{id,libelle,niveau}` | 201,400,401,403,500 | OK |
| profil | PUT | `/api/citoyens/moi/competences/{id}` | `CitoyenController` | CITOYEN | Oui | path `id`, body | `{libelle,niveau?}` | `{id,libelle,niveau}` | 200,400,401,403,404,500 | OK |
| profil | DELETE | `/api/citoyens/moi/competences/{id}` | `CitoyenController` | CITOYEN | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| profil | GET | `/api/citoyens/moi/specialites` | `CitoyenController` | CITOYEN | Oui | - | - | `[{id,specialiteId,libelle}]` | 200,401,403,404,500 | OK |
| profil | POST | `/api/citoyens/moi/specialites` | `CitoyenController` | CITOYEN | Oui | body | `{specialiteId}` | `{id,specialiteId,libelle}` | 201,400,401,403,404,409,500 | OK |
| profil | DELETE | `/api/citoyens/moi/specialites/{id}` | `CitoyenController` | CITOYEN | Oui | path `id` association | - | `MessageResponse` | 200,401,403,404,500 | OK |
| profil | GET | `/api/citoyens` | `CitoyenController` | `AUTHORITÉ:CITOYEN_PROFIL_GERER` ou `UTILISATEUR_CONSULTER` | Oui | - | - | `[ProfilCitoyenReponse]` | 200,401,403,500 | PROB |
| profil | GET | `/api/citoyens/{id}` | `CitoyenController` | `AUTHORITÉ:CITOYEN_PROFIL_GERER` ou `UTILISATEUR_CONSULTER` | Oui | path `id` | - | `ProfilCitoyenReponse` | 200,401,403,404,500 | OK |
| profil | GET | `/api/entreprises/moi` | `profil.controller.EntrepriseController` | ENTREPRISE | Oui | - | - | `ProfilEntrepriseReponse` | 200,401,403,404,500 | PROB |
| profil | PUT | `/api/entreprises/moi` | `profil.controller.EntrepriseController` | ENTREPRISE | Oui | body | `{nomOfficiel,nomCommercial?,numeroEnregistrement?,identifiantFiscal?,descriptionActivite?,telephoneEntreprise?,emailEntreprise?,adresse?,localisationId?,documentLogoId?}` | `ProfilEntrepriseReponse` | 200,400,401,403,404,500 | OK |
| profil | GET | `/api/entreprises` | `profil.controller.EntrepriseController` | `AUTHORITÉ:INSTITUTION_GERER` ou `UTILISATEUR_CONSULTER` | Oui | query `statut?` | - | `[ProfilEntrepriseReponse]` | 200,401,403,500 | OK |
| profil | GET | `/api/entreprises/{id}` | `profil.controller.EntrepriseController` | `AUTHORITÉ:INSTITUTION_GERER` ou `UTILISATEUR_CONSULTER` | Oui | path `id` | - | `ProfilEntrepriseReponse` | 200,401,403,404,500 | OK |
| profil | POST | `/api/entreprises/{id}/verifications` | `profil.controller.EntrepriseController` | `AUTHORITÉ:PUBLIC_AGENT_VALIDER` ou `UTILISATEUR_MODIFIER` | Oui | path `id`, body | `{resultat,observations?}` | `ProfilEntrepriseReponse` | 200,400,401,403,404,500 | PROB |
| profil | POST | `/api/entreprises/{id}/decisions` | `profil.controller.EntrepriseController` | `AUTHORITÉ:PUBLIC_AGENT_VALIDER` ou `UTILISATEUR_MODIFIER` | Oui | path `id`, body | `{decision,motif?}` | `ProfilEntrepriseReponse` | 200,400,401,403,404,500 | PROB |
| profil | GET | `/api/public/specialites` | `SpecialiteController` | PUBLIC | Non | - | - | `[{id,libelle,description}]` | 200,500 | OK |
| profil | POST | `/api/specialites` | `SpecialiteController` | SUPER_ADMIN | Oui | body | `{libelle,description?}` | `{id,libelle,description}` | 201,400,401,403,500 | PROB |
| entreprise | GET | `/api/entreprises/me` | `entreprise.controller.EntrepriseController` | ENTREPRISE ou SUPER_ADMIN | Oui | principal | - | `EntrepriseResponse` | 200,401,403,404,500 | PROB |
| entreprise | PUT | `/api/entreprises/me` | `entreprise.controller.EntrepriseController` | ENTREPRISE | Oui | principal, body | `{nomOfficiel,nomCommercial?,numeroEnregistrement?,identifiantFiscal?,descriptionActivite?,telephoneEntreprise?,emailEntreprise?,adresse?,localisationId?}` | `EntrepriseResponse` | 200,400,401,403,404,500 | PROB |
| entreprise | GET | `/api/entreprises/me/activites` | `entreprise.controller.EntrepriseController` | ENTREPRISE | Oui | principal | - | `[{id,libelle,description,secteurActiviteId,secteurActiviteLibelle,dateCreation}]` | 200,401,403,404,500 | OK |
| entreprise | POST | `/api/entreprises/me/activites` | `entreprise.controller.EntrepriseController` | ENTREPRISE | Oui | principal, body | `{libelle,description?,secteurActiviteId?}` | `{id,libelle,description,...}` | 201,400,401,403,404,500 | OK |
| entreprise | DELETE | `/api/entreprises/me/activites/{id}` | `entreprise.controller.EntrepriseController` | ENTREPRISE | Oui | principal, path `id` | - | 204 vide | 204,401,403,404,500 | OK |
| entreprise | GET | `/api/entreprises/me/specialites` | `entreprise.controller.EntrepriseController` | ENTREPRISE | Oui | principal | - | `[{id,libelle,dateCreation}]` | 200,401,403,404,500 | OK |
| entreprise | POST | `/api/entreprises/me/specialites` | `entreprise.controller.EntrepriseController` | ENTREPRISE | Oui | principal, body | `{libelle}` | `{id,libelle,dateCreation}` | 201,400,401,403,404,409,500 | OK |
| entreprise | DELETE | `/api/entreprises/me/specialites/{id}` | `entreprise.controller.EntrepriseController` | ENTREPRISE | Oui | principal, path `id` | - | 204 vide | 204,401,403,404,500 | OK |
| entreprise | GET | `/api/entreprises/me/zones-intervention` | `entreprise.controller.EntrepriseController` | ENTREPRISE | Oui | principal | - | `[{id,provinceId,communeId,libelleZone,dateCreation}]` | 200,401,403,404,500 | OK |
| entreprise | POST | `/api/entreprises/me/zones-intervention` | `entreprise.controller.EntrepriseController` | ENTREPRISE | Oui | principal, body | `{provinceId?,communeId?,libelleZone?}` | `{id,provinceId,communeId,libelleZone,dateCreation}` | 201,400,401,403,404,500 | OK |
| entreprise | DELETE | `/api/entreprises/me/zones-intervention/{id}` | `entreprise.controller.EntrepriseController` | ENTREPRISE | Oui | principal, path `id` | - | 204 vide | 204,401,403,404,500 | OK |
| administrateur | POST | `/api/admin-public/demandes` | `AdministrateurPublicController` | MULTIPLE | Oui | body | `{institutionId,fonction,serviceDepartement?,telephoneProfessionnel?,emailProfessionnel?,responsabilites?}` | `DemandeAdminPublicReponse` | 201,400,401,404,409,500 | OK |
| administrateur | GET | `/api/admin-public/demandes/moi` | `AdministrateurPublicController` | MULTIPLE | Oui | - | - | `[DemandeAdminPublicReponse]` | 200,401,500 | OK |
| administrateur | GET | `/api/admin-public/demandes/moi/{id}/documents` | `AdministrateurPublicController` | MULTIPLE | Oui | path `id` | - | `[{id,demandeId,documentId,typeJustificatif}]` | 200,401,404,500 | PROB |
| administrateur | POST | `/api/admin-public/demandes/moi/{id}/documents` | `AdministrateurPublicController` | MULTIPLE | Oui | path `id`, body | `{documentId,typeJustificatif}` | `{id,demandeId,documentId,typeJustificatif}` | 201,400,401,403,404,409,500 | OK |
| administrateur | GET | `/api/admin-public/demandes` | `AdministrateurPublicController` | MULTIPLE/RÔLES | Oui | query `statut?` | - | `[DemandeAdminPublicReponse]` | 200,401,403,500 | OK |
| administrateur | GET | `/api/admin-public/demandes/{id}` | `AdministrateurPublicController` | MULTIPLE/RÔLES | Oui | path `id` | - | `DemandeAdminPublicReponse` | 200,401,403,404,500 | OK |
| administrateur | GET | `/api/admin-public/demandes/{id}/documents` | `AdministrateurPublicController` | MULTIPLE/RÔLES | Oui | path `id` | - | `[{id,demandeId,documentId,typeJustificatif}]` | 200,401,403,404,500 | OK |
| administrateur | POST | `/api/admin-public/demandes/{id}/verifications` | `AdministrateurPublicController` | MULTIPLE/RÔLES | Oui | path `id`, body | `{resultat,observations?}` | `DemandeAdminPublicReponse` | 200,400,401,403,404,500 | OK |
| administrateur | POST | `/api/admin-public/demandes/{id}/decisions` | `AdministrateurPublicController` | SUPER_ADMIN | Oui | path `id`, body | `{decision,motif?}` | `DemandeAdminPublicReponse` | 200,400,401,403,404,500 | OK |
| administrateur | GET | `/api/admin-public/moi` | `AdministrateurPublicController` | ADMIN_PUB | Oui | - | - | `ProfilAdminPublicReponse` | 200,401,403,404,500 | OK |
| administrateur | PUT | `/api/admin-public/moi` | `AdministrateurPublicController` | ADMIN_PUB | Oui | body | `{fonction,serviceDepartement?,telephoneProfessionnel?,emailProfessionnel?}` | `ProfilAdminPublicReponse` | 200,400,401,403,404,500 | OK |
| administrateur | GET | `/api/admin-public/profils` | `AdministrateurPublicController` | MULTIPLE/RÔLES | Oui | query `institutionId?` | - | `[ProfilAdminPublicReponse]` | 200,401,403,500 | OK |
| verificationentreprise | POST | `/api/verifications-entreprises/demandes` | `VerificationEntrepriseController` | ENTREPRISE | Oui | principal, body? | `{note?}` ignoré | `DemandeVerificationResponse` | 201,400,401,403,404,500 | PROB |
| verificationentreprise | GET | `/api/verifications-entreprises/demandes` | `VerificationEntrepriseController` | ENTREPRISE | Oui | principal | - | `[DemandeVerificationResponse]` | 200,400,401,403,500 | OK |
| verificationentreprise | POST | `/api/verifications-entreprises/demandes/{id}/documents` | `VerificationEntrepriseController` | ENTREPRISE | Oui | principal, path `id`, body | `{documentId,typePiece?}` | `DemandeVerificationResponse` | 200,400,401,403,404,500 | PROB |
| verificationentreprise | GET | `/api/verifications-entreprises/demandes/{id}/historique` | `VerificationEntrepriseController` | ENTREPRISE | Oui | principal, path `id` | - | `[HistoriqueDecisionResponse]` | 200,401,403,404,500 | OK |
| verificationentreprise | POST | `/api/verifications-entreprises/demandes/{id}/decider` | `VerificationEntrepriseController` | SUPER_ADMIN ou ADMIN_PUB | Oui | principal, path `id`, body | `{decision,motif?}` | `DemandeVerificationResponse` | 200,400,401,403,404,409,500 | PROB |
| audit | GET | `/api/audit/journaux` | `AuditController` | SUPER_ADMIN ou `AUTHORITÉ:AUDIT_CONSULTER/UTILISATEUR_CONSULTER` | Oui | query `limite?` | - | `[JournalReponse]` | 200,401,403,500 | OK |
| audit | GET | `/api/audit/journaux/utilisateur/{id}` | `AuditController` | SUPER_ADMIN ou `AUTHORITÉ:AUDIT_CONSULTER/UTILISATEUR_CONSULTER` | Oui | path `id`, query `limite?` | - | `[JournalReponse]` | 200,401,403,404,500 | OK |
| audit | GET | `/api/audit/evenements` | `AuditController` | SUPER_ADMIN ou `AUTHORITÉ:AUDIT_CONSULTER/UTILISATEUR_CONSULTER` | Oui | query `limite?` | - | `[EvenementAuditReponse]` | 200,401,403,500 | OK |
| audit | GET | `/api/audit/securite` | `AuditController` | SUPER_ADMIN ou `AUTHORITÉ:AUDIT_CONSULTER/UTILISATEUR_CONSULTER` | Oui | query `limite?` | - | `[EvenementSecuriteReponse]` | 200,401,403,500 | OK |

Notes importantes :
- `/api/entreprises/moi` et `/api/entreprises/me` sont deux contrats différents sur le même préfixe ; privilégier `/api/entreprises/me` pour le self-service entreprise.
- Deux workflows de vérification entreprise coexistent et modifient le même statut profil.
- `GET /api/admin-public/demandes/moi/{id}/documents` ne semble pas vérifier le propriétaire dans le service ; risque d’accès horizontal.
- `POST /api/verifications-entreprises/demandes/{id}/documents` ne vérifie pas visiblement que `documentId` appartient à l’entreprise.
- Module `profilprofessionnel` : entité et repository seulement, **aucun contrôleur REST**.

### 4.3 Marché BSS

| Module | Méth. | URL exacte | Contrôleur | Rôle | JWT | Paramètres | Requête JSON | Réponse JSON | Codes | Statut |
|---|---|---|---|---|---|---|---|---|---|---|
| marche | GET | `/api/marche/categories` | `CategorieProduitController` | MULTIPLE | Oui | - | - | `[CategorieProduitResponse]` | 200,401 | PROB |
| marche | POST | `/api/marche/categories` | `CategorieProduitController` | SUPER_ADMIN ou ADMIN_PUB | Oui | body | `{code,libelle,description?,parentId?}` | `CategorieProduitResponse` | 201,400,401,403 | OK |
| marche | GET | `/api/marche/favoris` | `FavoriProduitController` | MULTIPLE | Oui | principal | - | `[FavoriProduit]` | 200,401 | PROB |
| marche | POST | `/api/marche/favoris` | `FavoriProduitController` | MULTIPLE | Oui | principal, body | `{produitId}` | 204 vide | 204,400,401,404 | OK |
| marche | DELETE | `/api/marche/favoris/produit/{produitId}` | `FavoriProduitController` | MULTIPLE | Oui | principal, path `produitId` | - | 204 vide | 204,401,404 | OK |
| marche | GET | `/api/marche/produits/{produitId}/images` | `ImageProduitController` | MULTIPLE | Oui | principal, path `produitId` | - | `[{id,documentId,ordre,principale}]` | 200,401,403,404 | OK |
| marche | POST | `/api/marche/produits/{produitId}/images` | `ImageProduitController` | MULTIPLE | Oui | principal, path `produitId`, body | `{documentId,ordre?,principale?}` | `{id,documentId,ordre,principale}` | 201,400,401,403,404 | OK |
| marche | DELETE | `/api/marche/produits/{produitId}/images/{imageId}` | `ImageProduitController` | MULTIPLE | Oui | principal, paths | - | 204 vide | 204,401,403,404 | OK |
| marche | GET | `/api/marche/moderation/signalements` | `ModerationController` | SUPER_ADMIN ou ADMIN_PUB | Oui | query `statut?` | - | `[SignalementProduit]` | 200,401,403 | PROB |
| marche | POST | `/api/marche/moderation/signalements/{id}/decider` | `ModerationController` | SUPER_ADMIN ou ADMIN_PUB | Oui | principal, path `id`, body | `{action,commentaire?}` | `DecisionModerationProduit` | 200,400,401,403,404 | PROB |
| marche | GET | `/api/marche/produits` | `ProduitController` | MULTIPLE | Oui | pageable `page,size,sort` | - | `Page<ProduitResponse>` | 200,401 | PROB |
| marche | GET | `/api/marche/produits/me` | `ProduitController` | MULTIPLE | Oui | principal, pageable | - | `Page<ProduitResponse>` | 200,401 | OK |
| marche | GET | `/api/marche/produits/reference/{reference}` | `ProduitController` | MULTIPLE | Oui | path `reference` UUID | - | `ProduitResponse` | 200,400,401,404 | PROB |
| marche | GET | `/api/marche/produits/{id}` | `ProduitController` | MULTIPLE | Oui | path `id` | - | `ProduitResponse` | 200,401,404 | PROB |
| marche | POST | `/api/marche/produits` | `ProduitController` | MULTIPLE | Oui | principal, body | `{nom,description?,prix,devise?,quantiteDisponible?,localisationTextuelle?,categorieId?}` | `ProduitResponse` | 201,400,401,404 | OK |
| marche | PUT | `/api/marche/produits/{id}` | `ProduitController` | MULTIPLE | Oui | principal, path `id`, body | `MettreAJourProduitRequest` | `ProduitResponse` | 200,400,401,403,404,409 | OK |
| marche | POST | `/api/marche/produits/{id}/publier` | `ProduitController` | MULTIPLE | Oui | principal, path `id` | - | `ProduitResponse` | 200,401,403,404 | OK |
| marche | DELETE | `/api/marche/produits/{id}` | `ProduitController` | MULTIPLE | Oui | principal, path `id` | - | 204 vide | 204,401,403,404 | OK |
| marche | POST | `/api/marche/produits/{produitId}/signalements` | `SignalementController` | MULTIPLE | Oui | principal, path `produitId`, body | `{motif,description?}` | `SignalementProduit` | 201,400,401,404 | PROB |

Notes :
- Les lectures « publiques » du marché ne sont pas dans `GET /api/public/**` : JWT requis malgré les libellés Swagger.
- Publication produit vérifie abonnement actif et quota via `AbonnementService`.

### 4.4 Opportunités, appels d’offres, recommandations

| Module | Méth. | URL exacte | Contrôleur | Rôle | JWT | Paramètres | Requête JSON | Réponse JSON | Codes | Statut |
|---|---|---|---|---|---|---|---|---|---|---|
| opportunite | GET | `/api/opportunites` | `OpportuniteController` | MULTIPLE | Oui | pageable | - | `Page<OpportuniteResponse>` | 200,401 | PROB |
| opportunite | GET | `/api/opportunites/{id}` | `OpportuniteController` | MULTIPLE | Oui | path `id` | - | `OpportuniteResponse` | 200,401,404 | PROB |
| opportunite | POST | `/api/opportunites` | `OpportuniteController` | MULTIPLE | Oui | principal, body | `{typeOpportunite,titre,description,organisationNom?,localisationTextuelle?,categorieId?,dateLimite?}` | `OpportuniteResponse` | 201,400,401,404 | OK |
| opportunite | POST | `/api/opportunites/{id}/publier` | `OpportuniteController` | MULTIPLE | Oui | principal, path `id` | - | `OpportuniteResponse` | 200,401,403,404 | OK |
| opportunite | POST | `/api/opportunites/candidatures` | `CandidatureOpportuniteController` | MULTIPLE | Oui | principal, body | `{opportuniteId,message?}` | `CandidatureOpportunite` | 201,400,401,404,409 | PROB |
| opportunite | GET | `/api/opportunites/candidatures/me` | `CandidatureOpportuniteController` | MULTIPLE | Oui | principal | - | `[CandidatureOpportunite]` | 200,401 | PROB |
| appeldoffres | GET | `/api/appels-offres` | `AppelOffresController` | MULTIPLE | Oui | pageable | - | `Page<AppelOffresResponse>` | 200,401 | PROB |
| appeldoffres | GET | `/api/appels-offres/{id}` | `AppelOffresController` | MULTIPLE | Oui | path `id` | - | `AppelOffresResponse` | 200,401,404 | PROB |
| appeldoffres | POST | `/api/appels-offres` | `AppelOffresController` | MULTIPLE | Oui | principal, body | `{titre,description,organismeNom?,localisationTextuelle?,dateLimite?}` | `AppelOffresResponse` | 201,400,401,404 | OK |
| appeldoffres | POST | `/api/appels-offres/{id}/publier` | `AppelOffresController` | MULTIPLE | Oui | principal, path `id` | - | `AppelOffresResponse` | 200,401,403,404 | OK |
| recommandation | GET | `/api/recommandations/pour-moi` | `RecommandationController` | MULTIPLE | Oui | principal | - | `[Recommandation]` | 200,401 | PROB |

### 4.5 Paiements et abonnements

| Module | Méth. | URL exacte | Contrôleur | Rôle | JWT | Paramètres | Requête JSON | Réponse JSON | Codes | Statut |
|---|---|---|---|---|---|---|---|---|---|---|
| paiement | POST | `/api/payments/initiate` | `PaymentSimulationController` | MULTIPLE | Oui | body | `{orderId,phoneNumber,amount}` | `{reference,provider,ussdCode,status}` | 201,400,401,500 | OK |
| paiement | GET | `/api/payments/{reference}/status` | `PaymentSimulationController` | MULTIPLE | Oui | path `reference` | - | `{reference,status}` | 200,401,404,500 | OK |
| paiement | GET | `/api/payments/history` | `PaymentSimulationController` | MULTIPLE | Oui | query `orderId?` | - | `[SimulationTransaction]` | 200,401 | PROB |
| paiement | GET | `/api/payments/me` | `PaymentSimulationController` | MULTIPLE | Oui | query `orderId?` | - | `[SimulationTransaction]` | 200,401 | PROB |
| paiement | POST | `/api/webhooks/payment` | `PaymentWebhookController` simulation | PUBLIC | Non | body | `{reference,status}` | vide | 200,400,404 | PROB |
| paiement | POST | `/api/paiements/initier` | `PaiementController` | MULTIPLE | Oui | principal, body | `{souscriptionId,canal,montant,devise?,referenceExterne?}` | `TransactionPaiement` | 201,400,401,403,404 | PROB |
| paiement | POST | `/api/paiements/{transactionId}/confirmer-succes` | `PaiementController` | MULTIPLE | Oui | path `transactionId`, query `referenceProvider?` | - | `TransactionPaiement` | 200,401,404,409 | PROB |
| paiement | GET | `/api/paiements/historique` | `PaiementController` | MULTIPLE | Oui | principal | - | `[TransactionPaiement]` | 200,401 | PROB |
| paiement | GET | `/api/paiements/me` | `PaiementController` | MULTIPLE | Oui | principal | - | `[TransactionPaiement]` | 200,401 | PROB |
| paiement | POST | `/api/paiements/webhook` | `PaiementWebhookController` | PUBLIC | Non | headers secrets?, body | `{referenceInterne?,referenceExterne?,statut?,message?}` | `TransactionPaiement` | 200,400,401,404 | PROB |
| abonnement | GET | `/api/abonnements/formules` | `AbonnementController` | MULTIPLE | Oui | - | - | `[FormuleAbonnement]` | 200,401 | PROB |
| abonnement | POST | `/api/abonnements/souscrire/{formuleId}` | `AbonnementController` | MULTIPLE | Oui | principal, path `formuleId` | - | `Souscription` | 201,400,401,404 | PROB |
| abonnement | GET | `/api/abonnements/mon-abonnement` | `AbonnementController` | MULTIPLE | Oui | principal | - | `Souscription` | 200,401,404 | PROB |
| abonnement | GET | `/api/abonnements/historique` | `AbonnementController` | MULTIPLE | Oui | principal | - | `[Souscription]` | 200,401 | PROB |

Notes :
- `/api/payments/history` et `/api/payments/me` exposent toutes les transactions de simulation, y compris numéros de téléphone ; `/me` n’est pas réellement « le mien ».
- `/api/paiements/{transactionId}/confirmer-succes` est un endpoint dev/test mais actif et sans contrôle de propriétaire.
- `/api/paiements/webhook` vérifie secret/HMAC seulement si `PAYMENT_WEBHOOK_SECRET` / `PAYMENT_WEBHOOK_HMAC_SECRET` sont définis.
- Le webhook simulation n’a ni secret ni signature.

### 4.6 Notifications

| Module | Méth. | URL exacte | Contrôleur | Rôle | JWT | Paramètres | Requête JSON | Réponse JSON | Codes | Statut |
|---|---|---|---|---|---|---|---|---|---|---|
| notification | GET | `/api/notifications` | `NotificationController` | MULTIPLE | Oui | SecurityContext | - | `[NotificationReponse]` | 200,401 | OK |
| notification | GET | `/api/notifications/non-lues/compteur` | `NotificationController` | MULTIPLE | Oui | SecurityContext | - | `{nonLues}` | 200,401 | OK |
| notification | PATCH | `/api/notifications/{id}/lue` | `NotificationController` | MULTIPLE | Oui | path `id`, SecurityContext | - | `NotificationReponse` | 200,401,404 | OK |
| notification | GET | `/api/notifications/preferences` | `NotificationController` | MULTIPLE | Oui | SecurityContext | - | `[{id,typeNotification,canal,estActif}]` | 200,401 | OK |
| notification | PUT | `/api/notifications/preferences` | `NotificationController` | MULTIPLE | Oui | SecurityContext, body | `{typeNotification,canal,estActif}` | `{id,typeNotification,canal,estActif}` | 200,400,401,404 | OK |

### 4.7 Services publics, procédures, informations officielles

| Module | Méth. | URL exacte | Contrôleur | Rôle | JWT | Paramètres | Requête JSON | Réponse JSON | Codes | Statut |
|---|---|---|---|---|---|---|---|---|---|---|
| service | GET | `/api/public/services` | `ServicePublicController` | PUBLIC | Non | query `institutionId?,categorieId?,q?` | - | `[ServiceReponse]` | 200,500 | OK |
| service | GET | `/api/public/services/{id}` | `ServicePublicController` | PUBLIC | Non | path `id` | - | `ServiceDetailReponse` | 200,404,500 | OK |
| service | GET | `/api/public/categories-services` | `ServicePublicController` | PUBLIC | Non | - | - | `[{id,code,libelle,description}]` | 200,500 | OK |
| service | GET | `/api/services` | `ServicePublicController` | MULTIPLE/RÔLES | Oui | - | - | `[ServiceReponse]` | 200,401,403,500 | OK |
| service | GET | `/api/services/{id}` | `ServicePublicController` | MULTIPLE/RÔLES | Oui | path `id` | - | `ServiceDetailReponse` | 200,401,403,404,500 | OK |
| service | POST | `/api/services` | `ServicePublicController` | MULTIPLE/RÔLES | Oui | body | `{institutionId,categorieId?,nom,description?,conditionsAcces?,cout?,devise?,localisationId?,lienOfficiel?}` | `ServiceReponse` | 201,400,401,403,404,500 | OK |
| service | PUT | `/api/services/{id}` | `ServicePublicController` | MULTIPLE/RÔLES | Oui | path `id`, body | `ServiceRequete` | `ServiceReponse` | 200,400,401,403,404,500 | OK |
| service | PATCH | `/api/services/{id}/statut` | `ServicePublicController` | MULTIPLE/RÔLES | Oui | path `id`, query `statut` | - | `ServiceReponse` | 200,400,401,403,404,500 | PROB |
| service | DELETE | `/api/services/{id}` | `ServicePublicController` | MULTIPLE/RÔLES | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| service | POST | `/api/categories-services` | `ServicePublicController` | MULTIPLE/RÔLES | Oui | body | `{code,libelle,description?}` | `{id,code,libelle,description}` | 201,400,401,403,409,500 | OK |
| service | GET | `/api/services/{id}/horaires` | `ServicePublicController` | MULTIPLE/RÔLES | Oui | path `id` | - | `[{id,serviceId,jour,heureOuverture,heureFermeture,estFerme}]` | 200,401,403,404,500 | OK |
| service | POST | `/api/services/{id}/horaires` | `ServicePublicController` | MULTIPLE/RÔLES | Oui | path `id`, body | `{jour,heureOuverture?,heureFermeture?,estFerme?}` | `HoraireReponse` | 201,400,401,403,404,500 | OK |
| service | PUT | `/api/horaires/{id}` | `ServicePublicController` | MULTIPLE/RÔLES | Oui | path `id`, body | `HoraireRequete` | `HoraireReponse` | 200,400,401,403,404,500 | OK |
| service | DELETE | `/api/horaires/{id}` | `ServicePublicController` | MULTIPLE/RÔLES | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| service | GET | `/api/services/{id}/contacts` | `ServicePublicController` | MULTIPLE/RÔLES | Oui | path `id` | - | `[{id,serviceId,typeContact,valeur}]` | 200,401,403,404,500 | OK |
| service | POST | `/api/services/{id}/contacts` | `ServicePublicController` | MULTIPLE/RÔLES | Oui | path `id`, body | `{typeContact,valeur}` | `ContactReponse` | 201,400,401,403,404,500 | OK |
| service | PUT | `/api/contacts/{id}` | `ServicePublicController` | MULTIPLE/RÔLES | Oui | path `id`, body | `ContactRequete` | `ContactReponse` | 200,400,401,403,404,500 | OK |
| service | DELETE | `/api/contacts/{id}` | `ServicePublicController` | MULTIPLE/RÔLES | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| service | GET | `/api/public/services/{serviceId}/procedures` | `ProcedureController` | PUBLIC | Non | path `serviceId` | - | `[ProcedureReponse]` | 200,404,500 | OK |
| service | GET | `/api/public/procedures` | `ProcedureController` | PUBLIC | Non | - | - | `[ProcedureReponse]` | 200,500 | OK |
| service | GET | `/api/public/procedures/{id}` | `ProcedureController` | PUBLIC | Non | path `id` | - | `ProcedureDetailReponse` | 200,404,500 | OK |
| service | GET | `/api/procedures` | `ProcedureController` | MULTIPLE/RÔLES | Oui | - | - | `[ProcedureReponse]` | 200,401,403,500 | OK |
| service | GET | `/api/services/{serviceId}/procedures` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `serviceId` | - | `[ProcedureReponse]` | 200,401,403,404,500 | OK |
| service | POST | `/api/services/{serviceId}/procedures` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `serviceId`, body | `{titre,description?,delaiTraitement?,cout?,devise?}` | `ProcedureReponse` | 201,400,401,403,404,500 | OK |
| service | POST | `/api/procedures` | `ProcedureController` | MULTIPLE/RÔLES | Oui | body | `{serviceId,titre,description?,delaiTraitement?,cout?,devise?}` | `ProcedureReponse` | 201,400,401,403,404,500 | OK |
| service | GET | `/api/procedures/{id}` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `id` | - | `ProcedureDetailReponse` | 200,401,403,404,500 | OK |
| service | PUT | `/api/procedures/{id}` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `id`, body | `ProcedureRequete` | `ProcedureReponse` | 200,400,401,403,404,500 | OK |
| service | PATCH | `/api/procedures/{id}/statut` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `id`, query `statut` | - | `ProcedureReponse` | 200,400,401,403,404,500 | PROB |
| service | DELETE | `/api/procedures/{id}` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| service | GET | `/api/procedures/{id}/etapes` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `id` | - | `[{id,procedureId,ordreAffichage,titre,description}]` | 200,401,403,404,500 | OK |
| service | POST | `/api/procedures/{id}/etapes` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `id`, body | `{ordreAffichage,titre,description?}` | `EtapeReponse` | 201,400,401,403,404,500 | OK |
| service | PUT | `/api/etapes/{id}` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `id`, body | `EtapeRequete` | `EtapeReponse` | 200,400,401,403,404,500 | OK |
| service | DELETE | `/api/etapes/{id}` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| service | GET | `/api/procedures/{id}/exigences` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `id` | - | `[{id,procedureId,libelle,description,estObligatoire}]` | 200,401,403,404,500 | OK |
| service | POST | `/api/procedures/{id}/exigences` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `id`, body | `{libelle,description?,estObligatoire?}` | `ExigenceReponse` | 201,400,401,403,404,500 | OK |
| service | PUT | `/api/exigences/{id}` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `id`, body | `ExigenceRequete` | `ExigenceReponse` | 200,400,401,403,404,500 | OK |
| service | DELETE | `/api/exigences/{id}` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| service | GET | `/api/procedures/{id}/documents` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `id` | - | `[{id,procedureId,documentId,libelle,estObligatoire}]` | 200,401,403,404,500 | OK |
| service | POST | `/api/procedures/{id}/documents` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `id`, body | `{documentId,libelle?,estObligatoire?}` | `DocumentServiceReponse` | 201,400,401,403,404,500 | OK |
| service | DELETE | `/api/documents-procedures/{id}` | `ProcedureController` | MULTIPLE/RÔLES | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| service | GET | `/api/public/informations` | `InformationOfficielleController` | PUBLIC | Non | query `institutionId?` | - | `[InformationReponse]` | 200,500 | OK |
| service | GET | `/api/public/informations/{id}` | `InformationOfficielleController` | PUBLIC | Non | path `id` | - | `InformationReponse` | 200,404,500 | OK |
| service | GET | `/api/informations` | `InformationOfficielleController` | MULTIPLE/RÔLES | Oui | - | - | `[InformationReponse]` | 200,401,403,500 | OK |
| service | GET | `/api/informations/{id}` | `InformationOfficielleController` | MULTIPLE/RÔLES | Oui | path `id` | - | `InformationReponse` | 200,401,403,404,500 | OK |
| service | POST | `/api/informations` | `InformationOfficielleController` | MULTIPLE/RÔLES | Oui | body | `{institutionId,titre,contenu,typeInformation?,statut?}` | `InformationReponse` | 201,400,401,403,404,500 | OK |
| service | PUT | `/api/informations/{id}` | `InformationOfficielleController` | MULTIPLE/RÔLES | Oui | path `id`, body | `InformationRequete` | `InformationReponse` | 200,400,401,403,404,500 | OK |
| service | PATCH | `/api/informations/{id}/statut` | `InformationOfficielleController` | MULTIPLE/RÔLES | Oui | path `id`, query `statut` | - | `InformationReponse` | 200,400,401,403,404,500 | PROB |
| service | DELETE | `/api/informations/{id}` | `InformationOfficielleController` | MULTIPLE/RÔLES | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |

### 4.8 Institutions, géographie, géolocalisation, langues

| Module | Méth. | URL exacte | Contrôleur | Rôle | JWT | Paramètres | Requête JSON | Réponse JSON | Codes | Statut |
|---|---|---|---|---|---|---|---|---|---|---|
| institution | GET | `/api/public/institutions` | `InstitutionController` | PUBLIC | Non | - | - | `[InstitutionReponse]` | 200,500 | OK |
| institution | GET | `/api/public/institutions/{id}` | `InstitutionController` | PUBLIC | Non | path `id` | - | `InstitutionReponse` | 200,404,500 | OK |
| institution | GET | `/api/institutions` | `InstitutionController` | MULTIPLE/RÔLES | Oui | - | - | `[InstitutionReponse]` | 200,401,403,500 | OK |
| institution | GET | `/api/institutions/{id}` | `InstitutionController` | MULTIPLE/RÔLES | Oui | path `id` | - | `InstitutionReponse` | 200,401,403,404,500 | OK |
| institution | POST | `/api/institutions` | `InstitutionController` | MULTIPLE/RÔLES | Oui | body | `{nomOfficiel,typeInstitution?,ministereRattachement?,adresse?,provinceId?,communeId?,localisationId?,telephone?,adresseEmail?,statut?}` | `InstitutionReponse` | 201,400,401,403,409,500 | OK |
| institution | PUT | `/api/institutions/{id}` | `InstitutionController` | MULTIPLE/RÔLES | Oui | path `id`, body | `InstitutionRequete` | `InstitutionReponse` | 200,400,401,403,404,500 | OK |
| institution | DELETE | `/api/institutions/{id}` | `InstitutionController` | MULTIPLE/RÔLES | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,409,500 | OK |
| geographie | GET | `/api/public/geographie/provinces` | `GeographieController` | PUBLIC | Non | - | - | `[{id,code,nom}]` | 200,500 | OK |
| geographie | GET | `/api/public/geographie/provinces/{id}/communes` | `GeographieController` | PUBLIC | Non | path `id` | - | `[{id,provinceId,code,nom}]` | 200,404,500 | OK |
| geographie | GET | `/api/public/geographie/communes/{id}/zones` | `GeographieController` | PUBLIC | Non | path `id` | - | `[{id,communeId,code,nom}]` | 200,404,500 | OK |
| geographie | GET | `/api/public/geographie/zones/{id}/collines` | `GeographieController` | PUBLIC | Non | path `id` | - | `[{id,zoneId,code,nom}]` | 200,404,500 | OK |
| geographie | GET | `/api/public/geographie/localisations` | `GeographieController` | PUBLIC | Non | query `communeId?` | - | `[{id,provinceId,communeId,zoneId,collineId,adresse,complementAdresse,latitude,longitude}]` | 200,500 | OK |
| geographie | POST | `/api/geographie/provinces` | `GeographieController` | SUPER_ADMIN | Oui | body | `{code,nom}` | `{id,code,nom}` | 201,400,401,403,409,500 | OK |
| geographie | POST | `/api/geographie/communes` | `GeographieController` | SUPER_ADMIN | Oui | body | `{provinceId,code,nom}` | `{id,provinceId,code,nom}` | 201,400,401,403,404,500 | OK |
| geographie | POST | `/api/geographie/zones` | `GeographieController` | SUPER_ADMIN | Oui | body | `{communeId,code,nom}` | `{id,communeId,code,nom}` | 201,400,401,403,404,500 | OK |
| geographie | POST | `/api/geographie/collines` | `GeographieController` | SUPER_ADMIN | Oui | body | `{zoneId,code,nom}` | `{id,zoneId,code,nom}` | 201,400,401,403,404,500 | OK |
| geographie | POST | `/api/geographie/localisations` | `GeographieController` | SUPER_ADMIN ou ADMIN_PUB | Oui | body | `{provinceId,communeId,zoneId?,collineId?,adresse?,complementAdresse?,latitude?,longitude?}` | `LocalisationReponse` | 201,400,401,403,404,500 | OK |
| geolocalisation | GET | `/api/geolocalisation/provinces` | `GeolocalisationController` | MULTIPLE | Oui | - | - | `[Province]` entité | 200,401,500 | PROB |
| geolocalisation | GET | `/api/geolocalisation/communes` | `GeolocalisationController` | MULTIPLE | Oui | query `provinceId?` | - | `[Commune]` entité | 200,401,500 | PROB |
| langue | GET | `/api/public/langues` | `LangueController` | PUBLIC | Non | - | - | `[{id,code,libelle,estDefaut}]` | 200,500 | OK |
| langue | GET | `/api/public/traductions/{codeLangue}` | `LangueController` | PUBLIC | Non | path `codeLangue` | - | `[{id,cle,langueCode,texte,contexte}]` | 200,404,500 | OK |
| langue | GET | `/api/public/traductions/{codeLangue}/{cle}` | `LangueController` | PUBLIC | Non | paths | - | `{id,cle,langueCode,texte,contexte}` | 200,404,500 | OK |
| langue | POST | `/api/langues` | `LangueController` | SUPER_ADMIN ou `AUTHORITÉ:LANGUE_GERER/UTILISATEUR_MODIFIER` | Oui | body | `{code,libelle,estDefaut?}` | `{id,code,libelle,estDefaut}` | 201,400,401,403,409,500 | OK |
| langue | POST | `/api/traductions` | `LangueController` | SUPER_ADMIN ou `AUTHORITÉ:LANGUE_GERER/UTILISATEUR_MODIFIER` | Oui | body | `{cle,langueCode,texte,contexte?}` | `{id,cle,langueCode,texte,contexte}` | 201,400,401,403,404,500 | OK |
| langue | GET | `/api/langues/preference` | `LangueController` | MULTIPLE | Oui | SecurityContext | - | `{langueCode,libelle}` | 200,401,404,500 | OK |
| langue | PUT | `/api/langues/preference` | `LangueController` | MULTIPLE | Oui | SecurityContext, body | `{codeLangue}` | `{langueCode,libelle}` | 200,400,401,404,500 | OK |

### 4.9 CMS, documents, assistance, statistiques

| Module | Méth. | URL exacte | Contrôleur | Rôle | JWT | Paramètres | Requête JSON | Réponse JSON | Codes | Statut |
|---|---|---|---|---|---|---|---|---|---|---|
| cms | GET | `/api/public/cms/pages` | `CmsController` | PUBLIC | Non | - | - | `[PageReponse]` | 200,500 | OK |
| cms | GET | `/api/public/cms/pages/{code}` | `CmsController` | PUBLIC | Non | path `code` | - | `PageDetailReponse` | 200,404,500 | OK |
| cms | GET | `/api/cms/pages` | `CmsController` | MULTIPLE/RÔLES | Oui | - | - | `[PageReponse]` | 200,401,403,500 | OK |
| cms | GET | `/api/cms/pages/{id}` | `CmsController` | MULTIPLE/RÔLES | Oui | path `id` | - | `PageDetailReponse` | 200,401,403,404,500 | OK |
| cms | POST | `/api/cms/pages` | `CmsController` | MULTIPLE/RÔLES | Oui | body | `{code,titre}` | `PageReponse` | 201,400,401,403,409,500 | OK |
| cms | PUT | `/api/cms/pages/{id}` | `CmsController` | MULTIPLE/RÔLES | Oui | path `id`, body | `{code,titre}` | `PageReponse` | 200,400,401,403,404,500 | OK |
| cms | PATCH | `/api/cms/pages/{id}/statut` | `CmsController` | MULTIPLE/RÔLES | Oui | path `id`, query `statut` | - | `PageReponse` | 200,400,401,403,404,500 | PROB |
| cms | DELETE | `/api/cms/pages/{id}` | `CmsController` | MULTIPLE/RÔLES | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| cms | GET | `/api/cms/pages/{id}/sections` | `CmsController` | MULTIPLE/RÔLES | Oui | path `id` | - | `[{id,pageId,code,titre,contenu,ordreAffichage,estVisible}]` | 200,401,403,404,500 | OK |
| cms | POST | `/api/cms/pages/{id}/sections` | `CmsController` | MULTIPLE/RÔLES | Oui | path `id`, body | `{code,titre?,contenu?,ordreAffichage?,estVisible?}` | `SectionReponse` | 201,400,401,403,404,500 | OK |
| cms | PUT | `/api/cms/sections/{id}` | `CmsController` | MULTIPLE/RÔLES | Oui | path `id`, body | `SectionRequete` | `SectionReponse` | 200,400,401,403,404,500 | OK |
| cms | DELETE | `/api/cms/sections/{id}` | `CmsController` | MULTIPLE/RÔLES | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| cms | GET | `/api/cms/sections/{id}/cartes` | `CmsController` | MULTIPLE/RÔLES | Oui | path `id` | - | `[{id,sectionId,titre,description,lien,ordreAffichage}]` | 200,401,403,404,500 | OK |
| cms | POST | `/api/cms/sections/{id}/cartes` | `CmsController` | MULTIPLE/RÔLES | Oui | path `id`, body | `{titre,description?,lien?,ordreAffichage?}` | `CarteReponse` | 201,400,401,403,404,500 | OK |
| cms | PUT | `/api/cms/cartes/{id}` | `CmsController` | MULTIPLE/RÔLES | Oui | path `id`, body | `CarteRequete` | `CarteReponse` | 200,400,401,403,404,500 | OK |
| cms | DELETE | `/api/cms/cartes/{id}` | `CmsController` | MULTIPLE/RÔLES | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| cms | GET | `/api/cms/medias` | `CmsController` | MULTIPLE/RÔLES | Oui | - | - | `[{id,documentId,legende,ordreAffichage}]` | 200,401,403,500 | OK |
| cms | POST | `/api/cms/medias` | `CmsController` | MULTIPLE/RÔLES | Oui | body | `{documentId,legende?,ordreAffichage?}` | `MediaReponse` | 201,400,401,403,404,500 | OK |
| cms | DELETE | `/api/cms/medias/{id}` | `CmsController` | MULTIPLE/RÔLES | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| cms | GET | `/api/cms/pages/{id}/versions` | `CmsController` | MULTIPLE/RÔLES | Oui | path `id` | - | `[{id,pageId,numero,statut,estRestauree,creePar,dateCreation}]` | 200,401,403,404,500 | PROB |
| document | POST | `/api/documents` | `DocumentController` | MULTIPLE | Oui | multipart `fichier`,`typeDocumentId`,`nomOriginal?` | `multipart/form-data` | `DocumentReponse` | 201,400,401,413,415,500 | OK |
| document | GET | `/api/documents/moi` | `DocumentController` | MULTIPLE | Oui | principal | - | `[DocumentReponse]` | 200,401,500 | OK |
| document | GET | `/api/documents` | `DocumentController` | SUPER_ADMIN ou `AUTHORITÉ:DOCUMENT_GERER/UTILISATEUR_CONSULTER` | Oui | query `type` requis | - | `[DocumentReponse]` | 200,400,401,403,500 | PROB |
| document | GET | `/api/documents/{id}` | `DocumentController` | MULTIPLE | Oui | path `id` | - | `DocumentReponse` | 200,401,403,404,500 | OK |
| document | GET | `/api/documents/{id}/telecharger` | `DocumentController` | MULTIPLE | Oui | path `id` | - | binaire + `Content-Disposition` | 200,401,403,404,500 | OK |
| document | DELETE | `/api/documents/{id}` | `DocumentController` | MULTIPLE | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| document | GET | `/api/public/types-documents` | `DocumentController` | PUBLIC | Non | - | - | `[{id,code,libelle,description}]` | 200,500 | OK |
| document | POST | `/api/types-documents` | `DocumentController` | SUPER_ADMIN ou `AUTHORITÉ:DOCUMENT_GERER/UTILISATEUR_MODIFIER` | Oui | body | `{code,libelle,description?}` | `{id,code,libelle,description}` | 201,400,401,403,409,500 | OK |
| document | GET | `/api/regles-acces-documents` | `RegleAccesDocumentController` | SUPER_ADMIN ou `AUTHORITÉ:DOCUMENT_GERER/UTILISATEUR_MODIFIER` | Oui | query `typeDocumentId?`,`roleId?` | - | `[{id,typeDocumentId,roleId,roleCode,institutionId,action,estAutorise}]` | 200,401,403,500 | PROB |
| document | POST | `/api/regles-acces-documents` | `RegleAccesDocumentController` | SUPER_ADMIN ou `AUTHORITÉ:DOCUMENT_GERER/UTILISATEUR_MODIFIER` | Oui | body | `{typeDocumentId,roleId,institutionId?,action,estAutorise?}` | `RegleAccesReponse` | 201,400,401,403,404,409,500 | OK |
| document | DELETE | `/api/regles-acces-documents/{id}` | `RegleAccesDocumentController` | SUPER_ADMIN ou `AUTHORITÉ:DOCUMENT_GERER/UTILISATEUR_MODIFIER` | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| assistance | POST | `/api/assistance/demandes` | `AssistanceController` | MULTIPLE | Oui | principal, body | `{typeDemande,titre,description,institutionId?}` | `DemandeReponse` | 201,400,401,404,500 | OK |
| assistance | GET | `/api/assistance/demandes/moi` | `AssistanceController` | MULTIPLE | Oui | principal | - | `[DemandeReponse]` | 200,401,500 | OK |
| assistance | GET | `/api/assistance/demandes/moi/{id}` | `AssistanceController` | MULTIPLE | Oui | principal, path `id` | - | `DetailDemandeReponse` | 200,401,403,404,500 | OK |
| assistance | GET | `/api/assistance/demandes/moi/{id}/messages` | `AssistanceController` | MULTIPLE | Oui | principal, path `id` | - | `[MessageReponse]` | 200,401,403,404,500 | OK |
| assistance | POST | `/api/assistance/demandes/moi/{id}/messages` | `AssistanceController` | MULTIPLE | Oui | principal, path `id`, body | `{contenu,estInterne?}` | `MessageReponse` | 201,400,401,403,404,500 | PROB |
| assistance | POST | `/api/assistance/demandes/moi/{id}/pieces-jointes` | `AssistanceController` | MULTIPLE | Oui | principal, path `id`, body | `{documentId,messageId?}` | `{id,demandeId,messageId,documentId,dateCreation}` | 201,400,401,403,404,500 | OK |
| assistance | DELETE | `/api/assistance/demandes/moi/{id}` | `AssistanceController` | MULTIPLE | Oui | principal, path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| assistance | GET | `/api/assistance/demandes` | `AssistanceController` | SUPER_ADMIN ou `AUTHORITÉ:ASSISTANCE_REPONDRE/PUBLIC_AGENT_VALIDER/UTILISATEUR_MODIFIER` | Oui | query `statut?`,`institutionId?` | - | `[DemandeReponse]` | 200,401,403,500 | OK |
| assistance | GET | `/api/assistance/demandes/{id}` | `AssistanceController` | SUPER_ADMIN ou autorités | Oui | path `id` | - | `DetailDemandeReponse` | 200,401,403,404,500 | OK |
| assistance | GET | `/api/assistance/demandes/{id}/messages` | `AssistanceController` | SUPER_ADMIN ou autorités | Oui | path `id` | - | `[MessageReponse]` | 200,401,403,404,500 | OK |
| assistance | POST | `/api/assistance/demandes/{id}/messages` | `AssistanceController` | SUPER_ADMIN ou autorités | Oui | path `id`, body | `{contenu,estInterne?}` | `MessageReponse` | 201,400,401,403,404,500 | OK |
| assistance | GET | `/api/assistance/demandes/{id}/pieces-jointes` | `AssistanceController` | SUPER_ADMIN ou autorités | Oui | path `id` | - | `[{id,demandeId,messageId,documentId,dateCreation}]` | 200,401,403,404,500 | OK |
| assistance | POST | `/api/assistance/demandes/{id}/pieces-jointes` | `AssistanceController` | SUPER_ADMIN ou autorités | Oui | path `id`, body | `{documentId,messageId?}` | `PieceJointeReponse` | 201,400,401,403,404,500 | OK |
| assistance | GET | `/api/assistance/demandes/{id}/historique` | `AssistanceController` | SUPER_ADMIN ou autorités | Oui | path `id` | - | `[{id,statutPrecedent,statutNouveau,utilisateurId,dateChangement}]` | 200,401,403,404,500 | OK |
| assistance | PATCH | `/api/assistance/demandes/{id}/statut` | `AssistanceController` | SUPER_ADMIN ou autorités | Oui | path `id`, body | `{statut}` | `DemandeReponse` | 200,400,401,403,404,500 | OK |
| assistance | DELETE | `/api/assistance/demandes/{id}` | `AssistanceController` | SUPER_ADMIN ou autorités | Oui | path `id` | - | `MessageResponse` | 200,401,403,404,500 | OK |
| assistance | POST | `/api/demandes-administratives` | `DemandeAdministrativeController` | MULTIPLE | Oui | principal, body | `{typeDemande,titre,description,institutionId?}` | `DemandeReponse` | 201,400,401,404,500 | PROB |
| assistance | GET | `/api/demandes-administratives` | `DemandeAdministrativeController` | MULTIPLE / branchement manuel | Oui | query `statut?`,`institutionId?` | - | `[DemandeReponse]` | 200,401,500 | PROB |
| assistance | GET | `/api/demandes-administratives/{id}` | `DemandeAdministrativeController` | MULTIPLE / branchement manuel | Oui | path `id` | - | `DetailDemandeReponse` | 200,401,403,404,500 | PROB |
| assistance | PATCH | `/api/demandes-administratives/{id}/statut` | `DemandeAdministrativeController` | SUPER_ADMIN ou autorités | Oui | path `id`, body | `{statut}` | `DemandeReponse` | 200,400,401,403,404,500 | OK |
| statistique | GET | `/api/statistiques/tableau-de-bord` | `StatistiqueController` | SUPER_ADMIN ou ADMIN_PUB | Oui | - | - | `{totalProduitsPublies,totalOpportunitesPubliees,totalAppelsOffresPublies}` | 200,401,403,500 | OK |

---

## 5. API non développées ou incomplètes

| Élément | État | Preuve / détail |
|---|---|---|
| Module `profilprofessionnel` | NON_DEV | Contient seulement `entity/ProfilProfessionnel.java` et `repository/ProfilProfessionnelRepository.java`; aucun `*Controller.java`. |
| Restauration de version CMS | NON_DEV | `GET /api/cms/pages/{id}/versions` existe ; aucun endpoint de restauration exposé malgré `VersionReponse.estRestauree`. |
| Listing/consultation admin des demandes de vérification entreprise | NON_DEV | Dans `verificationentreprise`, seul le flux entreprise + `decider` sont exposés ; pas de `GET /api/verifications-entreprises/admin/demandes`. |
| Intégration Order lors du webhook simulation | NON_DEV | `PaymentWebhookService` journalise seulement `ORDER_UPDATE orderId=... -> PAID/PAYMENT_FAILED`; aucun module `Order` visible. |
| Envoi réel email/SMS OTP | NON_DEV | Codes journalisés (`log.info`) dans `AuthService`; pas de service d’envoi visible. |
| TODO/FIXME/NotImplemented | AUCUN | Aucun marqueur explicite détecté dans `src/main/java`. |

---

## 6. Exemples de requêtes HTTP pour tester chaque API

Variables communes :

```bash
BASE=http://localhost:8080
TOKEN="<JWT_OBTENU_VIA_POST_/api/auth/connexion>"
AUTH=(-H "Authorization: Bearer $TOKEN")
JSON=(-H "Content-Type: application/json")
```

> Pour les endpoints `PUBLIC`, retirer `-H "Authorization..."`. Pour les tests avec rôles, utiliser un JWT contenant le rôle voulu. Les corps sont des exemples minimaux ; adapter les IDs existants en base.

### 6.1 Auth / sécurité

```bash
curl -X POST "$BASE/api/auth/inscription/citoyen" "${JSON[@]}" -d '{"email":"citoyen@test.bi","motDePasse":"Passw0rd!","prenom":"Jean","nom":"Doe","telephone":"25761234567"}'
curl -X POST "$BASE/api/auth/inscription/entreprise" "${JSON[@]}" -d '{"email":"entreprise@test.bi","motDePasse":"Passw0rd!","nomOfficiel":"Societe Test","telephone":"25771234567"}'
curl "$BASE/api/auth/inscription/options"
curl -X POST "$BASE/api/auth/inscription" "${JSON[@]}" -d '{"typeCompte":"CITOYEN","citoyen":{"email":"unifie@test.bi","motDePasse":"Passw0rd!","prenom":"Marie","nom":"Ndi"}}'
curl -X POST "$BASE/api/auth/connexion" "${JSON[@]}" -d '{"email":"citoyen@test.bi","motDePasse":"Passw0rd!"}'
curl -X POST "$BASE/api/auth/deconnexion"
curl "$BASE/api/auth/moi" "${AUTH[@]}"
curl -X PUT "$BASE/api/auth/moi" "${AUTH[@]}" "${JSON[@]}" -d '{"telephone":"25761234567","codeLangue":"FR"}'
curl -X PUT "$BASE/api/auth/mot-de-passe" "${AUTH[@]}" "${JSON[@]}" -d '{"ancienMotDePasse":"Passw0rd!","nouveauMotDePasse":"NewPassw0rd!"}'
curl -X POST "$BASE/api/auth/mot-de-passe/oublie" "${JSON[@]}" -d '{"email":"citoyen@test.bi"}'
curl -X POST "$BASE/api/auth/mot-de-passe/reinitialiser" "${JSON[@]}" -d '{"jeton":"TOKEN_RECUP","nouveauMotDePasse":"NewPassw0rd!"}'
curl -X POST "$BASE/api/auth/verification/email/demander" "${AUTH[@]}"
curl -X POST "$BASE/api/auth/verification/email/confirmer" "${AUTH[@]}" "${JSON[@]}" -d '{"code":"123456"}'
curl -X POST "$BASE/api/auth/verification/telephone/demander" "${AUTH[@]}"
curl -X POST "$BASE/api/auth/verification/telephone/confirmer" "${AUTH[@]}" "${JSON[@]}" -d '{"code":"123456"}'
curl "$BASE/api/auth/sessions" "${AUTH[@]}"
curl -X DELETE "$BASE/api/auth/sessions/1" "${AUTH[@]}"
curl "$BASE/api/roles" "${AUTH[@]}"
curl "$BASE/api/permissions" "${AUTH[@]}"
curl -X PUT "$BASE/api/roles/1/permissions" "${AUTH[@]}" "${JSON[@]}" -d '{"permissions":["UTILISATEUR_CONSULTER"]}'
curl "$BASE/api/utilisateurs?statut=ACTIF&recherche=jean" "${AUTH[@]}"
curl "$BASE/api/utilisateurs/1" "${AUTH[@]}"
curl -X PATCH "$BASE/api/utilisateurs/1/statut" "${AUTH[@]}" "${JSON[@]}" -d '{"statut":"SUSPENDU"}'
curl -X DELETE "$BASE/api/utilisateurs/1" "${AUTH[@]}"
```

### 6.2 Profils / entreprises / admin public / vérification / audit

```bash
curl "$BASE/api/citoyens/moi" "${AUTH[@]}"
curl -X PUT "$BASE/api/citoyens/moi" "${AUTH[@]}" "${JSON[@]}" -d '{"prenom":"Jean","nom":"Doe","telephone":"25761234567"}'
curl -X PUT "$BASE/api/citoyens/moi/localisation" "${AUTH[@]}" "${JSON[@]}" -d '{"provinceId":1,"communeId":1,"zoneId":1,"collineId":1}'
curl "$BASE/api/citoyens/moi/competences" "${AUTH[@]}"
curl -X POST "$BASE/api/citoyens/moi/competences" "${AUTH[@]}" "${JSON[@]}" -d '{"libelle":"Java","niveau":"AVANCE"}'
curl -X PUT "$BASE/api/citoyens/moi/competences/1" "${AUTH[@]}" "${JSON[@]}" -d '{"libelle":"Spring Boot","niveau":"AVANCE"}'
curl -X DELETE "$BASE/api/citoyens/moi/competences/1" "${AUTH[@]}"
curl "$BASE/api/citoyens/moi/specialites" "${AUTH[@]}"
curl -X POST "$BASE/api/citoyens/moi/specialites" "${AUTH[@]}" "${JSON[@]}" -d '{"specialiteId":1}'
curl -X DELETE "$BASE/api/citoyens/moi/specialites/1" "${AUTH[@]}"
curl "$BASE/api/citoyens" "${AUTH[@]}"
curl "$BASE/api/citoyens/1" "${AUTH[@]}"
curl "$BASE/api/entreprises/moi" "${AUTH[@]}"
curl -X PUT "$BASE/api/entreprises/moi" "${AUTH[@]}" "${JSON[@]}" -d '{"nomOfficiel":"Societe Test","telephoneEntreprise":"25771234567"}'
curl "$BASE/api/entreprises?statut=VERIFIEE" "${AUTH[@]}"
curl "$BASE/api/entreprises/1" "${AUTH[@]}"
curl -X POST "$BASE/api/entreprises/1/verifications" "${AUTH[@]}" "${JSON[@]}" -d '{"resultat":"CONFORME","observations":"OK"}'
curl -X POST "$BASE/api/entreprises/1/decisions" "${AUTH[@]}" "${JSON[@]}" -d '{"decision":"APPROUVEE","motif":"Dossier complet"}'
curl "$BASE/api/public/specialites"
curl -X POST "$BASE/api/specialites" "${AUTH[@]}" "${JSON[@]}" -d '{"libelle":"Developpement web","description":"Specialite"}'
curl "$BASE/api/entreprises/me" "${AUTH[@]}"
curl -X PUT "$BASE/api/entreprises/me" "${AUTH[@]}" "${JSON[@]}" -d '{"nomOfficiel":"Societe Test","adresse":"Bujumbura"}'
curl "$BASE/api/entreprises/me/activites" "${AUTH[@]}"
curl -X POST "$BASE/api/entreprises/me/activites" "${AUTH[@]}" "${JSON[@]}" -d '{"libelle":"Conseil","description":"Conseil IT","secteurActiviteId":1}'
curl -X DELETE "$BASE/api/entreprises/me/activites/1" "${AUTH[@]}"
curl "$BASE/api/entreprises/me/specialites" "${AUTH[@]}"
curl -X POST "$BASE/api/entreprises/me/specialites" "${AUTH[@]}" "${JSON[@]}" -d '{"libelle":"IT"}'
curl -X DELETE "$BASE/api/entreprises/me/specialites/1" "${AUTH[@]}"
curl "$BASE/api/entreprises/me/zones-intervention" "${AUTH[@]}"
curl -X POST "$BASE/api/entreprises/me/zones-intervention" "${AUTH[@]}" "${JSON[@]}" -d '{"provinceId":1,"communeId":1,"libelleZone":"Centre ville"}'
curl -X DELETE "$BASE/api/entreprises/me/zones-intervention/1" "${AUTH[@]}"
curl -X POST "$BASE/api/admin-public/demandes" "${AUTH[@]}" "${JSON[@]}" -d '{"institutionId":1,"fonction":"Agent","telephoneProfessionnel":"25761234567"}'
curl "$BASE/api/admin-public/demandes/moi" "${AUTH[@]}"
curl "$BASE/api/admin-public/demandes/moi/1/documents" "${AUTH[@]}"
curl -X POST "$BASE/api/admin-public/demandes/moi/1/documents" "${AUTH[@]}" "${JSON[@]}" -d '{"documentId":1,"typeJustificatif":"CNI"}'
curl "$BASE/api/admin-public/demandes?statut=EN_ATTENTE" "${AUTH[@]}"
curl "$BASE/api/admin-public/demandes/1" "${AUTH[@]}"
curl "$BASE/api/admin-public/demandes/1/documents" "${AUTH[@]}"
curl -X POST "$BASE/api/admin-public/demandes/1/verifications" "${AUTH[@]}" "${JSON[@]}" -d '{"resultat":"CONFORME","observations":"OK"}'
curl -X POST "$BASE/api/admin-public/demandes/1/decisions" "${AUTH[@]}" "${JSON[@]}" -d '{"decision":"APPROUVEE","motif":"OK"}'
curl "$BASE/api/admin-public/moi" "${AUTH[@]}"
curl -X PUT "$BASE/api/admin-public/moi" "${AUTH[@]}" "${JSON[@]}" -d '{"fonction":"Chef service","telephoneProfessionnel":"25761234567"}'
curl "$BASE/api/admin-public/profils?institutionId=1" "${AUTH[@]}"
curl -X POST "$BASE/api/verifications-entreprises/demandes" "${AUTH[@]}" "${JSON[@]}" -d '{"note":"Premiere demande"}'
curl "$BASE/api/verifications-entreprises/demandes" "${AUTH[@]}"
curl -X POST "$BASE/api/verifications-entreprises/demandes/1/documents" "${AUTH[@]}" "${JSON[@]}" -d '{"documentId":1,"typePiece":"RCCM"}'
curl "$BASE/api/verifications-entreprises/demandes/1/historique" "${AUTH[@]}"
curl -X POST "$BASE/api/verifications-entreprises/demandes/1/decider" "${AUTH[@]}" "${JSON[@]}" -d '{"decision":"APPROUVEE","motif":"OK"}'
curl "$BASE/api/audit/journaux?limite=50" "${AUTH[@]}"
curl "$BASE/api/audit/journaux/utilisateur/1?limite=50" "${AUTH[@]}"
curl "$BASE/api/audit/evenements?limite=50" "${AUTH[@]}"
curl "$BASE/api/audit/securite?limite=50" "${AUTH[@]}"
```

### 6.3 Marché BSS

```bash
curl "$BASE/api/marche/categories" "${AUTH[@]}"
curl -X POST "$BASE/api/marche/categories" "${AUTH[@]}" "${JSON[@]}" -d '{"code":"IT","libelle":"Informatique","description":"Produits IT"}'
curl "$BASE/api/marche/favoris" "${AUTH[@]}"
curl -X POST "$BASE/api/marche/favoris" "${AUTH[@]}" "${JSON[@]}" -d '{"produitId":1}'
curl -X DELETE "$BASE/api/marche/favoris/produit/1" "${AUTH[@]}"
curl "$BASE/api/marche/produits/1/images" "${AUTH[@]}"
curl -X POST "$BASE/api/marche/produits/1/images" "${AUTH[@]}" "${JSON[@]}" -d '{"documentId":1,"ordre":1,"principale":true}'
curl -X DELETE "$BASE/api/marche/produits/1/images/1" "${AUTH[@]}"
curl "$BASE/api/marche/moderation/signalements?statut=EN_ATTENTE" "${AUTH[@]}"
curl -X POST "$BASE/api/marche/moderation/signalements/1/decider" "${AUTH[@]}" "${JSON[@]}" -d '{"action":"MASQUER","commentaire":"Contenu invalide"}'
curl "$BASE/api/marche/produits?page=0&size=20&sort=nom,asc" "${AUTH[@]}"
curl "$BASE/api/marche/produits/me?page=0&size=20" "${AUTH[@]}"
curl "$BASE/api/marche/produits/reference/6e1a8b28-1d58-4b4a-8c1a-0a3c0f0a0001" "${AUTH[@]}"
curl "$BASE/api/marche/produits/1" "${AUTH[@]}"
curl -X POST "$BASE/api/marche/produits" "${AUTH[@]}" "${JSON[@]}" -d '{"nom":"Ordinateur","description":"Occasion","prix":350000,"quantiteDisponible":2,"categorieId":1}'
curl -X PUT "$BASE/api/marche/produits/1" "${AUTH[@]}" "${JSON[@]}" -d '{"nom":"Ordinateur","prix":320000,"quantiteDisponible":2,"categorieId":1}'
curl -X POST "$BASE/api/marche/produits/1/publier" "${AUTH[@]}"
curl -X DELETE "$BASE/api/marche/produits/1" "${AUTH[@]}"
curl -X POST "$BASE/api/marche/produits/1/signalements" "${AUTH[@]}" "${JSON[@]}" -d '{"motif":"TROMPEUR","description":"Prix incorrect"}'
```

### 6.4 Opportunités / appels d’offres / recommandations

```bash
curl "$BASE/api/opportunites?page=0&size=20" "${AUTH[@]}"
curl "$BASE/api/opportunites/1" "${AUTH[@]}"
curl -X POST "$BASE/api/opportunites" "${AUTH[@]}" "${JSON[@]}" -d '{"typeOpportunite":"EMPLOI","titre":"Stage","description":"Stage backend","organisationNom":"BSS","dateLimite":"2026-12-31"}'
curl -X POST "$BASE/api/opportunites/1/publier" "${AUTH[@]}"
curl -X POST "$BASE/api/opportunites/candidatures" "${AUTH[@]}" "${JSON[@]}" -d '{"opportuniteId":1,"message":"Candidature"}'
curl "$BASE/api/opportunites/candidatures/me" "${AUTH[@]}"
curl "$BASE/api/appels-offres?page=0&size=20" "${AUTH[@]}"
curl "$BASE/api/appels-offres/1" "${AUTH[@]}"
curl -X POST "$BASE/api/appels-offres" "${AUTH[@]}" "${JSON[@]}" -d '{"titre":"Appel d offres","description":"Fourniture","organismeNom":"BSS"}'
curl -X POST "$BASE/api/appels-offres/1/publier" "${AUTH[@]}"
curl "$BASE/api/recommandations/pour-moi" "${AUTH[@]}"
```

### 6.5 Paiements / abonnements / notifications

```bash
curl -X POST "$BASE/api/payments/initiate" "${AUTH[@]}" "${JSON[@]}" -d '{"orderId":1,"phoneNumber":"+25761234567","amount":10000}'
curl "$BASE/api/payments/TXN-20261216-00001/status" "${AUTH[@]}"
curl "$BASE/api/payments/history?orderId=1" "${AUTH[@]}"
curl "$BASE/api/payments/me?orderId=1" "${AUTH[@]}"
curl -X POST "$BASE/api/webhooks/payment" "${JSON[@]}" -d '{"reference":"TXN-20261216-00001","status":"SUCCESS"}'
curl -X POST "$BASE/api/paiements/initier" "${AUTH[@]}" "${JSON[@]}" -d '{"souscriptionId":1,"canal":"LUMICASH","montant":10000,"devise":"FBu","referenceExterne":"EXT-1"}'
curl -X POST "$BASE/api/paiements/1/confirmer-succes?referenceProvider=EXT-1" "${AUTH[@]}"
curl "$BASE/api/paiements/historique" "${AUTH[@]}"
curl "$BASE/api/paiements/me" "${AUTH[@]}"
curl -X POST "$BASE/api/paiements/webhook" "${JSON[@]}" -d '{"referenceInterne":"TXN-...","statut":"SUCCESS","message":"OK"}'
curl "$BASE/api/abonnements/formules" "${AUTH[@]}"
curl -X POST "$BASE/api/abonnements/souscrire/1" "${AUTH[@]}"
curl "$BASE/api/abonnements/mon-abonnement" "${AUTH[@]}"
curl "$BASE/api/abonnements/historique" "${AUTH[@]}"
curl "$BASE/api/notifications" "${AUTH[@]}"
curl "$BASE/api/notifications/non-lues/compteur" "${AUTH[@]}"
curl -X PATCH "$BASE/api/notifications/1/lue" "${AUTH[@]}"
curl "$BASE/api/notifications/preferences" "${AUTH[@]}"
curl -X PUT "$BASE/api/notifications/preferences" "${AUTH[@]}" "${JSON[@]}" -d '{"typeNotification":"NOUVEAU_PRODUIT","canal":"IN_APP","estActif":true}'
```

### 6.6 Services publics / procédures / informations

```bash
curl "$BASE/api/public/services?institutionId=1&categorieId=1&q=carte"
curl "$BASE/api/public/services/1"
curl "$BASE/api/public/categories-services"
curl "$BASE/api/services" "${AUTH[@]}"
curl "$BASE/api/services/1" "${AUTH[@]}"
curl -X POST "$BASE/api/services" "${AUTH[@]}" "${JSON[@]}" -d '{"institutionId":1,"categorieId":1,"nom":"Carte identite","description":"Delivrance carte","cout":5000,"devise":"FBu"}'
curl -X PUT "$BASE/api/services/1" "${AUTH[@]}" "${JSON[@]}" -d '{"institutionId":1,"nom":"Carte identite","description":"Mise a jour","cout":5000}'
curl -X PATCH "$BASE/api/services/1/statut?statut=PUBLIE" "${AUTH[@]}"
curl -X DELETE "$BASE/api/services/1" "${AUTH[@]}"
curl -X POST "$BASE/api/categories-services" "${AUTH[@]}" "${JSON[@]}" -d '{"code":"ETAT_CIVIL","libelle":"Etat civil"}'
curl "$BASE/api/services/1/horaires" "${AUTH[@]}"
curl -X POST "$BASE/api/services/1/horaires" "${AUTH[@]}" "${JSON[@]}" -d '{"jour":"LUNDI","heureOuverture":"08:00","heureFermeture":"17:00","estFerme":false}'
curl -X PUT "$BASE/api/horaires/1" "${AUTH[@]}" "${JSON[@]}" -d '{"jour":"MARDI","heureOuverture":"08:00","heureFermeture":"17:00","estFerme":false}'
curl -X DELETE "$BASE/api/horaires/1" "${AUTH[@]}"
curl "$BASE/api/services/1/contacts" "${AUTH[@]}"
curl -X POST "$BASE/api/services/1/contacts" "${AUTH[@]}" "${JSON[@]}" -d '{"typeContact":"EMAIL","valeur":"service@bss.bi"}'
curl -X PUT "$BASE/api/contacts/1" "${AUTH[@]}" "${JSON[@]}" -d '{"typeContact":"TELEPHONE","valeur":"25761234567"}'
curl -X DELETE "$BASE/api/contacts/1" "${AUTH[@]}"
curl "$BASE/api/public/services/1/procedures"
curl "$BASE/api/public/procedures"
curl "$BASE/api/public/procedures/1"
curl "$BASE/api/procedures" "${AUTH[@]}"
curl "$BASE/api/services/1/procedures" "${AUTH[@]}"
curl -X POST "$BASE/api/services/1/procedures" "${AUTH[@]}" "${JSON[@]}" -d '{"titre":"Depot dossier","description":"Etapes","delaiTraitement":"7 jours"}'
curl -X POST "$BASE/api/procedures" "${AUTH[@]}" "${JSON[@]}" -d '{"serviceId":1,"titre":"Depot dossier","description":"Etapes"}'
curl "$BASE/api/procedures/1" "${AUTH[@]}"
curl -X PUT "$BASE/api/procedures/1" "${AUTH[@]}" "${JSON[@]}" -d '{"titre":"Depot dossier v2","description":"Etapes"}'
curl -X PATCH "$BASE/api/procedures/1/statut?statut=PUBLIE" "${AUTH[@]}"
curl -X DELETE "$BASE/api/procedures/1" "${AUTH[@]}"
curl "$BASE/api/procedures/1/etapes" "${AUTH[@]}"
curl -X POST "$BASE/api/procedures/1/etapes" "${AUTH[@]}" "${JSON[@]}" -d '{"ordreAffichage":1,"titre":"Depot","description":"Depot au guichet"}'
curl -X PUT "$BASE/api/etapes/1" "${AUTH[@]}" "${JSON[@]}" -d '{"ordreAffichage":1,"titre":"Depot","description":"Mise a jour"}'
curl -X DELETE "$BASE/api/etapes/1" "${AUTH[@]}"
curl "$BASE/api/procedures/1/exigences" "${AUTH[@]}"
curl -X POST "$BASE/api/procedures/1/exigences" "${AUTH[@]}" "${JSON[@]}" -d '{"libelle":"Photo","description":"Photo recente","estObligatoire":true}'
curl -X PUT "$BASE/api/exigences/1" "${AUTH[@]}" "${JSON[@]}" -d '{"libelle":"Photo","description":"Photo 4x4","estObligatoire":true}'
curl -X DELETE "$BASE/api/exigences/1" "${AUTH[@]}"
curl "$BASE/api/procedures/1/documents" "${AUTH[@]}"
curl -X POST "$BASE/api/procedures/1/documents" "${AUTH[@]}" "${JSON[@]}" -d '{"documentId":1,"libelle":"Formulaire","estObligatoire":true}'
curl -X DELETE "$BASE/api/documents-procedures/1" "${AUTH[@]}"
curl "$BASE/api/public/informations?institutionId=1"
curl "$BASE/api/public/informations/1"
curl "$BASE/api/informations" "${AUTH[@]}"
curl "$BASE/api/informations/1" "${AUTH[@]}"
curl -X POST "$BASE/api/informations" "${AUTH[@]}" "${JSON[@]}" -d '{"institutionId":1,"titre":"Information","contenu":"Contenu","typeInformation":"GENERAL"}'
curl -X PUT "$BASE/api/informations/1" "${AUTH[@]}" "${JSON[@]}" -d '{"institutionId":1,"titre":"Information v2","contenu":"Contenu"}'
curl -X PATCH "$BASE/api/informations/1/statut?statut=PUBLIE" "${AUTH[@]}"
curl -X DELETE "$BASE/api/informations/1" "${AUTH[@]}"
```

### 6.7 Institutions / géographie / langues

```bash
curl "$BASE/api/public/institutions"
curl "$BASE/api/public/institutions/1"
curl "$BASE/api/institutions" "${AUTH[@]}"
curl "$BASE/api/institutions/1" "${AUTH[@]}"
curl -X POST "$BASE/api/institutions" "${AUTH[@]}" "${JSON[@]}" -d '{"nomOfficiel":"Ministere test","typeInstitution":"MINISTERE","adresse":"Bujumbura"}'
curl -X PUT "$BASE/api/institutions/1" "${AUTH[@]}" "${JSON[@]}" -d '{"nomOfficiel":"Ministere test","telephone":"25761234567"}'
curl -X DELETE "$BASE/api/institutions/1" "${AUTH[@]}"
curl "$BASE/api/public/geographie/provinces"
curl "$BASE/api/public/geographie/provinces/1/communes"
curl "$BASE/api/public/geographie/communes/1/zones"
curl "$BASE/api/public/geographie/zones/1/collines"
curl "$BASE/api/public/geographie/localisations?communeId=1"
curl -X POST "$BASE/api/geographie/provinces" "${AUTH[@]}" "${JSON[@]}" -d '{"code":"BUJ","nom":"Bujumbura"}'
curl -X POST "$BASE/api/geographie/communes" "${AUTH[@]}" "${JSON[@]}" -d '{"provinceId":1,"code":"CEN","nom":"Centre"}'
curl -X POST "$BASE/api/geographie/zones" "${AUTH[@]}" "${JSON[@]}" -d '{"communeId":1,"code":"Z1","nom":"Zone 1"}'
curl -X POST "$BASE/api/geographie/collines" "${AUTH[@]}" "${JSON[@]}" -d '{"zoneId":1,"code":"C1","nom":"Colline 1"}'
curl -X POST "$BASE/api/geographie/localisations" "${AUTH[@]}" "${JSON[@]}" -d '{"provinceId":1,"communeId":1,"zoneId":1,"adresse":"Avenue test","latitude":-3.38,"longitude":29.36}'
curl "$BASE/api/geolocalisation/provinces" "${AUTH[@]}"
curl "$BASE/api/geolocalisation/communes?provinceId=1" "${AUTH[@]}"
curl "$BASE/api/public/langues"
curl "$BASE/api/public/traductions/FR"
curl "$BASE/api/public/traductions/FR/BIENVENUE"
curl -X POST "$BASE/api/langues" "${AUTH[@]}" "${JSON[@]}" -d '{"code":"FR","libelle":"Francais","estDefaut":true}'
curl -X POST "$BASE/api/traductions" "${AUTH[@]}" "${JSON[@]}" -d '{"cle":"BIENVENUE","langueCode":"FR","texte":"Bienvenue"}'
curl "$BASE/api/langues/preference" "${AUTH[@]}"
curl -X PUT "$BASE/api/langues/preference" "${AUTH[@]}" "${JSON[@]}" -d '{"codeLangue":"FR"}'
```

### 6.8 CMS / documents / assistance / statistiques

```bash
curl "$BASE/api/public/cms/pages"
curl "$BASE/api/public/cms/pages/ACCUEIL"
curl "$BASE/api/cms/pages" "${AUTH[@]}"
curl "$BASE/api/cms/pages/1" "${AUTH[@]}"
curl -X POST "$BASE/api/cms/pages" "${AUTH[@]}" "${JSON[@]}" -d '{"code":"ACCUEIL","titre":"Accueil"}'
curl -X PUT "$BASE/api/cms/pages/1" "${AUTH[@]}" "${JSON[@]}" -d '{"code":"ACCUEIL","titre":"Accueil v2"}'
curl -X PATCH "$BASE/api/cms/pages/1/statut?statut=PUBLIE" "${AUTH[@]}"
curl -X DELETE "$BASE/api/cms/pages/1" "${AUTH[@]}"
curl "$BASE/api/cms/pages/1/sections" "${AUTH[@]}"
curl -X POST "$BASE/api/cms/pages/1/sections" "${AUTH[@]}" "${JSON[@]}" -d '{"code":"HERO","titre":"Bienvenue","contenu":"Texte","ordreAffichage":1,"estVisible":true}'
curl -X PUT "$BASE/api/cms/sections/1" "${AUTH[@]}" "${JSON[@]}" -d '{"code":"HERO","titre":"Bienvenue","contenu":"Texte"}'
curl -X DELETE "$BASE/api/cms/sections/1" "${AUTH[@]}"
curl "$BASE/api/cms/sections/1/cartes" "${AUTH[@]}"
curl -X POST "$BASE/api/cms/sections/1/cartes" "${AUTH[@]}" "${JSON[@]}" -d '{"titre":"Carte","description":"Desc","lien":"/services","ordreAffichage":1}'
curl -X PUT "$BASE/api/cms/cartes/1" "${AUTH[@]}" "${JSON[@]}" -d '{"titre":"Carte v2","description":"Desc"}'
curl -X DELETE "$BASE/api/cms/cartes/1" "${AUTH[@]}"
curl "$BASE/api/cms/medias" "${AUTH[@]}"
curl -X POST "$BASE/api/cms/medias" "${AUTH[@]}" "${JSON[@]}" -d '{"documentId":1,"legende":"Logo","ordreAffichage":1}'
curl -X DELETE "$BASE/api/cms/medias/1" "${AUTH[@]}"
curl "$BASE/api/cms/pages/1/versions" "${AUTH[@]}"
curl -X POST "$BASE/api/documents" "${AUTH[@]}" -F "fichier=@/chemin/fichier.pdf" -F "typeDocumentId=1" -F "nomOriginal=fichier.pdf"
curl "$BASE/api/documents/moi" "${AUTH[@]}"
curl "$BASE/api/documents?type=CNI" "${AUTH[@]}"
curl "$BASE/api/documents/1" "${AUTH[@]}"
curl "$BASE/api/documents/1/telecharger" "${AUTH[@]}" -o fichier.pdf
curl -X DELETE "$BASE/api/documents/1" "${AUTH[@]}"
curl "$BASE/api/public/types-documents"
curl -X POST "$BASE/api/types-documents" "${AUTH[@]}" "${JSON[@]}" -d '{"code":"CNI","libelle":"Carte nationale","description":"Piece identite"}'
curl "$BASE/api/regles-acces-documents?typeDocumentId=1&roleId=1" "${AUTH[@]}"
curl -X POST "$BASE/api/regles-acces-documents" "${AUTH[@]}" "${JSON[@]}" -d '{"typeDocumentId":1,"roleId":1,"action":"LIRE","estAutorise":true}'
curl -X DELETE "$BASE/api/regles-acces-documents/1" "${AUTH[@]}"
curl -X POST "$BASE/api/assistance/demandes" "${AUTH[@]}" "${JSON[@]}" -d '{"typeDemande":"RECLAMATION","titre":"Probleme","description":"Description","institutionId":1}'
curl "$BASE/api/assistance/demandes/moi" "${AUTH[@]}"
curl "$BASE/api/assistance/demandes/moi/1" "${AUTH[@]}"
curl "$BASE/api/assistance/demandes/moi/1/messages" "${AUTH[@]}"
curl -X POST "$BASE/api/assistance/demandes/moi/1/messages" "${AUTH[@]}" "${JSON[@]}" -d '{"contenu":"Bonjour","estInterne":false}'
curl -X POST "$BASE/api/assistance/demandes/moi/1/pieces-jointes" "${AUTH[@]}" "${JSON[@]}" -d '{"documentId":1,"messageId":1}'
curl -X DELETE "$BASE/api/assistance/demandes/moi/1" "${AUTH[@]}"
curl "$BASE/api/assistance/demandes?statut=EN_ATTENTE&institutionId=1" "${AUTH[@]}"
curl "$BASE/api/assistance/demandes/1" "${AUTH[@]}"
curl "$BASE/api/assistance/demandes/1/messages" "${AUTH[@]}"
curl -X POST "$BASE/api/assistance/demandes/1/messages" "${AUTH[@]}" "${JSON[@]}" -d '{"contenu":"Reponse agent","estInterne":false}'
curl "$BASE/api/assistance/demandes/1/pieces-jointes" "${AUTH[@]}"
curl -X POST "$BASE/api/assistance/demandes/1/pieces-jointes" "${AUTH[@]}" "${JSON[@]}" -d '{"documentId":1}'
curl "$BASE/api/assistance/demandes/1/historique" "${AUTH[@]}"
curl -X PATCH "$BASE/api/assistance/demandes/1/statut" "${AUTH[@]}" "${JSON[@]}" -d '{"statut":"EN_COURS"}'
curl -X DELETE "$BASE/api/assistance/demandes/1" "${AUTH[@]}"
curl -X POST "$BASE/api/demandes-administratives" "${AUTH[@]}" "${JSON[@]}" -d '{"typeDemande":"DEMANDE","titre":"Attestation","description":"Description","institutionId":1}'
curl "$BASE/api/demandes-administratives?statut=EN_ATTENTE" "${AUTH[@]}"
curl "$BASE/api/demandes-administratives/1" "${AUTH[@]}"
curl -X PATCH "$BASE/api/demandes-administratives/1/statut" "${AUTH[@]}" "${JSON[@]}" -d '{"statut":"TRAITEE"}'
curl "$BASE/api/statistiques/tableau-de-bord" "${AUTH[@]}"
```

---

## 7. Recommandations d’intégration frontend

1. **Ne pas faire confiance au libellé Swagger « public »** : seuls `GET /api/public/**`, auth et webhooks sont réellement publics.
2. **Gérer deux formats d’erreur** : `ErreurResponse` et format manuel 401/403.
3. **Bloquer l’usage de `/api/paiements/{id}/confirmer-succes` depuis le frontend** ; utiliser le webhook backend en production.
4. **Pour le paiement Mobile Money**, choisir un seul flux :
   - simulation : `/api/payments/*` + `/api/webhooks/payment` ;
   - abonnement interne : `/api/paiements/*` + `/api/paiements/webhook`.
5. **Regarder les codes HTTP et le corps** : plusieurs `POST` renvoient `201`, d’autres `200`, certains `204` sans corps.
6. **Prévoir des écrans d’erreur 400 avec `details`** pour afficher les erreurs de validation champ par champ.
7. **Pour les rôles**, tester le JWT renvoyé par `/api/auth/connexion` et vérifier les claims `roles` et `permissions`.
8. **Éviter de manipuler directement les entités exposees** (objets `utilisateur`, `souscription`, `produit`, etc. dans certaines réponses) : leurs champs peuvent varier.

---

## 8. Conclusion

Le backend BSS expose une surface REST très large et majoritairement opérationnelle : authentification, profils, marchés, opportunités, services publics, CMS, documents, assistance, notifications, statistiques, paiements et abonnements. Les API d’historique demandées existent et sont utilisables :

- `GET /api/paiements/historique`
- `GET /api/paiements/me`
- `GET /api/abonnements/historique`
- `GET /api/payments/history` et `GET /api/payments/me` pour la simulation

Les points bloquants avant intégration frontend définitive sont surtout de nature contractuelle et sécuritaire : DTO vs entités, endpoints publics mal exposés, `/me` simulation non filtré, confirmation de paiement non protégée, webhooks insuffisamment sécurisés et doublons fonctionnels.
