# Credit & Payment Service (`credit-payment-service`)

Microservice n°5 de **CampusShare+** : gestion du portefeuille Campus Credits, blocage/transfert/libération de crédits, commission de 10 %, abonnement Premium (9,9 TND/mois) et intégration Stripe (mode test).

## Prérequis
- Java 17
- MySQL (`credit_payment_db` créé automatiquement si inexistant)
- Eureka Server sur `http://localhost:8761/eureka` (optionnel en local)

## Lancement en local
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
Port : `8085`  
Swagger UI : `http://localhost:8085/swagger-ui.html`

## Endpoints principaux (Section 7.5 du Dossier Technique)
- `GET /api/wallets/me` : consulter solde disponible, crédits bloqués et plafond
- `POST /api/wallets/holds` : bloquer des crédits lors d'une demande d'échange
- `GET /api/wallets/me/transactions` : consulter l'historique des mouvements de crédits
- `POST /api/subscriptions` : souscrire à l'abonnement Premium (9,9 TND/mois)
- `GET /api/subscriptions/me` : consulter l'état de mon abonnement
- `POST /api/payments` : payer une mission (commission 10 %) ou acheter des crédits
- `POST /api/payments/webhook` : réceptionner la confirmation de paiement Stripe
