# 🔄 Guide d'Implémentation : Communication Synchrone et Asynchrone

## Service Moderation - CampusShare Project

---

## 📚 Table des Matières

1. [Vue d'ensemble](#vue-densemble)
2. [Architecture](#architecture)
3. [Installation](#installation)
4. [Configuration](#configuration)
5. [Implémentation](#implémentation)
6. [Tests](#tests)
7. [Troubleshooting](#troubleshooting)

---

## 🎯 Vue d'ensemble

Le service **Moderation** implémente deux types de communication inter-microservices :

### Communication Asynchrone (RabbitMQ)
- **Événements consommés** : UserRegistered, UserVerified, ExchangeConfirmed, etc.
- **Événements produits** : BadgeAwarded, ReportSubmitted, UserSuspended
- **Avantages** : Découplage, tolérance aux pannes, traitement asynchrone

### Communication Synchrone (OpenFeign)
- **Appels vers User/Auth** : Vérification de l'existence des utilisateurs
- **Appels vers Catalogue** : Vérification de l'existence des offres
- **Avantages** : Validation immédiate, cohérence des données

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     RabbitMQ Message Broker                 │
│  ┌────────────────┐  ┌────────────────┐  ┌──────────────┐  │
│  │userRegistered  │  │exchangeConfirmed│  │badgeAwarded  │  │
│  │     Queue      │  │     Queue       │  │    Queue     │  │
│  └────────────────┘  └────────────────┘  └──────────────┘  │
└─────────────────────────────────────────────────────────────┘
         ▲                      ▲                    │
         │ Consomme             │ Consomme          │ Produit
         │                      │                    ▼
┌────────┴──────────────────────┴────────────────────────────┐
│              SERVICE MODERATION (Port 8088)                 │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  ModerationEventConsumer (RabbitMQ @RabbitListener)  │  │
│  │  - handleUserRegistered()                            │  │
│  │  - handleUserVerified()                              │  │
│  │  - handleExchangeConfirmed()                         │  │
│  │  - handleLoanStarted()                               │  │
│  └──────────────────────────────────────────────────────┘  │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  ModerationEventProducer (RabbitMQ RabbitTemplate)   │  │
│  │  - publishBadgeAwarded()                             │  │
│  │  - publishReportSubmitted()                          │  │
│  │  - publishUserSuspended()                            │  │
│  └──────────────────────────────────────────────────────┘  │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Feign Clients (OpenFeign - Communication Synchrone) │  │
│  │  - UserServiceClient.getUserById()                   │  │
│  │  - CatalogueServiceClient.getListingById()           │  │
│  └──────────────────────────────────────────────────────┘  │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Services Métier                                      │  │
│  │  - ReportService (utilise Feign + RabbitMQ)         │  │
│  │  - BadgeService (publie événements)                  │  │
│  │  - ReputationScoreService                            │  │
│  └──────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────┘
         │                                           │
         │ REST Synchrone                            │ REST Synchrone
         │ (OpenFeign)                               │ (OpenFeign)
         ▼                                           ▼
┌──────────────────┐                        ┌──────────────────┐
│  USER SERVICE    │                        │ CATALOGUE SERVICE│
│  (Port 8081)     │                        │  (Port 8082)     │
│                  │                        │                  │
│ GET /api/users/  │                        │ GET /api/        │
│      {id}        │                        │  listings/{id}   │
└──────────────────┘                        └──────────────────┘
```

---

## 🚀 Installation

### 1. Installation de RabbitMQ

#### Étape 1.1 : Installer Erlang
1. Télécharger Erlang depuis votre espace Blackboard ou [erlang.org](https://www.erlang.org/downloads)
2. Exécuter l'installateur
3. Suivre les instructions à l'écran

> ⚠️ **Important** : RabbitMQ nécessite Erlang pour fonctionner !

#### Étape 1.2 : Installer RabbitMQ
1. Télécharger RabbitMQ depuis [rabbitmq.com](https://www.rabbitmq.com/download.html)
2. Exécuter l'installateur
3. Ajouter au PATH Windows :
```cmd
setx PATH "%PATH%;C:\Program Files\RabbitMQ Server\rabbitmq_server-x.x.x\sbin"
```

#### Étape 1.3 : Démarrer RabbitMQ
```cmd
# 1. Ouvrir CMD en administrateur

# 2. Activer le plugin de gestion web
rabbitmq-plugins enable rabbitmq_management

# 3. Démarrer le service
rabbitmq-service start

# 4. Vérifier le statut
rabbitmqctl status
```

#### Étape 1.4 : Accéder à l'interface web
- URL : http://localhost:15672
- Username : `guest`
- Password : `guest`

> ✅ Si vous voyez le dashboard RabbitMQ, l'installation est réussie !

---

## ⚙️ Configuration

### 2. Configuration du Projet

#### Étape 2.1 : Dépendances Maven (pom.xml)

Ajouter ces dépendances dans `Backend/moderation/pom.xml` :

```xml
<!-- OpenFeign : communication synchrone entre microservices -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>

<!-- Spring AMQP : communication asynchrone avec RabbitMQ -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>
```

#### Étape 2.2 : Configuration (application.properties)

Ajouter dans `src/main/resources/application.properties` :

```properties
# Communication AMQP avec RabbitMQ
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest

# OpenFeign
feign.client.config.default.connectTimeout=5000
feign.client.config.default.readTimeout=5000
```

#### Étape 2.3 : Activer OpenFeign

Dans `CampusShareApplication.java`, ajouter l'annotation :

```java
@SpringBootApplication
@EnableFeignClients  // Active les clients Feign
public class CampusShareApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusShareApplication.class, args);
    }
}
```

---

## 🛠️ Implémentation

### 3. Structure des Fichiers Créés

```
Backend/moderation/
├── src/main/java/org/example/campusshare/
│   ├── config/
│   │   └── RabbitMQConfig.java                 ✅ Configuration des queues
│   ├── dto/
│   │   ├── UserRegisteredEvent.java            ✅ Events consommés
│   │   ├── UserVerifiedEvent.java
│   │   ├── ExchangeConfirmedEvent.java
│   │   ├── ExchangeCancelledEvent.java
│   │   ├── LoanStartedEvent.java
│   │   ├── LoanReturnedEvent.java
│   │   ├── BadgeAwardedEvent.java              ✅ Events produits
│   │   ├── ReportSubmittedEvent.java
│   │   ├── UserSuspendedEvent.java
│   │   ├── UserDTO.java                        ✅ DTOs Feign
│   │   └── ListingDTO.java
│   ├── client/
│   │   ├── UserServiceClient.java              ✅ Clients Feign
│   │   └── CatalogueServiceClient.java
│   ├── producer/
│   │   └── ModerationEventProducer.java        ✅ Producer RabbitMQ
│   ├── consumer/
│   │   └── ModerationEventConsumer.java        ✅ Consumer RabbitMQ
│   └── service/
│       ├── ReportService.java                  ✅ Modifié (Feign + Events)
│       └── BadgeService.java                   ✅ Modifié (Events)
├── COMMUNICATION_SYNC_ASYNC.md                 ✅ Documentation complète
├── TEST_COMMUNICATION.http                     ✅ Tests HTTP
└── README_COMMUNICATION.md                     ✅ Ce fichier
```

### 4. Points Clés de l'Implémentation

#### 4.1 Configuration RabbitMQ (RabbitMQConfig.java)
```java
@Configuration
public class RabbitMQConfig {
    // Queues consommées (7)
    public static final String USER_REGISTERED_QUEUE = "userRegisteredQueue";
    public static final String USER_VERIFIED_QUEUE = "userVerifiedQueue";
    public static final String EXCHANGE_CONFIRMED_QUEUE = "exchangeConfirmedQueue";
    // ... etc
    
    // Queues produites (3)
    public static final String BADGE_AWARDED_QUEUE = "badgeAwardedQueue";
    public static final String REPORT_SUBMITTED_QUEUE = "reportSubmittedQueue";
    public static final String USER_SUSPENDED_PRODUCER_QUEUE = "userSuspendedProducerQueue";
    
    // Déclaration des beans
    @Bean
    public Queue userRegisteredQueue() {
        return new Queue(USER_REGISTERED_QUEUE, true); // durable
    }
    // ... etc pour toutes les queues
}
```

#### 4.2 Consumer RabbitMQ (ModerationEventConsumer.java)
```java
@Service
@RequiredArgsConstructor
@Slf4j
public class ModerationEventConsumer {
    
    @RabbitListener(queues = RabbitMQConfig.USER_REGISTERED_QUEUE)
    public void handleUserRegistered(UserRegisteredEvent event) {
        log.info("📩 EVENT REÇU: UserRegistered");
        // Créer le ReputationScore initial
        ReputationScore score = new ReputationScore();
        score.setUserId(event.getUserId());
        reputationScoreService.createReputationScore(score);
    }
    
    // ... 6 autres méthodes d'écoute
}
```

#### 4.3 Producer RabbitMQ (ModerationEventProducer.java)
```java
@Service
@RequiredArgsConstructor
@Slf4j
public class ModerationEventProducer {
    private final RabbitTemplate rabbitTemplate;
    
    public void publishBadgeAwarded(BadgeAwardedEvent event) {
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.BADGE_AWARDED_QUEUE, 
            event
        );
        log.info("✅ Event publié : BadgeAwarded");
    }
    
    // ... 2 autres méthodes de publication
}
```

#### 4.4 Client Feign (UserServiceClient.java)
```java
@FeignClient(name = "user-service", path = "/api/users")
public interface UserServiceClient {
    @GetMapping("/{id}")
    UserDTO getUserById(@PathVariable("id") Long id);
}
```

#### 4.5 Utilisation dans ReportService
```java
@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {
    private final UserServiceClient userServiceClient;
    private final CatalogueServiceClient catalogueServiceClient;
    private final ModerationEventProducer eventProducer;
    
    public Report createReport(Report report) {
        // 1. Vérification synchrone avec Feign
        try {
            userServiceClient.getUserById(report.getReporterId());
            log.info("✅ Reporter vérifié");
        } catch (FeignException.NotFound e) {
            throw new IllegalArgumentException("Reporter non trouvé");
        }
        
        // 2. Vérification du listing si nécessaire
        if ("LISTING".equals(report.getTargetType())) {
            catalogueServiceClient.getListingById(report.getTargetId());
        }
        
        // 3. Sauvegarde
        Report saved = reportRepository.save(report);
        
        // 4. Publication asynchrone
        eventProducer.publishReportSubmitted(
            new ReportSubmittedEvent(...)
        );
        
        return saved;
    }
}
```

---

## 🧪 Tests

### 5. Procédure de Test

#### Étape 5.1 : Ordre de démarrage
```
1. RabbitMQ (rabbitmq-service start)
2. Eureka Server (port 8761)
3. Moderation Service (port 8088)
4. User Service (port 8081)
5. Catalogue Service (port 8082)
6. Gateway (optionnel, port 8080)
```

#### Étape 5.2 : Test Communication Asynchrone

**Test 1 : UserRegistered Event**
1. Créer un utilisateur via User Service
2. Observer dans les logs de Moderation :
```
===========================
 📩 EVENT REÇU: UserRegistered
===========================
UserId: 1
Email: test@test.com
✅ ReputationScore créé pour userId=1
===========================
```

**Test 2 : Badge Attribution**
1. Créer plusieurs reviews pour un utilisateur
2. Observer :
```
✅ Event publié : BadgeAwarded pour userId=1, badge=Expert
```
3. Vérifier dans RabbitMQ UI : message dans `badgeAwardedQueue`

**Test 3 : Service Down (Tolérance aux pannes)**
1. Arrêter Moderation Service
2. Créer un utilisateur
3. Vérifier RabbitMQ UI : message en attente
4. Redémarrer Moderation
5. Observer : message consommé automatiquement

#### Étape 5.3 : Test Communication Synchrone

**Test avec Postman ou fichier .http**

```http
### Cas nominal
POST http://localhost:8088/api/reports
Content-Type: application/json

{
    "reporterId": 1,
    "targetType": "LISTING",
    "targetId": 1,
    "reason": "Contenu inapproprié"
}

### Résultat attendu : 201 Created
### Logs :
### ✅ Reporter vérifié: userId=1
### ✅ Listing vérifié: listingId=1
### ✅ Event publié : ReportSubmitted
```

```http
### Reporter inexistant
POST http://localhost:8088/api/reports
Content-Type: application/json

{
    "reporterId": 999,
    "targetType": "USER",
    "targetId": 2,
    "reason": "Test"
}

### Résultat attendu : 400 Bad Request
### Message : "Reporter non trouvé avec l'ID: 999"
```

#### Étape 5.4 : Vérifications RabbitMQ UI

1. Ouvrir http://localhost:15672
2. Onglet **Queues and Streams**
3. Vérifier les queues :
   - `userRegisteredQueue` : Ready = 0, Total = X
   - `badgeAwardedQueue` : Ready = X (si messages en attente)
4. Cliquer sur une queue → **Get messages** pour voir le contenu

---

## 🔧 Troubleshooting

### Problème 1 : RabbitMQ ne démarre pas
```cmd
# Vérifier si Erlang est installé
erl -version

# Vérifier le statut de RabbitMQ
rabbitmqctl status

# Redémarrer RabbitMQ
rabbitmq-service stop
rabbitmq-service start
```

### Problème 2 : Interface web RabbitMQ inaccessible
```cmd
# Vérifier si le plugin est activé
rabbitmq-plugins list

# Activer si nécessaire
rabbitmq-plugins enable rabbitmq_management

# Redémarrer
rabbitmq-service stop
rabbitmq-service start
```

### Problème 3 : Feign Client ne trouve pas le service
- Vérifier qu'Eureka Server est démarré
- Vérifier que le service cible est enregistré dans Eureka (http://localhost:8761)
- Vérifier le nom du service dans `@FeignClient(name = "user-service")`

### Problème 4 : Messages RabbitMQ non consommés
- Vérifier que le Consumer est bien démarré
- Vérifier les logs pour d'éventuelles erreurs de désérialisation
- Vérifier que le nom de la queue est correct
- Vérifier la connexion RabbitMQ dans les logs de démarrage

### Problème 5 : Erreur de compilation après ajout des dépendances
```cmd
# Dans le dossier moderation, recharger Maven
cd Backend\moderation
mvnw clean install
```

---

## 📊 Résumé des Communications

| Événement | Direction | Type | Trigger | Effet |
|-----------|-----------|------|---------|-------|
| UserRegistered | User → Moderation | Async | Inscription | Créer ReputationScore |
| UserVerified | User → Moderation | Async | Vérification email | Préparer crédits |
| ExchangeConfirmed | Exchange → Moderation | Async | Confirmation échange | Transférer crédits |
| BadgeAwarded | Moderation → Notification | Async | Seuil atteint | Notifier utilisateur |
| ReportSubmitted | Moderation → Notification | Async | Création report | Alerter admin |
| getUserById | Moderation → User | Sync | Création report | Vérifier existence |
| getListingById | Moderation → Catalogue | Sync | Création report | Vérifier existence |

---

## 📝 Checklist de Vérification

Avant de tester, vérifier :

- [ ] Erlang installé
- [ ] RabbitMQ installé et démarré
- [ ] Plugin rabbitmq_management activé
- [ ] Interface web accessible (http://localhost:15672)
- [ ] Dépendances Maven ajoutées (OpenFeign, AMQP)
- [ ] application.properties configuré (RabbitMQ, Feign)
- [ ] @EnableFeignClients ajouté dans CampusShareApplication
- [ ] Tous les fichiers créés (config, dto, client, producer, consumer)
- [ ] Services mis à jour (ReportService, BadgeService)
- [ ] Eureka Server démarré
- [ ] Tous les microservices enregistrés dans Eureka

---

## 🎓 Concepts Clés

### Communication Asynchrone (RabbitMQ)
- **Découplage** : Les services ne se connaissent pas directement
- **Tolérance aux pannes** : Les messages persistent si le consumer est down
- **Scalabilité** : Plusieurs consumers peuvent écouter la même queue
- **Traitement asynchrone** : Le producer n'attend pas la réponse

### Communication Synchrone (OpenFeign)
- **Validation immédiate** : Vérifier l'existence d'une entité avant traitement
- **Cohérence** : Assurer la cohérence des données entre services
- **Simplicité** : Appel REST standard déguisé en méthode Java
- **Service Discovery** : Utilise Eureka pour trouver les services

---

## 📚 Ressources

- [Documentation RabbitMQ](https://www.rabbitmq.com/documentation.html)
- [Spring AMQP Documentation](https://docs.spring.io/spring-amqp/reference/)
- [OpenFeign Documentation](https://docs.spring.io/spring-cloud-openfeign/reference/)
- [Architecture CampusShare](./COMMUNICATION_SYNC_ASYNC.md)
- [Tests HTTP](./TEST_COMMUNICATION.http)

---

## ✅ Conclusion

Vous avez maintenant :
- ✅ RabbitMQ installé et configuré
- ✅ Communication asynchrone implémentée (7 consumers, 3 producers)
- ✅ Communication synchrone implémentée (2 Feign clients)
- ✅ Tolérance aux pannes
- ✅ Documentation complète
- ✅ Tests prêts à l'emploi

**Bon courage pour vos tests ! 🚀**
