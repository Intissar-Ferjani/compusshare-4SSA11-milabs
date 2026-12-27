# 🎯 Service Moderation - Communication Synchrone et Asynchrone

## CampusShare Project - Réputation & Modération

---

## 📋 Qu'est-ce que ce service ?

Le service **Moderation** gère :
- 🏆 **Réputation** : Scores, reviews, badges
- 🚫 **Modération** : Signalements, actions de modération
- 🔗 **Communication** : Synchrone (OpenFeign) + Asynchrone (RabbitMQ)

---

## 🚀 Démarrage Rapide

### Option 1 : Script Automatique (Recommandé)
```powershell
# Dans PowerShell
cd Backend\moderation
.\start-services.ps1
```

### Option 2 : Manuel
```bash
# 1. Démarrer RabbitMQ
rabbitmq-service start

# 2. Démarrer Eureka Server
cd Backend\eureka
mvnw spring-boot:run

# 3. Démarrer Moderation Service
cd Backend\moderation
mvnw spring-boot:run
```

---

## 📚 Documentation Complète

👉 **[INDEX_DOCUMENTATION.md](./INDEX_DOCUMENTATION.md)** - Point d'entrée de toute la documentation

### Documents Disponibles

| Document | Description | Quand le lire |
|----------|-------------|---------------|
| **[INDEX_DOCUMENTATION.md](./INDEX_DOCUMENTATION.md)** | 📚 Navigation complète | Pour vous orienter |
| **[README_COMMUNICATION.md](./README_COMMUNICATION.md)** | 🏁 Guide installation | Si vous débutez |
| **[COMMUNICATION_SYNC_ASYNC.md](./COMMUNICATION_SYNC_ASYNC.md)** | 🔧 Documentation technique | Pour comprendre en détail |
| **[SEQUENCE_DIAGRAMS.md](./SEQUENCE_DIAGRAMS.md)** | 📊 Diagrammes de flux | Pour visualiser |
| **[PRESENTATION_FINALE.md](./PRESENTATION_FINALE.md)** | 🎓 Présentation synthèse | Pour présenter |
| **[TEST_COMMUNICATION.http](./TEST_COMMUNICATION.http)** | 🧪 Tests HTTP | Pour tester |

---

## ✨ Fonctionnalités Implémentées

### Communication Asynchrone (RabbitMQ)
✅ **7 événements consommés** :
- UserRegistered → Créer ReputationScore
- UserVerified → Préparer crédits
- ExchangeConfirmed → Transférer crédits
- ExchangeCancelled → Débloquer crédits
- LoanStarted → Notification
- LoanReturned → Notification
- UserSuspended → Info locale

✅ **3 événements produits** :
- BadgeAwarded → Notifier utilisateur
- ReportSubmitted → Alerter admin
- UserSuspended → Suspendre compte

### Communication Synchrone (OpenFeign)
✅ **2 clients Feign** :
- UserServiceClient → Vérifier utilisateurs
- CatalogueServiceClient → Vérifier listings

---

## 🏗️ Architecture

```
           RabbitMQ (Message Broker)
                    ▲  │
        ┌───────────┘  └───────────┐
        │ Consomme        Produit  │
        │                          ▼
┌───────▼────────┐         ┌──────────────┐
│   MODERATION   │◄────────┤ NOTIFICATION │
│    Service     │  Feign  │   Service    │
└───────┬────────┘         └──────────────┘
        │ Feign
        ├──────► User Service
        └──────► Catalogue Service
```

---

## 🔧 Prérequis

### Logiciels Nécessaires
- ✅ Java 17
- ✅ Maven
- ✅ MySQL (port 3306)
- ✅ Erlang (pour RabbitMQ)
- ✅ RabbitMQ (ports 5672, 15672)

### Services à Démarrer
1. MySQL
2. RabbitMQ
3. Eureka Server (port 8761)
4. Moderation Service (port 8088)

---

## 🧪 Tests Rapides

### Vérifier RabbitMQ
```
http://localhost:15672
Identifiants : guest / guest
```

### Vérifier Eureka
```
http://localhost:8761
→ Moderation doit être enregistré
```

### Vérifier l'API
```
http://localhost:8088/swagger-ui.html
```

### Tester un Endpoint
```http
POST http://localhost:8088/api/reports
Content-Type: application/json

{
  "reporterId": 1,
  "targetType": "USER",
  "targetId": 2,
  "reason": "Test"
}
```

