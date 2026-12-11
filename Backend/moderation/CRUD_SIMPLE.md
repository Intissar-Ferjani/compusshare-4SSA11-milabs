# ✅ CRUD Simple - Microservice Réputation & Modération

## 📋 Résumé

Toutes les entités ont **uniquement les 5 opérations CRUD de base** :
- ✅ **CREATE** (POST)
- ✅ **READ ALL** (GET)
- ✅ **READ ONE** (GET /{id})
- ✅ **UPDATE** (PUT /{id})
- ✅ **DELETE** (DELETE /{id})

**Aucune recherche avancée** - Juste le CRUD basique !

---

## 🎯 Endpoints par entité (5 chacun)

### 1. Badge
```
POST   /api/badges       → Créer un badge
GET    /api/badges       → Lister tous les badges
GET    /api/badges/{id}  → Obtenir un badge par ID
PUT    /api/badges/{id}  → Mettre à jour un badge
DELETE /api/badges/{id}  → Supprimer un badge
```

### 2. ReputationScore
```
POST   /api/reputation-scores           → Créer un score
GET    /api/reputation-scores           → Lister tous les scores
GET    /api/reputation-scores/{userId}  → Obtenir un score par userId
PUT    /api/reputation-scores/{userId}  → Mettre à jour un score
DELETE /api/reputation-scores/{userId}  → Supprimer un score
```

### 3. UserBadge
```
POST   /api/user-badges       → Créer une attribution
GET    /api/user-badges       → Lister toutes les attributions
GET    /api/user-badges/{id}  → Obtenir une attribution par ID
PUT    /api/user-badges/{id}  → Mettre à jour une attribution
DELETE /api/user-badges/{id}  → Supprimer une attribution
```

### 4. Report
```
POST   /api/reports       → Créer un signalement
GET    /api/reports       → Lister tous les signalements
GET    /api/reports/{id}  → Obtenir un signalement par ID
PUT    /api/reports/{id}  → Mettre à jour un signalement
DELETE /api/reports/{id}  → Supprimer un signalement
```

### 5. ModerationAction
```
POST   /api/moderation-actions       → Créer une action
GET    /api/moderation-actions       → Lister toutes les actions
GET    /api/moderation-actions/{id}  → Obtenir une action par ID
PUT    /api/moderation-actions/{id}  → Mettre à jour une action
DELETE /api/moderation-actions/{id}  → Supprimer une action
```

### 6. Review (existant, non modifié)
```
POST   /api/reviews       → Créer un avis
GET    /api/reviews       → Lister tous les avis
GET    /api/reviews/{id}  → Obtenir un avis par ID
```

---

## 📊 Total : 27 endpoints

- Badge : 5 endpoints
- ReputationScore : 5 endpoints
- UserBadge : 5 endpoints
- Report : 5 endpoints
- ModerationAction : 5 endpoints
- Review : 3 endpoints (existant)

**Total : 28 endpoints**

---

## 🧪 Exemples de tests CRUD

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

### Lire tous les badges
```bash
GET http://localhost:8080/api/badges
```

### Lire un badge par ID
```bash
GET http://localhost:8080/api/badges/1
```

### Mettre à jour un badge
```bash
PUT http://localhost:8080/api/badges/1
Content-Type: application/json

{
  "name": "Helper Gold",
  "description": "10 échanges réussis - Mis à jour",
  "threshold": 10
}
```

### Supprimer un badge
```bash
DELETE http://localhost:8080/api/badges/1
```

---

## 🏗️ Structure

```
src/main/java/org/example/campusshare/
├── entity/
│   ├── Badge.java
│   ├── ReputationScore.java
│   ├── UserBadge.java
│   ├── Report.java
│   ├── ModerationAction.java
│   └── Review.java (existant)
├── repository/
│   ├── BadgeRepository.java (JpaRepository - CRUD basique)
│   ├── ReputationScoreRepository.java
│   ├── UserBadgeRepository.java
│   ├── ReportRepository.java
│   ├── ModerationActionRepository.java
│   └── ReviewRepository.java (existant)
├── service/
│   ├── BadgeService.java (5 méthodes CRUD)
│   ├── ReputationScoreService.java
│   ├── UserBadgeService.java
│   ├── ReportService.java
│   ├── ModerationActionService.java
│   └── ReviewService.java (existant)
└── controller/
    ├── BadgeController.java (5 endpoints CRUD)
    ├── ReputationScoreController.java
    ├── UserBadgeController.java
    ├── ReportController.java
    ├── ModerationActionController.java
    └── ReviewController.java (existant)
```

---

## ✅ Code existant

**Review** : Aucune modification - Intact à 100%

---

## 🚀 Pour démarrer

1. Créer la base : `CREATE DATABASE campusshare_db;`
2. Lancer : `mvn spring-boot:run`
3. Tester : `curl http://localhost:8080/api/badges`

---

**Simple et efficace - Juste le CRUD ! ✨**
