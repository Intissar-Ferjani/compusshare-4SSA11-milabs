# Rapport : `user-service`, Keycloak et sécurité des microservices

CampusShare, équipe Milabs (4SSA11), 26 décembre 2026

## 1. Résumé

Le microservice permettait à n'importe quel utilisateur connecté de devenir administrateur ou de changer le mot de passe d'un autre. Les quatre fautes graves trouvées sont corrigées. L'authentification « maison » est remplacée par **Keycloak**, et le code inutile est supprimé.

| Vérification | Résultat |
|---|---|
| Tests automatiques (H2, Keycloak simulé) | 36 sur 36 |
| Scénario réel de la première version, appel direct puis gateway et Eureka | 39 sur 39, deux fois |
| Scénario réel des ajouts de la section 11 (Keycloak 26.4, PostgreSQL 16, RabbitMQ, emails), appel direct | 25 sur 25 |
| Tests automatiques de la gateway | 46 sur 46 |
| Tests automatiques des six autres services | 55 sur 55 |
| Accès direct aux six services, en réel | 37 sur 37 |

La gateway (section 8) et les six autres microservices (section 9) vérifient aussi le token Keycloak. Les principaux risques restants sont deux mots de passe MongoDB présents dans le code et l'absence de contrôle du propriétaire dans certains services (section 10).

## 2. Fautes graves corrigées

| Faute | Conséquence avant | Correction |
|---|---|---|
| `PUT` et `GET /api/users/{id}` sans contrôle d'accès | Devenir ADMIN, changer le mot de passe d'un autre, lire son compte | Accès réservé au propriétaire ou à l'ADMIN ; seul l'ADMIN change un rôle |
| Suppression d'un compte | Erreur 500 : les jetons de vérification bloquaient la suppression | Table des jetons supprimée ; le compte est effacé en base **et** dans Keycloak |
| Désactivation d'un compte | L'ancien token marchait encore jusqu'à 24 h ; le lien de vérification pouvait réactiver le compte | Statut contrôlé à chaque requête, sessions Keycloak fermées |
| Token lié à l'email | Après un changement d'email, l'ancien token pouvait ouvrir le compte de la personne qui reprenait l'adresse | Token lié à l'identifiant Keycloak, qui ne change jamais |

Autres corrections :

- L'email de vérification est réellement envoyé, et la connexion est refusée tant que l'adresse n'est pas vérifiée.
- Un premier compte ADMIN est créé automatiquement.
- Les erreurs du client donnent 400, 401, 404, 405 ou 409 au lieu de 500 ou 403.
- Un profil supprimé peut être recréé.
- « Try it out » de Swagger utilise la bonne adresse de gateway.

## 3. Architecture avec Keycloak

```mermaid
flowchart LR
    C[Client] --> G[Gateway :5000]
    G --> U[user-service :8081]
    U --> D[(PostgreSQL :5434)]
    U -->|connexion et gestion des comptes| K[Keycloak :8180]
    K -->|emails| M[Mailpit :8025]
```

| Donnée | Où |
|---|---|
| Mot de passe, sessions, vérification d'email, signature des tokens | Keycloak uniquement |
| Profil (université, filière, niveau, bio) | PostgreSQL uniquement |
| Email, rôle, statut, vérifié | Les deux : `user-service` écrit dans la base, puis dans Keycloak |

**Parcours d'une requête.** Le client envoie son token. `user-service` vérifie la signature, l'expiration, l'émetteur et le destinataire (`aud`). Il lit ensuite le compte en base pour connaître son statut et son rôle actuels.

### Choix techniques

- **L'identifiant utilisateur devient un UUID**, celui de Keycloak. C'est le format déjà attendu par exchange, credit-payment et pret-materiel.
- **Le rôle et le statut sont lus en base**, pas dans le token. Un retrait de droits s'applique donc immédiatement, au prix d'une lecture en base par requête.
- **`/api/auth/register` et `/login` sont conservés.** `/login` transmet le mot de passe à Keycloak, ce qui est pratique pour Postman et Swagger. Pour le futur frontend, il vaut mieux la page de connexion de Keycloak : le client `campusshare-frontend` (PKCE, `localhost:4200`) est configuré mais pas encore testé.
- **Droits minimaux.** Le compte de service peut seulement voir et gérer les utilisateurs du realm `campusshare`.
- **Annulation en cas d'échec.** Si Keycloak refuse une opération, la base est annulée. Si l'inscription échoue après la création du compte Keycloak, ce compte est supprimé.

## 4. API

