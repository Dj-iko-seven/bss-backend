# Paiements et remboursements BSS

## Modes disponibles

- `STRIPE_TEST` crée une session Stripe Checkout avec une clé `sk_test_` et confirme le paiement uniquement par webhook Stripe signé.
- `SIMULATION` est entièrement interne à BSS. Il n’appelle jamais Stripe et affiche qu’aucun argent réel n’est transféré.
- Un remboursement utilise toujours le mode de la transaction initiale. La simulation crée une confirmation interne; Stripe crée un remboursement test idempotent par référence.

Stripe utilise l’unité mineure de chaque devise. Le franc burundais BIF est une devise sans décimales; une transaction de 5 000 BIF est envoyée comme 5 000 unités. [Référence Stripe sur les devises](https://docs.stripe.com/currencies).

## Configuration

Définir dans l’environnement backend :

- `STRIPE_SECRET_KEY` : clé `sk_test_...` obligatoire pour Stripe Checkout et remboursements Stripe test.
- `STRIPE_PUBLISHABLE_KEY` : clé publique destinée au frontend; ne jamais y mettre la clé secrète.
- `STRIPE_WEBHOOK_SECRET` : secret `whsec_...` obtenu pour l’endpoint webhook Stripe.
- `STRIPE_SUCCESS_URL` et `STRIPE_CANCEL_URL` : URLs du frontend.

Sans clé Stripe de test, les opérations Stripe retournent une indisponibilité. Aucune clé secrète n’est incluse dans le code.

## Routes

- `POST /api/paiements/stripe-test/checkout` `{ "souscriptionId": 1 }` — crée une session Checkout à partir du prix d’abonnement conservé côté serveur.
- `POST /api/paiements/simulation` `{ "souscriptionId": 1, "resultat": "SUCCESS|FAILED|CANCELED|EXPIRED|PENDING" }` — exécute un scénario interne.
- `POST /api/paiements/webhooks/stripe` — reçoit les événements Stripe et vérifie `Stripe-Signature` sur le corps brut.
- `GET /api/paiements/mes-paiements`, `GET /api/paiements/{id}` — historique et détail appartenant à l’utilisateur connecté.
- `POST /api/remboursements` et `GET /api/remboursements/mes-demandes` — demande et suivi du vendeur.
- `GET /api/admin/remboursements`, puis `/approuver`, `/rejeter`, `/executer` — opérations réservées au super administrateur.

Le remboursement manuel demande une référence vérifiée et un commentaire d’administration. Son exécution est auditée. Stripe n’est jamais appelé pour une transaction `SIMULATION`.

## Limites

Les tests locaux utilisent H2 et n’appellent pas Stripe. Les scénarios Stripe réels en mode test exigent une clé de test et un webhook Stripe CLI/Dashboard configuré. Le frontend React est un dépôt séparé et n’est pas inclus ici.
