# Communication Synchrone et Asynchrone - Service Moderation

## 📋 Vue d'ensemble

Le service **Moderation (Réputation & Modération)** utilise deux types de communication :

1. **Communication Synchrone (REST avec OpenFeign)** : Pour les appels directs nécessitant une réponse immédiate
2. **Communication Asynchrone (RabbitMQ)** : Pour les événements et notifications entre microservices

---

## 🔄 1. Communication Asynchrone (RabbitMQ)

### 1.1 Événements Consommés (Consumer)

Le service Moderation écoute les événements suivants :

| Événement | Producer | Consumer | Effet | Status |
|-----------|----------|----------|-------|--------|
| **UserRegistered** | User/Auth | Moderation | Créer le ReputationScore initial | ✅ Implémenté |
| **UserVerified** | User/Auth | Moderation | Ajouter 10 crédits de bienvenue | ✅ Implémenté |
| **ExchangeConfirmed** | Exchange | Moderation | Transférer crédits, ouvrir reviews | ✅ Implémenté |
| **ExchangeCancelled** | Exchange | Moderation | Débloquer les crédits | ✅ Implémenté |
| **LoanStarted** | Prêt de matériel | Moderation | Notification | ✅ Implémenté |
| **LoanReturned** | Prêt de matériel | Moderation | Notification | ✅ Implémenté |
| **UserSuspended** | User/Auth | Moderation | Information locale | ✅ Implémenté |

#### Configuration des Queues (Consumer)
```java
// Dans RabbitMQConfig.java
public static final String USER_REGISTERED_QUEUE = "userRegisteredQueue";
public static final String USER_VERIFIED_QUEUE = "userVerifiedQueue";
public static final String EXCHANGE_CONFIRMED_QUEUE = "exchangeConfirmedQueue";
public static final String EXCHANGE_CANCELLED_QUEUE = "exchangeCancelledQueue";
public static final String LOAN_STARTED_QUEUE = "loanStartedQueue";
public static final String LOAN_RETURNED_QUEUE = "loanReturnedQueue";
```

#### Exemple de Consumer
```java
@RabbitListener(queues = RabbitMQConfig.USER_REGISTERED_QUEUE)
public void handleUserRegistered(UserRegisteredEvent event) {
    // Créer un ReputationScore initial
    ReputationScore score = new ReputationScore();
    score.setUserId(event.getUserId());
    score.setAverageRating(0.0);
    score.setReviewCount(0);
    reputationScoreService.createReputationScore(score);
}
```

### 1.2 Événements Produits (Producer)

Le service Moderation publie les événements suivants :

| Événement | Producer | Consumer(s) | Effet | Status |
|-----------|----------|-------------|-------|--------|
| **BadgeAwarded** | Moderation | Notification | Notifier l'utilisateur du nouveau badge | ✅ Implémenté |
| **ReportSubmitted** | Moderation | Notification | Alerter l'administrateur | ✅ Implémenté |
| **UserSuspended** | Moderation | User/Auth, Notification | Suspendre le compte | ✅ Implémenté |

#### Configuration des Queues (Producer)
```java
// Dans RabbitMQConfig.java
public static final String BADGE_AWARDED_QUEUE = "badgeAwardedQueue";
public static final String REPORT_SUBMITTED_QUEUE = "reportSubmittedQueue";
public static final String USER_SUSPENDED_PRODUCER_QUEUE = "userSuspendedProducerQueue";
```

#### Exemple de Producer
```java
// Dans ModerationEventProducer.java
public void publishBadgeAwarded(BadgeAwardedEvent event) {
    rabbitTemplate.convertAndSend(RabbitMQConfig.BADGE_AWARDED_QUEUE, event);
    log.info("✅ Event publié : BadgeAwarded pour userId={}", event.getUserId());
}
```

#### Utilisation dans les Services
```java
// Dans BadgeService.java
public void checkAndAwardBadges(Long userId) {
    // ... logique d'attribution de badge ...
    
    // Publier l'événement
    BadgeAwardedEvent event = new BadgeAwardedEvent(
        userId, badge.getId(), badge.getName(), badge.getDescription()
    );
    eventProducer.publishBadgeAwarded(event);
}
```

---

## 🔗 2. Communication Synchrone (OpenFeign)

### 2.1 Appels Sortants

Le service Moderation fait des appels synchrones vers :

| Service Appelé | Endpoint | Objectif | Status |
|----------------|----------|----------|--------|
| **User/Auth** | `GET /api/users/{id}` | Vérifier l'existence d'un utilisateur (404) | ✅ Implémenté |
| **Catalogue** | `GET /api/listings/{id}` | Vérifier l'existence d'une offre (404, 409) | ✅ Implémenté |

#### Configuration OpenFeign
```properties
# Dans application.properties
feign.client.config.default.connectTimeout=5000
feign.client.config.default.readTimeout=5000
```

