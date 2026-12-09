# 📊 Structure visuelle du microservice Réputation & Modération

## 🗂️ Arborescence complète

```
CampusShare/
│
├── 📄 pom.xml (Configuration Maven)
├── 📄 mvnw & mvnw.cmd (Maven wrapper)
│
├── 📁 src/
│   ├── 📁 main/
│   │   ├── 📁 java/org/example/campusshare/
│   │   │   │
│   │   │   ├── 📄 CampusShareApplication.java (Point d'entrée)
│   │   │   │
│   │   │   ├── 📁 enums/ ⭐ NOUVEAU
│   │   │   │   ├── 📄 ReportStatus.java
│   │   │   │   └── 📄 Decision.java
│   │   │   │
│   │   │   ├── 📁 entity/ ⭐ 5 NOUVELLES ENTITÉS
│   │   │   │   ├── 📄 ReputationScore.java ✨
│   │   │   │   ├── 📄 Badge.java ✨
│   │   │   │   ├── 📄 UserBadge.java ✨
│   │   │   │   ├── 📄 Report.java ✨
│   │   │   │   ├── 📄 ModerationAction.java ✨
│   │   │   │   └── 📄 Review.java (✅ existant, non modifié)
│   │   │   │
│   │   │   ├── 📁 repository/ ⭐ 5 NOUVEAUX REPOSITORIES
│   │   │   │   ├── 📄 ReputationScoreRepository.java ✨
│   │   │   │   ├── 📄 BadgeRepository.java ✨
│   │   │   │   ├── 📄 UserBadgeRepository.java ✨
│   │   │   │   ├── 📄 ReportRepository.java ✨
│   │   │   │   ├── 📄 ModerationActionRepository.java ✨
│   │   │   │   └── 📄 ReviewRepository.java (✅ existant, non modifié)
│   │   │   │
│   │   │   ├── 📁 service/ ⭐ 5 NOUVEAUX SERVICES
│   │   │   │   ├── 📄 ReputationScoreService.java ✨
│   │   │   │   ├── 📄 BadgeService.java ✨
│   │   │   │   ├── 📄 UserBadgeService.java ✨
│   │   │   │   ├── 📄 ReportService.java ✨
│   │   │   │   ├── 📄 ModerationActionService.java ✨
│   │   │   │   └── 📄 ReviewService.java (✅ existant, non modifié)
│   │   │   │
│   │   │   └── 📁 controller/ ⭐ 5 NOUVEAUX CONTROLLERS
│   │   │       ├── 📄 ReputationScoreController.java ✨
│   │   │       ├── 📄 BadgeController.java ✨
│   │   │       ├── 📄 UserBadgeController.java ✨
│   │   │       ├── 📄 ReportController.java ✨
│   │   │       ├── 📄 ModerationActionController.java ✨
│   │   │       └── 📄 ReviewController.java (✅ existant, non modifié)
│   │   │
│   │   └── 📁 resources/
│   │       └── 📄 application.properties (Configuration DB)
│   │
│   └── 📁 test/
│       └── 📁 java/org/example/campusshare/
│           └── 📄 CampusShareApplicationTests.java
│
├── 📄 API_ROUTES_REPUTATION.md ⭐ Documentation API
├── 📄 REPUTATION_MODERATION_IMPLEMENTATION.md ⭐ Guide d'implémentation
├── 📄 README_REPUTATION.md ⭐ Documentation du microservice
├── 📄 TEST_ENDPOINTS.http ⭐ Fichier de tests HTTP
└── 📄 STRUCTURE_VISUELLE.md ⭐ Ce fichier

Légende :
✨ = Fichiers créés (nouveaux)
✅ = Fichiers existants (non modifiés)
⭐ = Documentation créée
```

---

## 🎯 Entités et leurs responsabilités

```
┌─────────────────────────────────────────────────────────────────┐
│                    MICROSERVICE RÉPUTATION                       │
└─────────────────────────────────────────────────────────────────┘

┌──────────────────────┐
│  ReputationScore     │  → Score de réputation d'un utilisateur
│  ----------------    │     • userId (PK)
│  - averageRating     │     • Moyenne des notes
│  - reviewCount       │     • Nombre d'avis reçus
└──────────────────────┘

┌──────────────────────┐
│  Badge               │  → Définition des badges
│  ----------------    │     • id (PK)
│  - name              │     • Nom unique du badge
│  - description       │     • Description
│  - threshold         │     • Seuil pour l'obtenir
└──────────────────────┘

┌──────────────────────┐
│  UserBadge           │  → Attribution badge → utilisateur
│  ----------------    │     • id (PK)
│  - userId            │     • Référence utilisateur
│  - badgeId           │     • Référence badge
│  - awardedAt         │     • Date d'attribution
└──────────────────────┘

┌──────────────────────┐
│  Report              │  → Signalement d'abus
│  ----------------    │     • id (PK)
│  - reporterId        │     • Qui signale
│  - targetType        │     • Type de cible
│  - targetId          │     • ID de la cible
│  - reason            │     • Raison du signalement
│  - status            │     • OPEN/RESOLVED/REJECTED
│  - createdAt         │     • Date de création
└──────────────────────┘

┌──────────────────────┐
│  ModerationAction    │  → Action de modération
│  ----------------    │     • id (PK)
│  - reportId          │     • Signalement traité
│  - adminId           │     • Admin responsable
│  - decision          │     • DISMISS/WARN/HIDE/SUSPEND
│  - note              │     • Note explicative
│  - actionAt          │     • Date de l'action
└──────────────────────┘

┌──────────────────────┐
│  Review (existant)   │  → Avis sur un échange
│  ----------------    │     • id (PK)
│  - exchangeId        │     • Échange concerné
│  - authorId          │     • Auteur de l'avis
│  - targetId          │     • Utilisateur évalué
│  - rating            │     • Note (1-5)
│  - comment           │     • Commentaire
└──────────────────────┘
```

