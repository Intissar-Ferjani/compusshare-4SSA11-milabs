# Microservice Réputation & Modération - Implémentation CRUD

## ✅ Résumé de l'implémentation

Toutes les entités du microservice Réputation & Modération ont été créées avec les opérations CRUD complètes, **sans toucher au code existant** (Review).

---

## 📁 Structure créée

```
src/main/java/org/example/campusshare/
├── enums/
│   ├── ReportStatus.java (OPEN, RESOLVED, REJECTED)
│   └── Decision.java (DISMISS, WARN, HIDE_CONTENT, SUSPEND_USER)
├── entity/
│   ├── ReputationScore.java
│   ├── Badge.java
│   ├── UserBadge.java
│   ├── Report.java
│   ├── ModerationAction.java
│   └── Review.java (existant - non modifié)
├── repository/
│   ├── ReputationScoreRepository.java
│   ├── BadgeRepository.java
│   ├── UserBadgeRepository.java
│   ├── ReportRepository.java
│   ├── ModerationActionRepository.java
│   └── ReviewRepository.java (existant - non modifié)
├── service/
│   ├── ReputationScoreService.java
│   ├── BadgeService.java
│   ├── UserBadgeService.java
│   ├── ReportService.java
│   ├── ModerationActionService.java
│   └── ReviewService.java (existant - non modifié)
└── controller/
    ├── ReputationScoreController.java
    ├── BadgeController.java
    ├── UserBadgeController.java
    ├── ReportController.java
    ├── ModerationActionController.java
    └── ReviewController.java (existant - non modifié)
```

---

## 🎯 Entités créées

### 1. ReputationScore
- **Table** : `reputation_scores`
- **Clé primaire** : `userId` (Long)
- **Champs** : averageRating, reviewCount
- **Rôle** : Score de réputation calculé à partir des avis

### 2. Badge
- **Table** : `badges`
- **Clé primaire** : `id` (Long, auto-généré)
- **Champs** : name, description, threshold
- **Rôle** : Définition des badges disponibles

### 3. UserBadge
- **Table** : `user_badges`
- **Clé primaire** : `id` (Long, auto-généré)
- **Champs** : userId, badgeId, awardedAt
- **Rôle** : Attribution des badges aux utilisateurs

### 4. Report
- **Table** : `reports`
- **Clé primaire** : `id` (Long, auto-généré)
- **Champs** : reporterId, targetType, targetId, reason, status, createdAt
- **Rôle** : Signalements d'abus

### 5. ModerationAction
- **Table** : `moderation_actions`
- **Clé primaire** : `id` (Long, auto-généré)
- **Champs** : reportId, adminId, decision, note, actionAt
- **Rôle** : Actions de modération prises par les administrateurs

---

## 🔧 Opérations CRUD disponibles

Chaque entité dispose des opérations suivantes :

### Opérations de base
- ✅ **CREATE** (POST) - Créer une nouvelle ressource
- ✅ **READ ALL** (GET) - Lire toutes les ressources
- ✅ **READ ONE** (GET /{id}) - Lire une ressource par ID
- ✅ **UPDATE** (PUT /{id}) - Mettre à jour une ressource
- ✅ **DELETE** (DELETE /{id}) - Supprimer une ressource

### Opérations avancées

**Badge**
- GET `/api/badges/name/{name}` - Recherche par nom

**UserBadge**
- GET `/api/user-badges/user/{userId}` - Tous les badges d'un utilisateur
- GET `/api/user-badges/badge/{badgeId}` - Tous les utilisateurs avec un badge

**Report**
- GET `/api/reports/status/{status}` - Signalements par statut
- GET `/api/reports/reporter/{reporterId}` - Signalements d'un rapporteur
- GET `/api/reports/target/{targetId}` - Signalements d'une cible

**ModerationAction**
- GET `/api/moderation-actions/report/{reportId}` - Action pour un signalement
- GET `/api/moderation-actions/admin/{adminId}` - Actions d'un administrateur

---

## 📊 Relations entre entités

Selon le diagramme de classes du document :

1. **ReputationScore ↔ Review** (1 - \*)
   - Un score est calculé à partir de plusieurs avis

2. **ReputationScore ↔ UserBadge** (1 - \*)
   - Un score possède plusieurs attributions de badges

3. **Badge ↔ UserBadge** (1 - \*)
   - Un badge peut être attribué à plusieurs utilisateurs

4. **Report ↔ ModerationAction** (1 - 0..1)
   - Un signalement peut avoir une action de modération

---

## 🚀 Pour démarrer

### 1. Configuration de la base de données

Le fichier `application.properties` est déjà configuré :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/campusshare_db
spring.datasource.username=root
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

### 2. Créer la base de données

```sql
CREATE DATABASE IF NOT EXISTS campusshare_db;
```

### 3. Lancer l'application

L'application créera automatiquement les tables au démarrage grâce à `hibernate.ddl-auto=update`.

### 4. Tester les endpoints

Utilisez Postman, curl ou tout autre client REST. Consultez `API_ROUTES_REPUTATION.md` pour les détails.

---

## 🧪 Exemples de tests

### Créer un badge
```bash
POST http://localhost:8080/api/badges
Content-Type: application/json

{
  "name": "Helper Gold",
  "description": "10 échanges réussis",
  "threshold": 10
}
```

### Créer un signalement
```bash
POST http://localhost:8080/api/reports
Content-Type: application/json

{
  "reporterId": 1,
  "targetType": "USER",
  "targetId": 5,
  "reason": "Comportement inapproprié",
  "status": "OPEN"
}
```

### Obtenir le score d'un utilisateur
```bash
GET http://localhost:8080/api/reputation-scores/1
```

---

## 📝 Notes importantes

1. **Code existant préservé** : Le code de Review (entity, repository, service, controller) n'a pas été modifié.

2. **Type d'ID** : Conformément à la documentation, les entités utilisent `Long` comme type d'ID (sauf ReputationScore qui utilise userId comme clé primaire).

3. **Enums** : Deux enums ont été créés selon la spécification :
   - `ReportStatus` : OPEN, RESOLVED, REJECTED
   - `Decision` : DISMISS, WARN, HIDE_CONTENT, SUSPEND_USER

4. **Timestamps automatiques** : Les champs `createdAt`, `awardedAt`, et `actionAt` sont automatiquement remplis via `@PrePersist`.

5. **Validation** : Utilisez `@Valid` dans les controllers si vous souhaitez ajouter des validations (nécessite des annotations dans les entités).

---

## 🔄 Prochaines étapes suggérées

1. **Ajouter la validation** : Annoter les entités avec `@NotNull`, `@Size`, etc.
2. **Gestion des erreurs** : Implémenter un `@ControllerAdvice` pour gérer les exceptions
3. **DTOs** : Créer des DTOs pour séparer la couche présentation de la couche données
4. **Intégration** : Connecter avec les autres microservices (User/Auth, Échange)
5. **Événements RabbitMQ** : Implémenter les événements asynchrones
6. **Tests** : Ajouter des tests unitaires et d'intégration
7. **Sécurité JWT** : Ajouter l'authentification JWT sur les endpoints

---

## 📖 Références

- Document de spécification : `CampusShare-dossier-complet.docx`
- Routes API : `API_ROUTES_REPUTATION.md`
- Architecture : Section "Réputation & Modération" du dossier

---

**Auteur** : Microservice Réputation & Modération  
**Date** : 2026  
**Version** : 1.0.0