#### Clients Feign

**UserServiceClient.java**
```java
@FeignClient(name = "user-service", path = "/api/users")
public interface UserServiceClient {
    @GetMapping("/{id}")
    UserDTO getUserById(@PathVariable("id") Long id);
}
```

**CatalogueServiceClient.java**
```java
@FeignClient(name = "catalogue", path = "/api/listings")
public interface CatalogueServiceClient {
    @GetMapping("/{id}")
    ListingDTO getListingById(@PathVariable("id") Long id);
}
```

#### Utilisation dans ReportService
```java
public Report createReport(Report report) {
    // Vérifier l'existence du reporter
    try {
        userServiceClient.getUserById(report.getReporterId());
        log.info("✅ Reporter vérifié: userId={}", report.getReporterId());
    } catch (FeignException.NotFound e) {
        throw new IllegalArgumentException("Reporter non trouvé");
    }
    
    // Vérifier la cible selon son type
    if ("LISTING".equalsIgnoreCase(report.getTargetType())) {
        catalogueServiceClient.getListingById(report.getTargetId());
    }
    
    // Sauvegarder et publier l'événement
    Report saved = reportRepository.save(report);
    eventProducer.publishReportSubmitted(new ReportSubmittedEvent(...));
    return saved;
}
```

### 2.2 Appels Entrants

