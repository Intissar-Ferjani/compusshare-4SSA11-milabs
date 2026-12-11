# API Routes - Microservice Réputation & Modération

## Base URL
Toutes les routes sont préfixées avec : `http://localhost:8080/api`

---

## 1. ReputationScore (Scores de réputation)

| Méthode | Endpoint | Description | Corps de la requête |
|---------|----------|-------------|---------------------|
| POST | `/reputation-scores` | Créer un score de réputation | `{"userId": 1, "averageRating": 4.5, "reviewCount": 10}` |
| GET | `/reputation-scores` | Obtenir tous les scores | - |
| GET | `/reputation-scores/{userId}` | Obtenir le score d'un utilisateur | - |
| PUT | `/reputation-scores/{userId}` | Mettre à jour un score | `{"averageRating": 4.7, "reviewCount": 15}` |
| DELETE | `/reputation-scores/{userId}` | Supprimer un score | - |

---

## 2. Badge (Badges disponibles)

| Méthode | Endpoint | Description | Corps de la requête |
|---------|----------|-------------|---------------------|
| POST | `/badges` | Créer un nouveau badge | `{"name": "Helper Gold", "description": "10 échanges", "threshold": 10}` |
| GET | `/badges` | Obtenir tous les badges | - |
| GET | `/badges/{id}` | Obtenir un badge par ID | - |
| GET | `/badges/name/{name}` | Obtenir un badge par nom | - |
| PUT | `/badges/{id}` | Mettre à jour un badge | `{"name": "Helper Gold", "threshold": 15}` |
| DELETE | `/badges/{id}` | Supprimer un badge | - |

---

## 3. UserBadge (Attribution des badges)

| Méthode | Endpoint | Description | Corps de la requête |
|---------|----------|-------------|---------------------|
| POST | `/user-badges` | Attribuer un badge à un utilisateur | `{"userId": 1, "badgeId": 2}` |
| GET | `/user-badges` | Obtenir toutes les attributions | - |
| GET | `/user-badges/{id}` | Obtenir une attribution par ID | - |
| GET | `/user-badges/user/{userId}` | Obtenir tous les badges d'un utilisateur | - |
| GET | `/user-badges/badge/{badgeId}` | Obtenir tous les utilisateurs avec un badge | - |
| PUT | `/user-badges/{id}` | Mettre à jour une attribution | `{"userId": 1, "badgeId": 3}` |
| DELETE | `/user-badges/{id}` | Supprimer une attribution | - |

---

## 4. Report (Signalements)

| Méthode | Endpoint | Description | Corps de la requête |
|---------|----------|-------------|---------------------|
| POST | `/reports` | Créer un signalement | `{"reporterId": 1, "targetType": "USER", "targetId": 5, "reason": "Spam", "status": "OPEN"}` |
| GET | `/reports` | Obtenir tous les signalements | - |
| GET | `/reports/{id}` | Obtenir un signalement par ID | - |
| GET | `/reports/status/{status}` | Obtenir les signalements par statut | - |
| GET | `/reports/reporter/{reporterId}` | Obtenir les signalements d'un rapporteur | - |
| GET | `/reports/target/{targetId}` | Obtenir les signalements d'une cible | - |
| PUT | `/reports/{id}` | Mettre à jour un signalement | `{"status": "RESOLVED"}` |
| DELETE | `/reports/{id}` | Supprimer un signalement | - |

**Valeurs possibles pour status** : `OPEN`, `RESOLVED`, `REJECTED`

---

## 5. ModerationAction (Actions de modération)

| Méthode | Endpoint | Description | Corps de la requête |
|---------|----------|-------------|---------------------|
| POST | `/moderation-actions` | Créer une action de modération | `{"reportId": 1, "adminId": 2, "decision": "WARN", "note": "Premier avertissement"}` |
| GET | `/moderation-actions` | Obtenir toutes les actions | - |
| GET | `/moderation-actions/{id}` | Obtenir une action par ID | - |
| GET | `/moderation-actions/report/{reportId}` | Obtenir l'action pour un signalement | - |
| GET | `/moderation-actions/admin/{adminId}` | Obtenir toutes les actions d'un admin | - |
| PUT | `/moderation-actions/{id}` | Mettre à jour une action | `{"decision": "SUSPEND_USER", "note": "Récidive"}` |
| DELETE | `/moderation-actions/{id}` | Supprimer une action | - |

**Valeurs possibles pour decision** : `DISMISS`, `WARN`, `HIDE_CONTENT`, `SUSPEND_USER`

---

## 6. Review (Avis - déjà existant)

| Méthode | Endpoint | Description | Corps de la requête |
|---------|----------|-------------|---------------------|
| POST | `/reviews` | Créer un avis | Selon l'implémentation existante |
| GET | `/reviews` | Obtenir tous les avis | - |
| GET | `/reviews/{id}` | Obtenir un avis par ID | - |

---

## Codes de réponse HTTP

| Code | Signification |
|------|---------------|
| 200 | OK - Succès |
| 201 | Created - Ressource créée |
| 204 | No Content - Suppression réussie |
| 400 | Bad Request - Données invalides |
| 404 | Not Found - Ressource non trouvée |
| 500 | Internal Server Error - Erreur serveur |

---

## Exemples d'utilisation avec curl

### Créer un badge
```bash
curl -X POST http://localhost:8080/api/badges \
  -H "Content-Type: application/json" \
  -d '{"name":"Helper Gold","description":"10 échanges réussis","threshold":10}'
```

### Créer un signalement
```bash
curl -X POST http://localhost:8080/api/reports \
  -H "Content-Type: application/json" \
  -d '{"reporterId":1,"targetType":"USER","targetId":5,"reason":"Comportement inapproprié","status":"OPEN"}'
```

### Obtenir tous les signalements ouverts
```bash
curl http://localhost:8080/api/reports/status/OPEN
```

### Créer une action de modération
```bash
curl -X POST http://localhost:8080/api/moderation-actions \
  -H "Content-Type: application/json" \
  -d '{"reportId":1,"adminId":2,"decision":"WARN","note":"Premier avertissement"}'
```
