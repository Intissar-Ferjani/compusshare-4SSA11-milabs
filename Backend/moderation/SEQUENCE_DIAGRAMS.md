# Diagrammes de Séquence - Communications Synchrones et Asynchrones

## Service Moderation - CampusShare

---

## 📋 Scénarios Documentés

1. [Création d'un Utilisateur (UserRegistered)](#1-création-dun-utilisateur)
2. [Création d'un Signalement (Report)](#2-création-dun-signalement)
3. [Attribution d'un Badge](#3-attribution-dun-badge)
4. [Échange Confirmé](#4-échange-confirmé)
5. [Tolérance aux Pannes](#5-tolérance-aux-pannes)

---

## 1. Création d'un Utilisateur

### Flux : UserRegistered Event (Asynchrone)

```
Client              User Service         RabbitMQ         Moderation         Database
  |                      |                   |                 |                 |
  |--POST /register----->|                   |                 |                 |
  |                      |                   |                 |                 |
  |                      |--save user------->|                 |                 |
  |                      |                   |                 |                 |
  |                      |<--user saved------|                 |                 |
  |                      |                   |                 |                 |
  |                      |--publish--------->|                 |                 |
  |                      |  UserRegistered   |                 |                 |
  |                      |     Event         |                 |                 |
  |<--201 Created--------|                   |                 |                 |
  |                      |                   |                 |                 |
  |                      |                   |--consume------->|                 |
  |                      |                   |  UserRegistered |                 |
  |                      |                   |                 |                 |
  |                      |                   |                 |--create-------->|
  |                      |                   |                 | ReputationScore |
  |                      |                   |                 |                 |
  |                      |                   |                 |<--saved---------|
  |                      |                   |                 |                 |
  |                      |                   |<--ACK-----------|                 |
  |                      |                   |                 |                 |

Log dans Moderation:
===========================
 📩 EVENT REÇU: UserRegistered
===========================
UserId: 1
Email: test@test.com
Username: testuser
✅ ReputationScore créé pour userId=1
===========================
```

---

## 2. Création d'un Signalement

### Flux : Report Creation avec Vérifications Synchrones + Event Asynchrone

```
Client         Moderation        Eureka      User Service    Catalogue     RabbitMQ    Notification
  |                |                 |             |               |            |            |
  |--POST--------->|                 |             |               |            |            |
  | /api/reports   |                 |             |               |            |            |
  |                |                 |             |               |            |            |
  |                |--GET user svc-->|             |               |            |            |
  |                |   address       |             |               |            |            |
  |                |<--address-------|             |               |            |            |
  |                |                 |             |               |            |            |
  |                |--GET /users/1---------------->|               |            |            |
  |                |   (Feign)                     |               |            |            |
  |                |                               |               |            |            |
  |                |<--UserDTO (200 OK)------------|               |            |            |
  |                |                               |               |            |            |
  |                |--GET catalogue svc address--->|               |            |            |
  |                |                 |             |               |            |            |
  |                |<--address-------|             |               |            |            |
  |                |                 |             |               |            |            |
  |                |--GET /listings/1------------------------------>|            |            |
  |                |   (Feign)                                     |            |            |
  |                |                                               |            |            |
  |                |<--ListingDTO (200 OK)-------------------------|            |            |
  |                |                                               |            |            |
  |                |--save report to DB                            |            |            |
  |                |                                               |            |            |
  |                |--publish ReportSubmitted Event--------------->|            |            |
  |                |                                               |            |            |
  |<--201 Created--|                                               |            |            |
  |   Report       |                                               |            |            |
  |                |                                               |            |            |
  |                |                                               |--consume-->|            |
  |                |                                               | ReportSub. |            |
  |                |                                               |            |            |
  |                |                                               |            |--notify--->|
  |                |                                               |            |   admin    |
  |                |                                               |<--ACK------|            |

Logs dans Moderation:
✅ Reporter vérifié: userId=1
✅ Listing vérifié: listingId=1
✅ Event publié : ReportSubmitted pour reportId=1, targetType=LISTING, targetId=1
```

### Cas d'erreur : Reporter inexistant (404)

```
Client         Moderation        User Service    
  |                |                   |
  |--POST--------->|                   |
  | /api/reports   |                   |
  | reporterId=999 |                   |
  |                |                   |
  |                |--GET /users/999-->|
  |                |   (Feign)         |
  |                |                   |
  |                |<--404 Not Found---|
  |                |                   |
  |                |--throw Exception  |
  |                |                   |
  |<--400 Bad------|                   |
  |   Request      |                   |
  |   "Reporter    |                   |
  |   non trouvé"  |                   |

Log dans Moderation:
❌ Reporter non trouvé: userId=999
```

---

## 3. Attribution d'un Badge

### Flux : Review → Update Score → Check Badge → Publish Event

```
Client         ReviewController    ReviewService   ReputationService   BadgeService   RabbitMQ   Notification
  |                  |                  |                  |                |             |            |
  |--POST---------->|                  |                  |                |             |            |
  | /api/reviews     |                  |                  |                |             |            |
  |                  |                  |                  |                |             |            |
  |                  |--createReview-->|                  |                |             |            |
  |                  |                  |                  |                |             |            |
  |                  |                  |--save review---->|                |             |            |
  |                  |                  |                  |                |             |            |
  |                  |                  |--updateScore---->|                |             |            |
  |                  |                  |                  |                |             |            |
  |                  |                  |                  |--calculate--->|             |            |
  |                  |                  |                  |  new average   |             |            |
  |                  |                  |                  |  reviewCount++ |             |            |
  |                  |                  |                  |                |             |            |
  |                  |                  |                  |<--saved--------|             |            |
  |                  |                  |                  |                |             |            |
  |                  |                  |                  |--checkBadges-->|             |            |
  |                  |                  |                  |   (userId)     |             |            |
  |                  |                  |                  |                |             |            |
  |                  |                  |                  |                |--get user-->|             |
  |                  |                  |                  |                |  score      |             |
  |                  |                  |                  |                |             |             |
  |                  |                  |                  |                |--get all--->|             |
  |                  |                  |                  |                |  badges     |             |
  |                  |                  |                  |                |             |             |
  |                  |                  |                  |                |--check----->|             |
  |                  |                  |                  |                | threshold   |             |
  |                  |                  |                  |                |             |             |
  |                  |                  |                  |                |--award----->|             |
  |                  |                  |                  |                | UserBadge   |             |
  |                  |                  |                  |                |             |             |
  |                  |                  |                  |                |--publish--->|             |
  |                  |                  |                  |                | BadgeAwarded|             |
  |                  |                  |                  |                |   Event     |             |
  |                  |                  |                  |                |             |             |
  |<--201 Created---|                  |                  |                |             |             |
  |   Review         |                  |                  |                |             |             |
  |                  |                  |                  |                |             |--consume-->|
  |                  |                  |                  |                |             |            |
  |                  |                  |                  |                |             |            |--notify-->
  |                  |                  |                  |                |             |<--ACK------|  user
  |                  |                  |                  |                |             |            |

Logs dans Moderation:
✅ ReputationScore mis à jour pour userId=2: averageRating=4.5, reviewCount=10
✅ Badge attribué: Expert (threshold=10) pour userId=2
✅ Event publié : BadgeAwarded pour userId=2, badge=Expert
```

---

## 4. Échange Confirmé

### Flux : ExchangeConfirmed Event

```
Exchange Service    RabbitMQ         Moderation          Credits Service
     |                 |                  |                      |
     |--confirm------->|                  |                      |
     |  exchange       |                  |                      |
     |                 |                  |                      |
     |--publish------->|                  |                      |
     | ExchangeConfirm |                  |                      |
     |   Event         |                  |                      |
     |                 |                  |                      |
     |                 |--consume-------->|                      |
     |                 | ExchangeConfirm  |                      |
     |                 |                  |                      |
     |                 |                  |--transfer credits--->|
     |                 |                  |  (future impl.)      |
     |                 |                  |                      |
     |                 |                  |--open reviews------->|
     |                 |                  |  (future impl.)      |
     |                 |                  |                      |
     |                 |<--ACK------------|                      |

Log dans Moderation:
===========================
 📩 EVENT REÇU: ExchangeConfirmed
===========================
ExchangeId: 5
BorrowerId: 1
LenderId: 2
CreditAmount: 50
Action: Transfert de crédits et ouverture des reviews
✅ Échange confirmé traité pour exchangeId=5
===========================
```

---

## 5. Tolérance aux Pannes

### Scénario 1 : Service Consumer Down puis Restart

```
User Service      RabbitMQ         Moderation (DOWN)    Moderation (RESTARTED)
     |               |                     X                       |
     |--publish----->|                     X                       |
     | UserRegistered|                     X                       |
     |   Event       |                     X                       |
     |               |                     X                       |
     |               |  [Message persiste] X                       |
     |               |  Ready = 1          X                       |
     |               |                     X                       |
     |               |                     X                       |
     |               |                     X                       |
     |               |                     X                       |
     t=0             t=1                 t=2                     t=10
     |               |                     X                       |
     |               |                     X                       |--startup--->
     |               |                     X                       |
     |               |                     X                       |<-connect----
     |               |                     X                       |  RabbitMQ
     |               |                     X                       |
     |               |--consume-------------------------consommé-->|
     |               |  (message en attente)                       |
     |               |                                             |
     |               |                                             |--create---->
     |               |                                             | Reputation  |
     |               |<--ACK---------------------------------------|             |

RabbitMQ UI (pendant que service est down):
Queue: userRegisteredQueue
  Ready: 1
  Unacked: 0
  Total: 1

Après redémarrage:
Queue: userRegisteredQueue
  Ready: 0
  Unacked: 0
  Total: 1 (message consommé)
```

### Scénario 2 : Service Feign Down (Tolérance)

```
Client         Moderation        User Service (DOWN)    RabbitMQ
  |                |                      X                 |
  |--POST--------->|                      X                 |
  | /api/reports   |                      X                 |
  |                |                      X                 |
  |                |--GET /users/1------->X                 |
  |                |   (Feign timeout)    X                 |
  |                |                      X                 |
  |                |<--timeout Exception--X                 |
  |                |                      X                 |
  |                |--log warning         X                 |
  |                |  "service User       X                 |
  |                |   indisponible"      X                 |
  |                |                      X                 |
  |                |--continue processing X                 |
  |                |                      X                 |
  |                |--save report---------X---------------->|
  |                |                      X                 |
  |                |--publish event-------X---------------->|
  |                |                      X                 |
  |<--201 Created--|                      X                 |
  |   Report       |                      X                 |

Log dans Moderation:
⚠️ Impossible de vérifier le reporter (service User indisponible): Connection timeout
✅ Report créé malgré l'indisponibilité du service User
✅ Event publié : ReportSubmitted pour reportId=1
```

---

## 6. Vue d'Ensemble : Communication Mixte

### Création de Report (Sync + Async)

```
                              ┌──────────────┐
                              │   CLIENT     │
                              └──────┬───────┘
                                     │
                              POST   │  /api/reports
                                     ▼
                              ┌──────────────────────┐
                              │    MODERATION        │
                              │    Service           │
                              └──────────────────────┘
                                     │
                    ┌────────────────┼────────────────┐
                    │                │                │
            SYNCHRONE (Feign)        │        ASYNCHRONE (RabbitMQ)
                    │                │                │
                    ▼                ▼                ▼
         ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
         │ USER SERVICE │  │  CATALOGUE   │  │   RABBITMQ   │
         │  Verify 404  │  │  Verify 404  │  │   Publish    │
         └──────────────┘  └──────────────┘  │ReportSubmitted
                                              └──────┬───────┘
                                                     │
                                                     │ Consomme
                                                     ▼
                                              ┌──────────────┐
                                              │ NOTIFICATION │
                                              │   Service    │
                                              └──────────────┘

Timing:
- Vérifications Feign : 50-200ms (synchrone, bloquant)
- Sauvegarde DB : 10-50ms
- Publication RabbitMQ : 5-10ms (asynchrone, non-bloquant)
- Consommation : indéterminée (dépend de la disponibilité du consumer)

Total réponse client : ~100-300ms (n'attend pas la consommation)
```

---

## 📊 Comparaison Synchrone vs Asynchrone

| Critère | Synchrone (Feign) | Asynchrone (RabbitMQ) |
|---------|-------------------|----------------------|
| **Délai de réponse** | Immédiat (50-200ms) | Différé (indéterminé) |
| **Couplage** | Fort (dépend du service cible) | Faible (via broker) |
| **Tolérance aux pannes** | Service doit être UP | Message persiste si consumer DOWN |
| **Cohérence** | Forte (validation immédiate) | Éventuelle (traitement asynchrone) |
| **Use case** | Validation, lecture | Notification, événements |
| **Exemple dans Moderation** | Vérifier user/listing existe | Publier BadgeAwarded |

---

## 🎯 Patterns Utilisés

### 1. Event-Driven Architecture (EDA)
- Les services communiquent via des événements
- Découplage total entre producteur et consommateur
- Exemple : UserRegistered → Moderation crée ReputationScore

### 2. Service Discovery Pattern
- Eureka pour trouver dynamiquement les services
- Feign utilise Eureka pour résoudre `user-service` → `http://localhost:8081`

### 3. Circuit Breaker (implicite dans Feign)
- Timeout configuré (5000ms)
- Gestion des exceptions avec try-catch
- Continue le traitement même si service down

### 4. Saga Pattern (partiel)
- ExchangeConfirmed déclenche plusieurs actions
- Transfert de crédits + Ouverture de reviews
- Compensation possible avec ExchangeCancelled

### 5. CQRS (partiel)
- Commands : createReport (write)
- Queries : getUserById via Feign (read)

---

## 📝 Notes Importantes

### Garanties de Livraison

**RabbitMQ** :
- **At-least-once** : Le message est garanti d'être délivré au moins une fois
- Durable queues : Les queues survivent au redémarrage
- Persistent messages : Les messages persistent sur disque
- ACK manual : Le message n'est supprimé qu'après traitement réussi

**Feign (Synchrone)** :
- Pas de garantie : Si échec, le client doit retry
- Timeout : 5000ms par défaut
- Pas de persistence : L'appel est perdu si échec

### Idempotence

**Important** : Les consumers RabbitMQ doivent être idempotents !

Exemple :
```java
@RabbitListener(queues = "userRegisteredQueue")
public void handleUserRegistered(UserRegisteredEvent event) {
    // Vérifier si le ReputationScore existe déjà
    Optional<ReputationScore> existing = 
        reputationScoreService.getByUserId(event.getUserId());
    
    if (existing.isPresent()) {
        log.warn("ReputationScore existe déjà pour userId={}", event.getUserId());
        return; // Idempotence : ne pas recréer
    }
    
    // Créer seulement si inexistant
    ReputationScore score = new ReputationScore();
    score.setUserId(event.getUserId());
    reputationScoreService.createReputationScore(score);
}
```

---

## 🔚 Conclusion

Ces diagrammes montrent :
- ✅ La combinaison de communication synchrone et asynchrone
- ✅ La tolérance aux pannes grâce à RabbitMQ
- ✅ La validation immédiate avec OpenFeign
- ✅ Le découplage des services avec les événements
- ✅ Les patterns d'architecture microservices

**Le service Moderation est maintenant prêt pour une communication robuste et évolutive ! 🚀**