Le service Moderation est appelé par la Gateway uniquement (pas d'appels directs des autres services).

---

## 🛠️ 3. Installation et Configuration

### 3.1 Prérequis

1. **Erlang** : Télécharger et installer depuis [erlang.org](https://www.erlang.org/downloads)
2. **RabbitMQ** : Télécharger et installer depuis [rabbitmq.com](https://www.rabbitmq.com/download.html)

### 3.2 Installation RabbitMQ (Windows)

```cmd
# 1. Ajouter RabbitMQ au PATH
set PATH=%PATH%;C:\Program Files\RabbitMQ Server\rabbitmq_server-x.x.x\sbin

# 2. Activer le plugin de gestion web
rabbitmq-plugins enable rabbitmq_management

# 3. Démarrer RabbitMQ
rabbitmq-service start

# 4. Vérifier le statut
rabbitmqctl status
```

### 3.3 Accès à l'interface web
- URL : http://localhost:15672
- Username : `guest`
- Password : `guest`

### 3.4 Configuration du service

**pom.xml** - Dépendances ajoutées :
```xml
<!-- OpenFeign -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>

<!-- RabbitMQ -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>
```

**application.properties** - Configuration ajoutée :
```properties
# RabbitMQ
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest

# OpenFeign
feign.client.config.default.connectTimeout=5000
feign.client.config.default.readTimeout=5000
```

**CampusShareApplication.java** - Activation OpenFeign :
```java
@SpringBootApplication
@EnableFeignClients  // Active les clients Feign
public class CampusShareApplication {
    // ...
}
```

---

## 🧪 4. Tests

### 4.1 Test de Communication Asynchrone

#### Scénario 1 : Création d'utilisateur
1. Démarrer RabbitMQ
2. Démarrer Eureka Server
3. Démarrer Moderation Service
4. Démarrer User Service
5. Créer un utilisateur via User Service
6. Observer dans les logs de Moderation :
```
===========================
 📩 EVENT REÇU: UserRegistered
===========================
UserId: 1
Email: user@test.com
✅ ReputationScore créé pour userId=1
```

#### Scénario 2 : Attribution de badge
1. Créer plusieurs reviews pour un utilisateur
2. Observer dans les logs :
```
✅ Event publié : BadgeAwarded pour userId=1, badge=Expert
```
3. Vérifier dans RabbitMQ UI : queue `badgeAwardedQueue` contient le message

#### Scénario 3 : Test avec service down
1. Arrêter Moderation Service
2. Créer un utilisateur via User Service
3. Vérifier dans RabbitMQ : message en attente dans `userRegisteredQueue`
4. Redémarrer Moderation Service
5. Observer : le message est consommé automatiquement

### 4.2 Test de Communication Synchrone

#### Test 1 : Création de signalement valide
**Request** (POST http://localhost:8088/api/reports)
```json
{
    "reporterId": 1,
    "targetType": "LISTING",
    "targetId": 1,
    "reason": "Contenu inapproprié"
}
```

**Response** (201 Created)
```json
{
    "id": 1,
    "reporterId": 1,
    "targetType": "LISTING",
    "targetId": 1,
    "reason": "Contenu inapproprié",
    "status": "OPEN",
    "createdAt": "2024-11-20T10:30:00"
}
```

**Logs**
```
✅ Reporter vérifié: userId=1
✅ Listing vérifié: listingId=1
✅ Event publié : ReportSubmitted pour reportId=1
```

#### Test 2 : Reporter inexistant
**Request**
```json
{
    "reporterId": 999,
    "targetType": "USER",
    "targetId": 2,
    "reason": "Spam"
}
```

**Response** (400 Bad Request)
```json
{
    "message": "Reporter non trouvé avec l'ID: 999"
}
```

#### Test 3 : Listing inexistant
**Request**
```json
{
    "reporterId": 1,
    "targetType": "LISTING",
    "targetId": 999,
    "reason": "Problème"
}
```

**Response** (400 Bad Request)
```json
{
    "message": "Listing non trouvé avec l'ID: 999"
}
```

#### Test 4 : Tolérance aux pannes (service down)
1. Arrêter User Service
2. Créer un signalement
3. Observer : warning dans les logs mais traitement continue
```
⚠️ Impossible de vérifier le reporter (service User indisponible)
```

---

## 📊 5. Tableau Récapitulatif

### 5.1 Résumé par Service

| Service | Sync: appels | Sync: appelé par | Async: produit | Async: consomme |
|---------|-------------|------------------|----------------|-----------------|
| **User/Auth** | none | Exchange, Notification | UserRegistered, UserVerified | UserSuspended |
| **Catalogue** | none | Exchange | ListingCreated, AlertMatched | LoanStarted, LoanReturned |
| **Exchange** | Catalogue, Credits | Gateway only | ExchangeRequested, ExchangeAccepted, ExchangeConfirmed, ExchangeCancelled | none |
| **Prêt de matériel** | none | Gateway only | LoanStarted, LoanReturned, LoanDueSoon, LoanLate | ExchangeAccepted |
| **Credits & Payment** | Stripe (externe) | Exchange | CreditsTransferred, PaymentCompleted | UserRegistered, UserVerified, ExchangeConfirmed, ExchangeCancelled |
| **Moderation** | **User/Auth, Catalogue** | Gateway only | **BadgeAwarded, ReportSubmitted, UserSuspended** | **UserRegistered, UserVerified, ExchangeConfirmed, ExchangeCancelled, LoanStarted, LoanReturned** |
| **Notification** | User/Auth, Telegram, email | none | none | Tous les événements avec Notification comme consumer |

---

## 🎯 6. Points Clés de l'Implémentation

### ✅ Ce qui a été implémenté

1. **Configuration RabbitMQ complète**
   - 10 queues déclarées (7 consumer + 3 producer)
   - Configuration de connexion dans application.properties

2. **Événements RabbitMQ**
   - 9 DTOs d'événements créés
   - Producer avec 3 méthodes de publication
   - Consumer avec 7 méthodes d'écoute

3. **Clients OpenFeign**
   - UserServiceClient pour vérifier les utilisateurs
   - CatalogueServiceClient pour vérifier les listings
   - Gestion des erreurs (404, timeouts)

4. **Intégration dans les Services**
   - BadgeService : publie BadgeAwarded
   - ReportService : vérifie avec Feign + publie ReportSubmitted
   - Consumer : traite tous les événements entrants

5. **Tolérance aux pannes**
   - Try-catch sur les appels Feign
   - Logs détaillés pour debugging
   - Continuation du traitement même si un service est down

### 🔧 Configuration Nécessaire

**Dans application.properties**
```properties
# Service name
spring.application.name=moderation

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/campusshare_db
spring.datasource.username=root
spring.datasource.password=
server.port=8088

# Eureka
eureka.client.service-url.defaultZone=http://localhost:8761/eureka

# RabbitMQ
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest

# OpenFeign
feign.client.config.default.connectTimeout=5000
feign.client.config.default.readTimeout=5000
```

---

## 🚀 7. Ordre de Démarrage

Pour tester la communication complète :

1. **RabbitMQ** : Démarrer en premier
2. **Eureka Server** : Pour l'enregistrement des services
3. **Moderation Service** : Déclare les queues
4. **User Service** : Peut produire UserRegistered
5. **Catalogue Service** : Pour les vérifications Feign
6. **Exchange Service** : Peut produire ExchangeConfirmed
7. **Gateway** : Pour accéder aux API

---

## 📝 8. Logs à Observer

### Consumer Logs
```
===========================
 📩 EVENT REÇU: UserRegistered
===========================
UserId: 1
Email: test@test.com
Username: testuser
✅ ReputationScore créé pour userId=1
===========================
```

### Producer Logs
```
✅ Event publié : BadgeAwarded pour userId=1, badge=Expert
✅ Event publié : ReportSubmitted pour reportId=5, targetType=LISTING, targetId=10
```

### Feign Logs
```
✅ Reporter vérifié: userId=1
✅ Listing vérifié: listingId=1
⚠️ Impossible de vérifier le reporter (service User indisponible)
```

---

## 📞 Support et Documentation

- Architecture complète : Voir les captures d'écran fournies
- Code source : Backend/moderation/
- RabbitMQ UI : http://localhost:15672
- Swagger : http://localhost:8088/swagger-ui.html
