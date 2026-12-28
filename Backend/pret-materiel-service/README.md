# pret-materiel-service — CampusShare+

Microservice Spring Boot du **prêt de matériel** (CampusShare+), construit sur la même base technique que `exchange-service`.

## Technologies
- Java 17, Spring Boot 3.3.5
- Spring Web, Spring Data JPA / Hibernate, Bean Validation
- MySQL (`loan_db`), Eureka Client
- Swagger / OpenAPI, Actuator
- OpenFeign (appels synchrones), RabbitMQ (événements), Docker

## Démarrage
1. Démarrer MySQL (utilisateur `root`). Si un mot de passe est défini, configurer `DB_PASSWORD` dans les variables d'environnement IntelliJ.
2. Démarrer RabbitMQ, Eureka (`http://localhost:8761`), puis catalogue, user-service et credit-payment. Sans eux, la création d'un prêt répond 503.
3. Ouvrir le dossier `pret-materiel-service` dans IntelliJ et lancer `LoanServiceApplication`.
4. Swagger : http://localhost:8087/swagger-ui.html
5. Health : http://localhost:8087/actuator/health

La base `loan_db` et les tables sont créées/actualisées automatiquement par Hibernate (`ddl-auto=update`).

## Communication synchrone (OpenFeign + Eureka)
Aucune URL n'est écrite en dur : les services sont retrouvés par leur nom Eureka.

| Client | Service Eureka | Appel | Règle |
|---|---|---|---|
| `CatalogueClient` | `CATALOGUE` | `GET /api/listings/{id}` | L'annonce existe (404), est de type `ITEM` et `AVAILABLE` (409) |
| `UserClient` | `USER-SERVICE` | `GET /api/users/{id}` | L'emprunteur et le prêteur existent (404) et sont actifs (409) |
| `CreditClient` | `CREDIT-PAYMENT` | `GET /api/wallets/me` | Si l'annonce est payante, solde de l'emprunteur suffisant (402) |

Erreurs distantes : service arrêté ou absent d'Eureka → 503, réponse illisible → 502, JWT refusé → 401.

Le solde est seulement vérifié : aucun crédit n'est bloqué ni débité par ce service.

## Docker
Tout est lancé par le `docker-compose.yml` unique, à la racine du projet (voir le [README](../../README.md)).

```
mvn clean install
cd ../..
docker compose --env-file Backend/user-service/.env up -d --build pret-materiel-service
docker logs -f pret-materiel-service
```

Publier l'image sur Docker Hub (remplacer `<username>`) :

```
docker login
docker tag campusshare/pret-materiel-service:1.0 <username>/pret-materiel-service:1.0
docker push <username>/pret-materiel-service:1.0
```

## Identification utilisateur
Comme dans `exchange-service`, en attendant la Gateway/JWT, les endpoints réservés aux participants utilisent l'en-tête `X-User-Id` contenant l'UUID de l'utilisateur.

user-service identifie ses comptes par un nombre. Convention : l'utilisateur `1` correspond à l'UUID `00000000-0000-0000-0000-000000000001`.

`POST /api/loans` et `GET /api/loans/{id}/details` exigent aussi `Authorization: Bearer <JWT>` (obtenu via `POST /api/auth/login`), transmis à user-service.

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
| GET | `/api/loans/{id}/details` | Prêt enrichi avec l'annonce et les deux comptes |
| GET | `/api/loans/me?status=ACTIVE` | Lister mes prêts comme emprunteur ou prêteur ; filtre `status` optionnel |
| PATCH | `/api/loans/{id}/handover` | Enregistrer la remise et, si fourni, le rapport `BEFORE` (prêteur uniquement) |
| PATCH | `/api/loans/{id}/return` | Enregistrer le retour et, si fourni, le rapport `AFTER` (emprunteur uniquement) |
| GET | `/api/loans/{id}/reports` | Consulter les rapports d'état (participants uniquement) |
| POST | `/api/loans/{id}/reports` | Ajouter un rapport `BEFORE` ou `AFTER` |

Les six routes GET/PATCH/POST liées au prêt et aux rapports reprennent le contrat de la section **7.4, page 8** du dossier technique. Le POST `/api/loans` est ajouté tant que la création automatique après acceptation d'un échange n'est pas faite.

## Exemples rapides
Créer un prêt :
```http
POST http://localhost:8087/api/loans
Content-Type: application/json
Authorization: Bearer <JWT>
X-User-Id: 00000000-0000-0000-0000-000000000001

{
  "exchangeId": "11111111-1111-1111-1111-111111111111",
  "listingId": "<id MongoDB de l'annonce>",
  "borrowerId": "00000000-0000-0000-0000-000000000001",
  "lenderId": "00000000-0000-0000-0000-000000000002"
}
```
Consulter les prêts d'un utilisateur :
```http
GET http://localhost:8087/api/loans/me
X-User-Id: 00000000-0000-0000-0000-000000000001
```

## Règles importantes / limites actuelles
- Le prêteur enregistre la remise ; l'emprunteur confirme le retour.
- Un rapport `BEFORE` peut être transmis dans le corps du PATCH de remise (ou créé avant via POST `/reports`) ; un rapport `AFTER` peut être transmis dans le PATCH de retour (ou créé après via POST `/reports`).
- Le contrôle des retards s'exécute chaque jour à 08:00 (modifiable dans `application.properties`).
- Les rappels sont planifiés avant l'échéance. Ils sont publiés dans RabbitMQ (`LoanDueSoon`) ; aucun email/push/Telegram n'est envoyé à ce stade.
- `LoanStarted` et `LoanReturned` sont publiés vers catalogue et notification ; `LoanCreated`, `LoanDueSoon` et `LoanLate` vers notification.
- Les identifiants `exchangeId`, `listingId`, `borrowerId`, `lenderId` sont des références logiques : aucune clé étrangère vers les bases des autres microservices.
