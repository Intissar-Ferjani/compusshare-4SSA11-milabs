# notification-service — CampusShare+

Microservice de notifications construit sur la structure du projet `pret-materiel-service`.

## Technologies
- Java 17
- Spring Boot 3.3.5
- SQLite + Spring Data JPA / Hibernate
- Swagger / OpenAPI 2.6.0
- Eureka Client
- Spring Actuator
- **Aucun RabbitMQ**

## Démarrage
1. Ouvrir le dossier dans IntelliJ IDEA comme projet Maven.
2. Vérifier que le JDK du projet et le Maven Runner sont configurés sur Java 17.
3. Lancer `NotificationServiceApplication` ou exécuter `mvn spring-boot:run`.
4. La base `data/notification_db.sqlite` est créée automatiquement au premier démarrage.
5. Swagger : http://localhost:8086/swagger-ui/index.html
6. Health : http://localhost:8086/actuator/health

La connexion Eureka attend un serveur sur `http://localhost:8761/eureka`. Pour lancer le service sans Eureka, ajouter temporairement dans `application.properties` :

```properties
eureka.client.enabled=false
```

## API conforme au dossier technique (page 9)
Toutes les routes personnelles utilisent l'en-tête `X-User-Id` (UUID de l'utilisateur).

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | `/api/notifications/me` | Liste paginée, filtre optionnel `status` |
| GET | `/api/notifications/{id}` | Détail d'une notification appartenant à l'utilisateur |
| PATCH | `/api/notifications/{id}/read` | Marquer une notification comme lue |
| PATCH | `/api/notifications/read-all` | Marquer toutes les notifications comme lues |
| POST | `/api/telegram/link` | Générer un code d'association Telegram |
| DELETE | `/api/telegram/link` | Délier le compte Telegram |

## Endpoint technique supplémentaire (sans RabbitMQ)

`POST /api/notifications` permet à un autre microservice d'enregistrer une notification par appel REST. Cet endpoint est une adaptation technique : il ne figure pas dans le contrat API du PDF. Il remplace uniquement le mécanisme d'entrée par événements RabbitMQ pour les tests et l'intégration REST.

Exemple :

```json
{
  "userId": "11111111-1111-1111-1111-111111111111",
  "channel": "PUSH",
  "type": "EXCHANGE_REQUESTED",
  "content": "Vous avez reçu une nouvelle demande."
}
```

Canaux acceptés : `EMAIL`, `PUSH`, `TELEGRAM`.
Statuts : `PENDING`, `SENT`, `READ`, `FAILED`.

## Limites fonctionnelles explicites
- Le projet stocke et expose les notifications ; il n'envoie pas réellement d'e-mails ou de notifications Push.
- Le code Telegram est généré et stocké. La liaison effective avec un Bot Telegram nécessite un bot et un mécanisme de callback Telegram, non détaillés dans le dossier technique.
- Le PDF décrit RabbitMQ pour les événements métiers. Comme RabbitMQ est exclu ici, les autres microservices doivent appeler `POST /api/notifications` en REST pour créer les notifications.
- Les entités `Template` et `TelegramLink` sont prévues conformément au modèle de données du PDF. Aucun CRUD Template n'est défini dans le contrat API du PDF.

## Tests rapides
Les exemples complets sont dans `requests.http`.
