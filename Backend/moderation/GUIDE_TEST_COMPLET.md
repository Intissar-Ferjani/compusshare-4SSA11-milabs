# 🧪 Guide de test complet - Microservice Réputation & Modération

## 🎯 Ordre des tests (étape par étape)

---

## ✅ ÉTAPE 1 : Review CRUD

### Prérequis
- Base de données créée : `campusshare_db`
- Application lancée : `mvn spring-boot:run`

### Tests Postman

#### 1.1 CREATE - Créer un avis
```
POST http://localhost:8080/api/reviews
Content-Type: application/json

{
  "exchangeId": "550e8400-e29b-41d4-a716-446655440000",
  "authorId": "660e8400-e29b-41d4-a716-446655440001",
  "targetId": "770e8400-e29b-41d4-a716-446655440002",
  "rating": 5,
  "comment": "Excellent échange !"
}
```
✅ Attendu : Status 200, Review créé avec `id` et `createdAt` automatique

#### 1.2 READ ALL - Lire tous les avis
```
GET http://localhost:8080/api/reviews
```
✅ Attendu : Status 200, liste des reviews

#### 1.3 READ ONE - Lire un avis par ID
```
GET http://localhost:8080/api/reviews/{id}
```
(Remplacer `{id}` par l'ID reçu à l'étape 1.1)

✅ Attendu : Status 200, détails du review

#### 1.4 UPDATE - Modifier un avis
```
PUT http://localhost:8080/api/reviews/{id}
Content-Type: application/json

{
  "exchangeId": "550e8400-e29b-41d4-a716-446655440000",
  "authorId": "660e8400-e29b-41d4-a716-446655440001",
  "targetId": "770e8400-e29b-41d4-a716-446655440002",
  "rating": 4,
  "comment": "Très bon échange - Modifié"
}
```
✅ Attendu : Status 200, review modifié

#### 1.5 DELETE - Supprimer un avis
```
DELETE http://localhost:8080/api/reviews/{id}
```
✅ Attendu : Status 200 ou 204

---

## ✅ ÉTAPE 2 : Report CRUD

### Créer des signalements

#### 2.1 CREATE - Signalement par un étudiant
```
POST http://localhost:8080/api/reports
Content-Type: application/json

{
  "reporterId": 1,
  "targetType": "USER",
  "targetId": 5,
  "reason": "Comportement inapproprié lors de l'échange",
  "status": "OPEN"
}
```
✅ Attendu : Status 201, Report créé avec `createdAt`

#### 2.2 CREATE - Autre signalement
```
POST http://localhost:8080/api/reports
Content-Type: application/json

{
  "reporterId": 2,
  "targetType": "CONTENT",
  "targetId": 10,
  "reason": "Contenu offensant",
  "status": "OPEN"
}
```

#### 2.3 READ ALL - Tous les signalements
```
GET http://localhost:8080/api/reports
```

#### 2.4 READ ONE - Un signalement
```
GET http://localhost:8080/api/reports/1
```

#### 2.5 UPDATE - Changer le statut
```
PUT http://localhost:8080/api/reports/1
Content-Type: application/json

{
  "reporterId": 1,
  "targetType": "USER",
  "targetId": 5,
  "reason": "Comportement inapproprié lors de l'échange",
  "status": "RESOLVED"
}
```

---

## ✅ ÉTAPE 3 : ModerationAction

### Décision de l'administrateur

#### 3.1 CREATE - Action de modération
```
POST http://localhost:8080/api/moderation-actions
Content-Type: application/json

{
  "reportId": 1,
  "adminId": 100,
  "decision": "WARN",
  "note": "Premier avertissement pour comportement inapproprié"
}
```
✅ Attendu : Status 201, action créée avec `actionAt`

#### 3.2 CREATE - Autre action
```
POST http://localhost:8080/api/moderation-actions
Content-Type: application/json

{
  "reportId": 2,
  "adminId": 100,
  "decision": "HIDE_CONTENT",
  "note": "Contenu masqué après vérification"
}
```

#### 3.3 READ - Vérifier la relation Report ↔ ModerationAction
```
GET http://localhost:8080/api/moderation-actions
```
Vérifier que les actions sont bien liées aux reports via `reportId`

---

## ✅ ÉTAPE 4 : ReputationScore (calcul automatique)

### Test du calcul automatique de la moyenne

#### 4.1 Créer manuellement un score initial (optionnel)
```
POST http://localhost:8080/api/reputation-scores
Content-Type: application/json

{
  "userId": 123,
  "averageRating": 0.0,
  "reviewCount": 0
}
```

#### 4.2 Simuler la mise à jour après un avis