---

## 🔄 Relations entre entités

```
              ┌──────────────┐
              │     User     │ (Microservice User/Auth)
              │  (externe)   │
              └──────┬───────┘
                     │
        ┌────────────┼────────────┐
        │            │            │
        ▼            ▼            ▼
┌──────────────┐  ┌──────────┐  ┌──────────────┐
│ Reputation   │  │ UserBadge│  │    Review    │
│   Score      │  │          │  │   (ancien)   │
│   (1:1)      │  │  (N:1)   │  │    (N:1)     │
└──────────────┘  └────┬─────┘  └──────────────┘
                       │
                       ▼
                  ┌──────────┐
                  │  Badge   │
                  │  (1:N)   │
                  └──────────┘

┌───────────���──┐        ┌──────────────────┐
│    Report    │───────▶│ ModerationAction │
│    (1:1)     │        │      (1:0..1)    │
└──────────────┘        └──────────────────┘
```

---

## 🌐 Flux des endpoints

```
CLIENT (Postman/Angular)
    │
    ▼
┌─────────────────────────────────────────┐
│      API Gateway (port 8080)            │
│      /api/badges                        │
│      /api/reputation-scores             │
│      /api/user-badges                   │
│      /api/reports                       │
│      /api/moderation-actions            │
│      /api/reviews                       │
└─────────────────────────────────────────┘
    │
    ▼
┌─────────────────────────────────────────┐
│         CONTROLLERS                     │
│  BadgeController                        │
│  ReputationScoreController              │
│  UserBadgeController                    │
│  ReportController                       │
│  ModerationActionController             │
│  ReviewController (existant)            │
└─────────────────────────────────────────┘
    │
    ▼
┌─────────────────────────────────────────┐
│         SERVICES                        │
│  BadgeService                           │
│  ReputationScoreService                 │
│  UserBadgeService                       │
│  ReportService                          │
│  ModerationActionService                │
│  ReviewService (existant)               │
└─────────────────────────────────────────┘
    │
    ▼
┌─────────────────────────────────────────┐
│         REPOSITORIES                    │
│  BadgeRepository                        │
│  ReputationScoreRepository              │
│  UserBadgeRepository                    │
│  ReportRepository                       │
│  ModerationActionRepository             │
│  ReviewRepository (existant)            │
└─────────────────────────────────────────┘
    │
    ▼
┌─────────────────────────────────────────┐
│      BASE DE DONNÉES MySQL              │
│      campusshare_db                     │
│                                         │
│  Tables :                               │
│  - badges                               │
│  - reputation_scores                    │
│  - user_badges                          │
│  - reports                              │
│  - moderation_actions                   │
│  - reviews                              │
└─────────────────────────────────────────┘
```

---

## 📋 Opérations CRUD par entité