| Méthode et route | Accès |
|---|---|
| `POST /api/auth/register`, `/login`, `/refresh`, `/resend-verification`, `/forgot-password` | Public |
| `GET /api/users/me` | Connecté |
| `GET /api/users/{id}` | Propriétaire, ADMIN ou autre microservice (rôle SERVICE) |
| `PUT /api/users/{id}` | Propriétaire avec `currentPassword`, ou ADMIN (rôle : ADMIN seul) |
| `GET /api/users`, `PATCH /api/users/{id}/status`, `DELETE /api/users/{id}` | ADMIN |
| `GET /api/profiles/me`, `PUT /api/profiles/me` | Connecté |
| `GET /api/profiles/{userId}` | Connecté |
| `GET /api/profiles`, `PUT` et `DELETE /api/profiles/{userId}` | ADMIN |

### Changements pour les clients de l'API

- `id` et `userId` sont des UUID au lieu de nombres.
- La connexion renvoie aussi `refreshToken` et `expiresIn`. Le token dure 5 minutes au lieu de 24 heures ; `/refresh` en donne un nouveau.
- `GET /api/auth/verify` n'existe plus : le lien de l'email mène à Keycloak.

## 5. Nettoyage

- **Supprimé :** création et filtre JWT maison, jetons de vérification, configuration vide, build Gradle en double (Maven est conservé), dépendances alors inutilisées (RabbitMQ, revenu depuis avec la section 11, mail, JJWT).
- **Secrets :** plus aucun mot de passe dans `application.properties`. Ils sont dans `.env`, ignoré par Git.
- **Ajouté :** `docker-compose.yml`, realm Keycloak importé automatiquement, wrapper Maven, `README.md`, tests.

| Dossier | Rôle |
|---|---|
| `controller`, `dto` | API et règles d'accès |
| `service` | Logique métier, lien entre token et compte local |
| `keycloak` | Seul point de contact avec l'API de Keycloak |
| `security` | Validation des tokens, réponses 401 et 403 |
| `entity`, `repository` | Base de données |
| `exception`, `config` | Format d'erreur unique, configuration |

## 6. Démarrage

Voir [Backend/user-service/README.md](../Backend/user-service/README.md).

**Base de données.** Le service utilise une nouvelle base PostgreSQL dans Docker (port 5434), car l'ancien schéma est incompatible. L'ancienne base (port 5432) n'est pas modifiée, mais **ses comptes ne sont pas repris** : il faut se réinscrire.

## 7. Tests réalisés

- **Accès :** sans token, token falsifié, token sans email, compte d'autrui, routes ADMIN, tentative de devenir ADMIN.
- **Cycle de vie :** inscription, doublon, vérification par email, connexion, renouvellement, changement de mot de passe et d'email, promotion et retrait de rôle, désactivation, réactivation, suppression.
- **Pannes :** Keycloak arrêté donne un 503 à la connexion, les tokens déjà émis restent acceptés, et tout reprend après redémarrage.

Non testé : la connexion par la page Keycloak depuis un frontend, la charge, et un déploiement en production.

## 8. Sécurisation de la gateway

La gateway laissait tout passer et transmettait l'en-tête `X-User-Id` écrit par le client : il suffisait de changer cette valeur pour agir au nom d'un autre.

**Maintenant :**

- La gateway vérifie chaque token auprès du même Keycloak que `user-service`.
- Elle supprime toujours le `X-User-Id` du client et le remplace par l'identifiant du token.
- Chaque API n'a qu'un seul chemin. Les préfixes comme `/moderation/...` ou `/user-service/...` contournaient les règles : ils ne servent plus qu'à la documentation.
- Des API jusque-là sans route directe sont accessibles : `/api/wallets`, `/api/subscriptions`, `/api/availabilities`, `/api/telegram`, `/api/reports`, `/api/reviews`, `/api/badges`, `/api/user-badges`, `/api/reputation-scores`.
- Swagger a un bouton « Authorize » pour tous les services.

| Accès | Routes |
|---|---|
| Public | `/api/auth/**`, documentation Swagger, `/actuator/health`, `POST /api/payments/webhook` (Stripe, signature contrôlée par le service) |
| ADMIN | `/api/moderation-actions/**` ; traitement des signalements ; écriture des catégories, badges et scores ; `POST /api/notifications` ; `POST /api/wallets/holds` |
| Connecté | Tout le reste |

`POST /api/notifications` et `/api/wallets/holds` sont réservés à l'ADMIN car ils agissent sur le compte de n'importe quel utilisateur. Les événements RabbitMQ entre services ne passent pas par la gateway et ne sont pas concernés.

**Vérifications :** 46 tests automatiques sur 46, puis le scénario réel de 39 étapes à travers la gateway sécurisée. Avec `notification-service`, un appel portant le `X-User-Id` d'une victime renvoie bien les notifications de l'appelant.

## 9. Sécurisation des autres microservices

La gateway ne suffisait pas : en appelant un service directement sur son port, un faux `X-User-Id` était encore accepté.

