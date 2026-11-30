# pret-materiel-service — CampusShare+

Microservice Spring Boot du **prêt de matériel** (CampusShare+), construit sur la même base technique que `exchange-service`.

## Technologies
- Java 21, Spring Boot 3.3.5
- Spring Web, Spring Data JPA / Hibernate, Bean Validation
- MySQL (`loan_db`), Eureka Client
- Swagger / OpenAPI, Actuator
- **RabbitMQ n'est pas inclus** dans cette version, conformément au choix de différer la messagerie.

## Démarrage
1. Démarrer MySQL (utilisateur `root`). Si un mot de passe est défini, configurer `DB_PASSWORD` dans les variables d'environnement IntelliJ.
2. (Optionnel) Démarrer Eureka sur `http://localhost:8761`. Sans Eureka, le service démarre quand même ; des avertissements de connexion sont possibles.
3. Ouvrir le dossier `pret-materiel-service` dans IntelliJ et lancer `LoanServiceApplication`.
4. Swagger : http://localhost:8085/swagger-ui.html
5. Health : http://localhost:8085/actuator/health

La base `loan_db` et les tables sont créées/actualisées automatiquement par Hibernate (`ddl-auto=update`).

## Identification utilisateur
Comme dans `exchange-service`, en attendant la Gateway/JWT, les endpoints réservés aux participants utilisent l'en-tête `X-User-Id` contenant l'UUID de l'utilisateur.

## Modèle métier
- `Loan`: exchangeId, listingId, borrowerId, lenderId, startDate, dueDate, returnedAt, status.
- `ConditionReport`: phase `BEFORE` ou `AFTER`, notes, photoUrl, createdAt.
- `Reminder`: sendAt, sent.
- Statuts : `ACTIVE`, `RETURNED`, `LATE`. Un prêt passe automatiquement à `LATE` lorsque `dueDate` est dépassée et qu'il n'est pas retourné.

## API
| Méthode | Endpoint | Description |
|---|---|---|
| POST | `/api/loans` | Créer un prêt (endpoint technique d'intégration/test ; Exchange l'appellera après acceptation d'un échange `LOAN`) |
| GET | `/api/loans/{id}` | Consulter le détail d'un prêt (participants uniquement) |
| GET | `/api/loans/me?status=ACTIVE` | Lister mes prêts comme emprunteur ou prêteur ; filtre `status` optionnel |
| PATCH | `/api/loans/{id}/handover` | Enregistrer la remise et, si fourni, le rapport `BEFORE` (prêteur uniquement) |
| PATCH | `/api/loans/{id}/return` | Enregistrer le retour et, si fourni, le rapport `AFTER` (emprunteur uniquement) |
| GET | `/api/loans/{id}/reports` | Consulter les rapports d'état (participants uniquement) |
| POST | `/api/loans/{id}/reports` | Ajouter un rapport `BEFORE` ou `AFTER` |

Les six routes GET/PATCH/POST liées au prêt et aux rapports reprennent le contrat de la section **7.4, page 8** du dossier technique. Le POST `/api/loans` est ajouté pour tester la création tant que RabbitMQ n'est pas activé.

## Exemples rapides
Créer un prêt :
```http
POST http://localhost:8085/api/loans
Content-Type: application/json

{
  "exchangeId": "11111111-1111-1111-1111-111111111111",
  "listingId": "22222222-2222-2222-2222-222222222222",
  "borrowerId": "33333333-3333-3333-3333-333333333333",
  "lenderId": "44444444-4444-4444-4444-444444444444",
  "dueDate": "2026-12-10"
}
```
Consulter les prêts d'un utilisateur :
```http
GET http://localhost:8085/api/loans/me
X-User-Id: 33333333-3333-3333-3333-333333333333
```

## Règles importantes / limites actuelles
- Le prêteur enregistre la remise ; l'emprunteur confirme le retour.
- Un rapport `BEFORE` peut être transmis dans le corps du PATCH de remise (ou créé avant via POST `/reports`) ; un rapport `AFTER` peut être transmis dans le PATCH de retour (ou créé après via POST `/reports`).
- Le contrôle des retards s'exécute chaque jour à 08:00 (modifiable dans `application.properties`).
- Les rappels sont planifiés avant l'échéance. Sans RabbitMQ ni service de notification, ils sont seulement marqués comme traités et journalisés : aucun email/push/Telegram n'est envoyé à ce stade.
- Les événements `LoanStarted`, `LoanReturned`, `LoanDueSoon` et `LoanLate` ne sont pas publiés tant que RabbitMQ n'est pas intégré.
- Les identifiants `exchangeId`, `listingId`, `borrowerId`, `lenderId` sont des références logiques : aucune clé étrangère vers les bases des autres microservices.