```
┌─────────────────────────────────────────────────────────────┐
│  BADGE                                                      │
├─────────────────────────────────────────────────────────────┤
│  ✅ CREATE    POST   /api/badges                           │
│  ✅ READ ALL  GET    /api/badges                           │
│  ✅ READ ONE  GET    /api/badges/{id}                      │
│  ✅ READ NAME GET    /api/badges/name/{name}               │
│  ✅ UPDATE    PUT    /api/badges/{id}                      │
│  ✅ DELETE    DELETE /api/badges/{id}                      │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│  REPUTATION SCORE                                           │
├─────────────────────────────────────────────────────────────┤
│  ✅ CREATE    POST   /api/reputation-scores                │
│  ✅ READ ALL  GET    /api/reputation-scores                │
│  ✅ READ ONE  GET    /api/reputation-scores/{userId}       │
│  ✅ UPDATE    PUT    /api/reputation-scores/{userId}       │
│  ✅ DELETE    DELETE /api/reputation-scores/{userId}       │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│  USER BADGE                                                 │
├─────────────────────────────────────────────────────────────┤
│  ✅ CREATE    POST   /api/user-badges                      │
│  ✅ READ ALL  GET    /api/user-badges                      │
│  ✅ READ ONE  GET    /api/user-badges/{id}                 │
│  ✅ READ USER GET    /api/user-badges/user/{userId}        │
│  ✅ READ BADG GET    /api/user-badges/badge/{badgeId}      │
│  ✅ UPDATE    PUT    /api/user-badges/{id}                 │
│  ✅ DELETE    DELETE /api/user-badges/{id}                 │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│  REPORT                                                     │
├─────────────────────────────────────────────────────────────┤
│  ✅ CREATE    POST   /api/reports                          │
│  ✅ READ ALL  GET    /api/reports                          │
│  ✅ READ ONE  GET    /api/reports/{id}                     │
│  ✅ READ STAT GET    /api/reports/status/{status}          │
│  ✅ READ REPR GET    /api/reports/reporter/{reporterId}    │
│  ✅ READ TARG GET    /api/reports/target/{targetId}        │
│  ✅ UPDATE    PUT    /api/reports/{id}                     │
│  ✅ DELETE    DELETE /api/reports/{id}                     │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│  MODERATION ACTION                                          │
├─────────────────────────────────────────────────────────────┤
│  ✅ CREATE    POST   /api/moderation-actions               │
│  ✅ READ ALL  GET    /api/moderation-actions               │
│  ✅ READ ONE  GET    /api/moderation-actions/{id}          │
│  ✅ READ REPO GET    /api/moderation-actions/report/{id}   │
│  ✅ READ ADMI GET    /api/moderation-actions/admin/{id}    │
│  ✅ UPDATE    PUT    /api/moderation-actions/{id}          │
│  ✅ DELETE    DELETE /api/moderation-actions/{id}          │
└─────────────────────────────────────────────────────────────┘
```

---

## 📊 Statistiques de l'implémentation

```
┌─────────────────────────────────────┐
│  RÉSUMÉ DE L'IMPLÉMENTATION         │
├─────────────────────────────────────┤
│  📄 Fichiers créés : 27             │
│  🏗️ Entités : 5 nouvelles           │
│  📦 Repositories : 5 nouveaux       │
│  ⚙️ Services : 5 nouveaux            │
│  🌐 Controllers : 5 nouveaux        │
│  🔢 Enums : 2 nouveaux              │
│  📚 Documentation : 5 fichiers      │
│                                     │
│  ✅ Code existant : 0 modification  │
│  ✅ Review : Intact                 │
│  ✅ Rétrocompatibilité : 100%       │
└─────────────────────────────────────┘
```

---

## 🎨 Codes de couleur des réponses HTTP

```
┌────────────────────────────────────────────┐
│  CODES HTTP UTILISÉS                       │
├────────────────────────────────────────────┤
│  🟢 200 OK          → Lecture réussie      │
│  🟢 201 Created     → Création réussie     │
│  🟢 204 No Content  → Suppression réussie  │
│  🟡 400 Bad Request → Données invalides    │
│  🔴 404 Not Found   → Ressource introuvable│
│  🔴 500 Server Err  → Erreur serveur       │
└────────────────────────────────────────────┘
```

---

## 🔐 Checklist de sécurité (à faire)

```
┌─────────────────────────────────────────────┐
│  SÉCURITÉ À IMPLÉMENTER                     │
├─────────────────────────────────────────────┤
│  ⬜ JWT Authentication                      │
│  ⬜ Autorisation par rôle (USER/ADMIN)      │
│  ⬜ Validation des entrées (@Valid)         │
│  ⬜ Rate limiting sur les signalements      │
│  ⬜ CORS configuration                       │
│  ⬜ HTTPS en production                      │
│  ⬜ Gestion des erreurs (@ControllerAdvice) │
│  ⬜ Logging des actions sensibles           │
└─────────────────────────────────────────────┘
```

---

## 🚦 Étapes de démarrage

```
1. 🗄️  Créer la base de données MySQL
   └─► CREATE DATABASE campusshare_db;

2. ⚙️  Configurer application.properties
   └─► Vérifier username/password MySQL

3. 🚀 Lancer l'application
   └─► mvn spring-boot:run

4. ✅ Vérifier le démarrage
   └─► curl http://localhost:8080/api/badges

5. 🧪 Tester les endpoints
   └─► Utiliser TEST_ENDPOINTS.http
```

---

## 📞 Support et documentation

```
📖 Documentation complète
├── README_REPUTATION.md (Guide principal)
├── API_ROUTES_REPUTATION.md (Liste des routes)
├── REPUTATION_MODERATION_IMPLEMENTATION.md (Détails techniques)
├── TEST_ENDPOINTS.http (Tests prêts à l'emploi)
└── STRUCTURE_VISUELLE.md (Ce document)

📧 Contact : [Votre équipe]
🌐 Projet : CampusShare+ (AWD 2024-2025)
```

---

**🎉 Félicitations ! Votre microservice Réputation & Modération est complet ! 🎉**