**Maintenant**, catalogue, credit-payment, exchange, moderation, notification et pret-materiel vérifient eux-mêmes le token Keycloak. Chacun contient deux classes dans son dossier `security` :

| Classe | Rôle |
|---|---|
| `SecurityConfig` | Valide le token et applique les mêmes règles d'accès que la gateway |
| `UserIdHeaderFilter` | Remplace `X-User-Id` par l'identifiant du token ; les controllers n'ont pas changé |

**À retenir :** une règle d'accès existe à deux endroits, dans la gateway et dans le service concerné. Il faut modifier les deux.

**Effet pour l'équipe :** les fichiers `requests.http` et les exemples `curl` qui envoient seulement `X-User-Id` reçoivent maintenant 401. Il faut ajouter `Authorization: Bearer <token>`, avec un token obtenu par `POST /api/auth/login`. Keycloak doit donc tourner pour utiliser n'importe quel service.

**Vérifications :** 55 tests automatiques sur 55 dans les six services, puis 37 contrôles sur 37 avec les six services lancés pour de vrai (bases MySQL, MongoDB et SQLite temporaires, RabbitMQ, Keycloak). Un appel direct avec un faux `X-User-Id` reçoit 401. Avec un token valide et le `X-User-Id` d'une victime, l'échange créé appartient bien au titulaire du token.

**Bon à savoir :** sans RabbitMQ, exchange, credit-payment et pret-materiel se déclarent indisponibles dans Eureka et la gateway répond 503. C'était déjà le cas avant ces changements.

## 10. Limites et suite

1. **Mots de passe MongoDB exposés.** Les fichiers `application.properties` de `catalogue` et de `credit-payment-service` contiennent les identifiants de deux bases distantes. Il faut changer ces mots de passe et les sortir du code.
2. **Contrôle du propriétaire absent.** Dans le catalogue, les avis et les disponibilités, un utilisateur connecté peut modifier les données d'un autre : le code ne compare pas l'auteur à l'utilisateur connecté.
3. **`moderation` utilise des identifiants `Long`** et doit passer en UUID.
4. **Délai de 5 minutes.** Un compte désactivé ou un rôle retiré est bloqué immédiatement par `user-service`, mais seulement à l'expiration du token (5 minutes au plus) dans les autres services.
5. **Suppression d'un compte :** les autres services ne sont pas prévenus et gardent ses données.
6. **Production :** Keycloak tourne en mode développement. Il faudra HTTPS, une vraie base pour Keycloak et un vrai serveur d'emails.
7. **Limites acceptées :** si une modification combine plusieurs changements et que Keycloak tombe au milieu, les deux côtés peuvent différer. Un compte désactivé par l'API doit être réactivé par l'API, pas dans la console Keycloak.
8. **Versions :** les services utilisent six versions de Spring Boot (de 3.2.5 à 4.2.0) ; les aligner simplifierait la maintenance.

## 11. Compléments de `user-service`

| Problème | Correction |
|---|---|
| La connexion à la base ignorait le `.env` (port 5432 et mot de passe dans le code) | `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` sont lus ; port Docker 5434, car 5433 peut être pris par un PostgreSQL installé |
| 2 tests échouaient hors du fuseau UTC | Les tests utilisent le dialecte H2 |
| Lien de vérification expiré : compte bloqué | `POST /api/auth/resend-verification` |
| Mot de passe oublié | `POST /api/auth/forgot-password`, lien envoyé par Keycloak |
| Un token volé suffisait pour prendre un compte | `currentPassword` obligatoire pour changer son email ou son mot de passe |
| Le dernier ADMIN pouvait disparaître | Réponse 409 à la suppression, la désactivation et le retrait de rôle |
| Nom trop long ou refusé par Keycloak : 503 | Réponse 400 |

Les deux routes d'email répondent toujours 202, que le compte existe ou non, et envoient au plus un email par minute et par compte.

**Liens avec les autres services.** `UserRegistered` et `UserVerified` sont publiés, `UserSuspended` est reçu et désactive le compte. Exchange et notification peuvent lire un compte avec le client Keycloak `campusshare-internal`. Le détail est dans le README du service.

**Ce qui reste à faire dans les autres services :**

- credit-payment et notification doivent écouter `user.events`.
- moderation doit publier `UserSuspended` avec l'UUID du compte ; elle utilise encore des `Long`.
- notification doit créer son client Feign (celui d'exchange utilise déjà le compte `campusshare-internal`).
- L'email de vérification reste envoyé par Keycloak : notification ne doit pas en envoyer un second.

**Limite :** si RabbitMQ est arrêté au moment d'une inscription ou d'une vérification, l'événement est perdu et seulement écrit dans les logs.
