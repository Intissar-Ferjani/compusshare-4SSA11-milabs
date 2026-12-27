# user-service

Comptes, profils et authentification de CampusShare. Port **8081**. La sécurité est assurée par **Keycloak**.

Rapport complet : [Documentation/Rapport-user-service.md](../../Documentation/Rapport-user-service.md)

## Démarrer

Prérequis : Java 17 et Docker.

> **RabbitMQ** (port 5672) transmet les événements entre services. Sans lui, `user-service` fonctionne, mais les événements sont perdus.

1. Copier `.env.example` en `.env`, puis remplacer chaque `changez-moi`. À faire **avant** le premier démarrage : Keycloak lit ces valeurs une seule fois.
2. Lancer PostgreSQL, Keycloak et la boîte mail de test : `docker compose up -d`
3. Lancer Eureka, puis `UserServiceApplication` (IntelliJ, ou `./mvnw spring-boot:run`), puis la gateway.

| Adresse | Contenu |
|---|---|
| http://localhost:5000/swagger-ui.html | API, via la gateway |
| http://localhost:8180 | Console Keycloak (`KEYCLOAK_ADMIN_*` du `.env`) |
| http://localhost:8025 | Emails envoyés par Keycloak |

Le premier compte ADMIN de CampusShare est celui de `APP_ADMIN_EMAIL` / `APP_ADMIN_PASSWORD`.

## Lancer le service dans Docker

```
./mvnw clean install
docker build -t user-service .
docker compose --profile app up -d
```

Le conteneur `userContainer` répond sur http://localhost:8083/swagger-ui.html (port 8083 du PC vers 8081 du conteneur). Les variables viennent du `.env`. Eureka et RabbitMQ restent lancés sur le PC.

## Événements RabbitMQ

| Événement | Sens | Exchange (topic) | Clé |
|---|---|---|---|
| `UserRegistered` | publié | `user.events` | `user.registered` |
| `UserVerified` | publié une seule fois par compte | `user.events` | `user.verified` |
| `UserSuspended` | reçu, désactive le compte | `moderation.events` | `user.suspended` |

Messages publiés (JSON) : `eventType`, `userId`, `email`, `firstName`, `lastName`, `occurredAt`.
Message attendu pour `UserSuspended` : `eventType`, `userId` (UUID), `reason`, `occurredAt`. Après 5 échecs, il part dans la file `user.user-suspended.dlq`.

`UserVerified` part à la première connexion qui suit le clic sur le lien : c'est là que `user-service` apprend la vérification.

## Appels depuis un autre microservice (Feign)

`GET /api/users/{id}` renvoie nom, email et statut. L'appelant demande d'abord un token à Keycloak : `grant_type=client_credentials`, `client_id=campusshare-internal`, secret `INTERNAL_CLIENT_SECRET` du `.env`. Ce token (rôle `SERVICE`) permet de lire un compte, pas de le modifier. `exchange-service` l'utilise déjà (`FeignAuthInterceptor`) et lit ce même `.env` ; `credit-payment` accepte aussi ce rôle pour bloquer des crédits.

## Tester

`./mvnw test` (ni Docker, ni PostgreSQL, ni Keycloak nécessaires).

Keycloak n'importe le realm qu'à son premier démarrage. Si vous l'aviez déjà lancé avec ce `docker-compose.yml`, il faut repartir de zéro pour obtenir le client `campusshare-internal`.

Pour repartir de zéro (**efface tous les comptes**) : `docker compose down -v`, puis `docker compose up -d`.
