# 🔗 Relations entre les entités - Microservice Réputation & Modération

## 📊 Schéma simplifié des relations

```
┌──────────────────────────────────────────────────────────────┐
│                     ENTITÉS PRINCIPALES                       │
└──────────────────────────────────────────────────────────────┘

┌─────────────┐
│   Review    │  Avis sur un échange
│─────────────│
│ id (UUID)   │
│ exchangeId  │ → Référence vers Exchange (autre microservice)
│ authorId    │ → Référence vers User (autre microservice)
│ targetId    │ → Référence vers User (autre microservice)
│ rating      │ Note de 1 à 5
│ comment     │
│ createdAt   │ ✨ Date automatique
└─────────────┘
       │
       │ (calcule)
       ↓
┌─────────────────┐
│ ReputationScore │  Score calculé à partir des reviews
│─────────────────│
│ userId (PK)     │ → Référence vers User (autre microservice)
│ averageRating   │ Moyenne calculée automatiquement
│ reviewCount     │ Nombre d'avis reçus
└─────────────────┘
       │
       │ (détermine)
       ↓
┌─────────────┐
│  UserBadge  │  Attribution d'un badge à un utilisateur
│─────────────│
│ id (PK)     │
│ userId      │ → Référence vers User (autre microservice)
│ badgeId     │ → Référence vers Badge
│ awardedAt   │ Date d'attribution
└─────────────┘
       │
       │ (référence)
       ↓
┌─────────────┐
│   Badge     │  Définition des badges disponibles
│─────────────│
│ id (PK)     │
│ name        │ Nom unique du badge
│ description │
│ threshold   │ Seuil requis (nombre d'avis)
└─────────────┘


┌─────────────┐
│   Report    │  Signalement d'abus
│─────────────│
│ id (PK)     │
│ reporterId  │ → Référence vers User (autre microservice)
│ targetType  │ Type de cible (USER, CONTENT, etc.)
│ targetId    │ → Référence vers la cible
│ reason      │
│ status      │ OPEN, RESOLVED, REJECTED
│ createdAt   │ ✨ Date automatique
└─────────────┘
       │
       │ (traité par)
       ↓
┌─────────────────┐
│ ModerationAction│  Décision de l'administrateur
│─────────────────│
│ id (PK)         │
│ reportId        │ → Référence vers Report (1:1)
│ adminId         │ → Référence vers Admin (autre microservice)
│ decision        │ DISMISS, WARN, HIDE_CONTENT, SUSPEND_USER
│ note            │
│ actionAt        │ ✨ Date automatique
└─────────────────┘
```

---

## 🔄 Flux de données

### Flux 1 : De l'avis au badge

```
1. Un utilisateur reçoit un Review
   ↓
2. Le ReputationScore est mis à jour automatiquement
   - averageRating recalculé
   - reviewCount incrémenté
   ↓
3. Le système vérifie les seuils des badges
   ↓
4. Si seuil atteint → UserBadge créé automatiquement
```

**Code à appeler après création d'un Review** :
```java
// 1. Review créé via ReviewController
Review review = reviewService.ajouterReview(review);

// 2. Mettre à jour le score (converti en Long si nécessaire)
// targetId est UUID, à convertir ou mapper vers userId Long
reputationScoreService.updateScoreAfterReview(targetUserId, review.getRating());

// 3. Vérifier et attribuer badges
badgeService.checkAndAwardBadges(targetUserId);
```

---

### Flux 2 : Du signalement à la modération

```
1. Un utilisateur crée un Report
   ↓
2. Un administrateur consulte les Reports (status = OPEN)
   ↓
3. L'administrateur crée une ModerationAction
   - Prend une décision (WARN, HIDE_CONTENT, etc.)
   ↓
4. Le Report est mis à jour (status = RESOLVED)
```

**Code du flux** :
```java
// 1. Création du signalement
Report report = reportService.createReport(report);

// 2. Admin traite le signalement
ModerationAction action = new ModerationAction();
action.setReportId(report.getId());
action.setAdminId(adminId);
action.setDecision(Decision.WARN);
moderationActionService.createModerationAction(action);

// 3. Mise à jour du Report
report.setStatus(ReportStatus.RESOLVED);
reportService.updateReport(report.getId(), report);
```

---

## 📋 Cardinalités des relations

| Relation | Type | Cardinalité |
|----------|------|-------------|
| **Review → User (target)** | Référence externe | N:1 |
| **ReputationScore → User** | Référence externe | 1:1 |
| **ReputationScore → Review** | Calculé à partir de | 1:N |
| **UserBadge → User** | Référence externe | N:1 |
| **UserBadge → Badge** | Référence interne | N:1 |
| **Report → User (reporter)** | Référence externe | N:1 |
| **Report → ModerationAction** | Lien interne | 1:0..1 |
| **ModerationAction → Admin** | Référence externe | N:1 |