**Scénario** : Un utilisateur (ID: 123) reçoit 3 avis avec les notes 5, 4, 5

Pour tester la fonction automatique, vous pouvez créer un endpoint de test ou appeler la méthode depuis un test unitaire :

```java
// Dans ReputationScoreService
// Premier avis : note 5
reputationScoreService.updateScoreAfterReview(123L, 5);
// Résultat attendu : average = 5.0, count = 1

// Deuxième avis : note 4
reputationScoreService.updateScoreAfterReview(123L, 4);
// Résultat attendu : average = 4.5, count = 2

// Troisième avis : note 5
reputationScoreService.updateScoreAfterReview(123L, 5);
// Résultat attendu : average = 4.67, count = 3
```

#### 4.3 Vérifier le score calculé
```
GET http://localhost:8080/api/reputation-scores/123
```
✅ Attendu : `averageRating` correct et `reviewCount` mis à jour

---

## ✅ ÉTAPE 5 : Badge et UserBadge (attribution automatique)

### Test de l'attribution automatique

#### 5.1 Créer des badges avec seuils
```
POST http://localhost:8080/api/badges
Content-Type: application/json

{
  "name": "Helper Bronze",
  "description": "5 échanges réussis",
  "threshold": 5
}
```

```
POST http://localhost:8080/api/badges
Content-Type: application/json

{
  "name": "Helper Silver",
  "description": "10 échanges réussis",
  "threshold": 10
}
```

```
POST http://localhost:8080/api/badges
Content-Type: application/json

{
  "name": "Helper Gold",
  "description": "20 échanges réussis",
  "threshold": 20
}
```

#### 5.2 Simuler l'attribution automatique

Quand un utilisateur atteint 10 avis, appeler :
```java
badgeService.checkAndAwardBadges(123L);
```

#### 5.3 Vérifier les badges attribués
```
GET http://localhost:8080/api/user-badges
```
✅ Attendu : UserBadge créés automatiquement pour l'utilisateur 123

---

## 🔄 ÉTAPE 6 : Test du flux complet

### Scénario réel : De l'échange à l'attribution du badge

1. **Un échange est effectué** (simulé)
   
2. **Review créé**
   ```
   POST /api/reviews
   {
     "targetId": "user-123",
     "rating": 5,
     "comment": "Parfait !"
   }
   ```

3. **ReputationScore mis à jour automatiquement**
   - Appeler : `reputationScoreService.updateScoreAfterReview(123L, 5)`
   - Vérifier : `GET /api/reputation-scores/123`

4. **Badge attribué automatiquement si seuil atteint**
   - Appeler : `badgeService.checkAndAwardBadges(123L)`
   - Vérifier : `GET /api/user-badges`

5. **Signalement créé (si problème)**
   ```
   POST /api/reports
   {
     "reporterId": 2,
     "targetId": 123,
     "reason": "Comportement suspect"
   }
   ```

6. **Action de modération prise**
   ```
   POST /api/moderation-actions
   {
     "reportId": 1,
     "adminId": 100,
     "decision": "WARN"
   }
   ```

---

## 📊 Relations entre entités (à vérifier)

```
Review → targetId → (User externe)
   ↓
ReputationScore (calculé automatiquement)
   ↓
UserBadge (attribué automatiquement selon reviewCount)
   ↓
Badge

Report → reporterId, targetId → (User externe)
   ↓
ModerationAction → reportId, adminId
```

---

## 🎯 Checklist de validation

- [ ] Review CRUD fonctionne (5 opérations)
- [ ] `createdAt` s'ajoute automatiquement dans Review
- [ ] Report CRUD fonctionne (5 opérations)
- [ ] ModerationAction lié à Report via `reportId`
- [ ] ReputationScore calcule la moyenne automatiquement
- [ ] Badge créé avec threshold
- [ ] UserBadge attribué automatiquement selon critères
- [ ] Relations entre entités correctes

---

## 🐛 Dépannage

### Erreur : Table doesn't exist
→ Vérifier `spring.jpa.hibernate.ddl-auto=update` dans `application.properties`

### Erreur : Cannot calculate average
→ Vérifier que ReputationScore existe pour l'userId

### Badge non attribué automatiquement
→ Vérifier que `reviewCount >= threshold` et que le badge n'existe pas déjà

---

## 📝 Notes importantes

1. **Review** utilise des **UUID** comme ID
2. **Autres entités** utilisent des **Long** comme ID
3. **Calcul automatique** : À intégrer dans le workflow réel (événements RabbitMQ plus tard)
4. **Attribution automatique** : À déclencher après chaque mise à jour du score

---

**🎉 Une fois tous les tests validés, votre microservice est complet !**