---

## 📊 Endpoints Principaux

### Reports (Signalements)
- `POST /api/reports` - Créer un signalement
- `GET /api/reports` - Lister tous
- `GET /api/reports/{id}` - Récupérer un
- `PUT /api/reports/{id}` - Mettre à jour
- `DELETE /api/reports/{id}` - Supprimer

### Reputation Scores
- `GET /api/reputation-scores` - Lister tous
- `GET /api/reputation-scores/{userId}` - Score d'un utilisateur
- `POST /api/reputation-scores` - Créer un score

### Badges
- `GET /api/badges` - Lister tous
- `POST /api/badges` - Créer un badge
- `GET /api/badges/{id}` - Récupérer un badge

### Reviews
- `POST /api/reviews` - Créer un review
- `GET /api/reviews` - Lister tous
- `GET /api/reviews/user/{userId}` - Reviews d'un utilisateur

---

## 📝 Logs à Observer

### Events RabbitMQ
```
===========================
 📩 EVENT REÇU: UserRegistered
===========================
UserId: 1
✅ ReputationScore créé pour userId=1
```

### Appels Feign
```
✅ Reporter vérifié: userId=1
✅ Listing vérifié: listingId=1
```

### Publications
```
✅ Event publié : BadgeAwarded pour userId=1, badge=Expert
✅ Event publié : ReportSubmitted pour reportId=5
```

---

## 🛠️ Configuration

### application.properties
```properties
# Service
spring.application.name=moderation
server.port=8088

# MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/campusshare_db
spring.datasource.username=root
spring.datasource.password=

# RabbitMQ
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest

# Eureka
eureka.client.service-url.defaultZone=http://localhost:8761/eureka

# OpenFeign
feign.client.config.default.connectTimeout=5000
feign.client.config.default.readTimeout=5000
```

---

## 🐛 Problèmes Courants

### RabbitMQ ne démarre pas
```cmd
# Vérifier Erlang
erl -version

# Redémarrer RabbitMQ
rabbitmq-service stop
rabbitmq-service start
```

### Service ne se connecte pas à Eureka
```
1. Vérifier qu'Eureka tourne sur port 8761
2. Vérifier application.properties
3. Redémarrer le service
```

### Messages RabbitMQ non consommés
```
1. Vérifier que le Consumer est démarré
2. Vérifier les logs pour erreurs
3. Vérifier RabbitMQ UI : Connections
```

---

## 📚 Pour Aller Plus Loin

### Documentation Détaillée
👉 **[INDEX_DOCUMENTATION.md](./INDEX_DOCUMENTATION.md)** - Toute la documentation

### Tests Complets
👉 **[TEST_COMMUNICATION.http](./TEST_COMMUNICATION.http)** - 40+ tests

### Architecture
👉 **[SEQUENCE_DIAGRAMS.md](./SEQUENCE_DIAGRAMS.md)** - Diagrammes de flux

---

## 🎓 Projet Académique

**Université** : ESPRIT  
**Projet** : CampusShare  
**Service** : Moderation (Réputation & Modération)  
**Technologies** : Spring Boot 4, Java 17, RabbitMQ, OpenFeign, MySQL  

---

## ✅ Statut

| Fonctionnalité | Statut |
|----------------|--------|
| Configuration RabbitMQ | ✅ Opérationnel |
| Configuration OpenFeign | ✅ Opérationnel |
| Events Consommés (7) | ✅ Implémentés |
| Events Produits (3) | ✅ Implémentés |
| Clients Feign (2) | ✅ Implémentés |
| Tests | ✅ Documentés |
| Documentation | ✅ Complète |

---

## 🚀 Commencer Maintenant

```bash
# 1. Cloner/Télécharger le projet

# 2. Installer RabbitMQ
# Voir README_COMMUNICATION.md pour guide complet

# 3. Démarrer les services
cd Backend\moderation
.\start-services.ps1

# 4. Tester
# Ouvrir TEST_COMMUNICATION.http dans VS Code

# 5. Lire la doc
# Ouvrir INDEX_DOCUMENTATION.md
```

---

**Bon développement ! 🎉**

*Pour toute question, consultez [INDEX_DOCUMENTATION.md](./INDEX_DOCUMENTATION.md)*