---

## 🎯 Types d'ID utilisés

| Entité | Type d'ID | Raison |
|--------|-----------|--------|
| **Review** | UUID | Créé à l'origine, distribué |
| **ReputationScore** | Long (userId) | PK = userId, référence User |
| **Badge** | Long | Auto-incrémenté |
| **UserBadge** | Long | Auto-incrémenté |
| **Report** | Long | Auto-incrémenté |
| **ModerationAction** | Long | Auto-incrémenté |

⚠️ **Attention** : Conversion nécessaire entre UUID (Review) et Long (ReputationScore) si on lie directement.

---

## 🔗 Références externes (vers autres microservices)

Ces références ne sont **PAS des clés étrangères** en base de données, mais des identifiants stockés :

| Champ | Référence vers | Microservice |
|-------|----------------|--------------|
| `Review.authorId` | Utilisateur | User/Auth |
| `Review.targetId` | Utilisateur évalué | User/Auth |
| `Review.exchangeId` | Échange | Échange |
| `ReputationScore.userId` | Utilisateur | User/Auth |
| `UserBadge.userId` | Utilisateur | User/Auth |
| `Report.reporterId` | Utilisateur | User/Auth |
| `Report.targetId` | Cible (User ou autre) | Variable |
| `ModerationAction.adminId` | Administrateur | User/Auth |

---

## 🧮 Calculs automatiques

### 1. ReputationScore - Calcul de la moyenne

**Formule** :
```
Nouvelle moyenne = (Ancienne moyenne × Nombre d'avis + Nouvelle note) / (Nombre d'avis + 1)
```

**Exemple** :
```
Situation initiale :
- averageRating = 4.5
- reviewCount = 10

Nouvel avis avec rating = 5

Calcul :
nouvelle moyenne = (4.5 × 10 + 5) / 11
                 = (45 + 5) / 11
                 = 50 / 11
                 = 4.545

Résultat :
- averageRating = 4.55
- reviewCount = 11
```

### 2. UserBadge - Attribution automatique

**Logique** :
```
Pour chaque Badge :
  Si reviewCount >= badge.threshold
  ET UserBadge n'existe pas déjà
    Alors créer UserBadge
```

**Exemple** :
```
Badges définis :
- Helper Bronze : threshold = 5
- Helper Silver : threshold = 10
- Helper Gold : threshold = 20

Utilisateur avec reviewCount = 12
→ Reçoit automatiquement : Bronze ET Silver
```

---

## 🎨 Diagramme de classes UML (simplifié)

```plantuml
@startuml

class Review {
  -id : UUID
  -exchangeId : UUID
  -authorId : UUID
  -targetId : UUID
  -rating : int
  -comment : String
  -createdAt : LocalDateTime
}

class ReputationScore {
  -userId : Long (PK)
  -averageRating : Double
  -reviewCount : Integer
  +updateScoreAfterReview(rating)
}

class Badge {
  -id : Long
  -name : String
  -description : String
  -threshold : Integer
}

class UserBadge {
  -id : Long
  -userId : Long
  -badgeId : Long
  -awardedAt : LocalDateTime
}

class Report {
  -id : Long
  -reporterId : Long
  -targetType : String
  -targetId : Long
  -reason : String
  -status : ReportStatus
  -createdAt : LocalDateTime
}

class ModerationAction {
  -id : Long
  -reportId : Long
  -adminId : Long
  -decision : Decision
  -note : String
  -actionAt : LocalDateTime
}

Review ..> ReputationScore : calcule
ReputationScore --> UserBadge : détermine
UserBadge --> Badge : référence
Report --> ModerationAction : traité par

@enduml
```

---

## 📝 Notes importantes

1. **Pas de clés étrangères** entre microservices (architecture distribuée)
2. **Calculs automatiques** à intégrer dans le workflow réel
3. **UUID vs Long** : Attention à la conversion si liaison directe
4. **Relations 1:0..1** : Un Report peut ne pas avoir de ModerationAction
5. **Relations N:1** : Un User peut avoir plusieurs Reviews, Reports, Badges

---

## 🚀 Prochaines étapes pour l'intégration

1. **Événements RabbitMQ** :
   - `ExchangeConfirmed` → Créer Review possible
   - `ReviewCreated` → Mettre à jour ReputationScore
   - `BadgeAwarded` → Notifier l'utilisateur

2. **API Gateway** :
   - Vérifier l'existence des users via User/Auth
   - Autorisation (JWT)

3. **Tests d'intégration** :
   - Flux complet : Review → Score → Badge
   - Flux complet : Report → ModerationAction

---

**📐 Ce schéma représente la structure de votre diagramme de classes !**
