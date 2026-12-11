# 🏆 Microservice Réputation & Modération - CampusShare+

## 📖 Description

Ce microservice gère la réputation des utilisateurs et la modération de la plateforme CampusShare+. Il fait partie d'une architecture microservices complète pour une plateforme d'échange entre étudiants.

**Slogan du projet** : « Ce que tu sais, ce que tu as, partage-le ! »

---

## 🎯 Fonctionnalités principales

### 1. 🌟 Gestion de la réputation
- Calcul et stockage des scores de réputation des utilisateurs
- Attribution automatique de badges selon les seuils définis
- Suivi des performances et de la fiabilité des utilisateurs

### 2. 🎖️ Système de badges
- Création et gestion des badges disponibles
- Attribution des badges aux utilisateurs méritants
- Consultation des badges par utilisateur ou par type

### 3. 🚨 Gestion des signalements
- Réception et traitement des signalements d'abus
- Classification par type (utilisateur, contenu, etc.)
- Suivi du statut (ouvert, résolu, rejeté)

### 4. 👮 Modération
- Actions administratives sur les signalements
- Décisions de modération (avertissement, masquage, suspension)
- Traçabilité des actions des modérateurs

### 5. ⭐ Gestion des avis
- Évaluation des échanges par les utilisateurs
- Notation de 1 à 5 étoiles
- Commentaires sur les transactions

---

## 🏗️ Architecture

### Technologies utilisées
- **Framework** : Spring Boot 4.2.0
- **Base de données** : MySQL
- **ORM** : Spring Data JPA / Hibernate
- **Build** : Maven
- **Langage** : Java 17

### Entités

```
ReputationScore → Score de réputation d'un utilisateur
Badge → Définition des badges disponibles
UserBadge → Attribution des badges aux utilisateurs
Report → Signalements d'abus
ModerationAction → Actions de modération
Review → Avis sur les échanges (existant)
```

### Enums
- **ReportStatus** : OPEN, RESOLVED, REJECTED
- **Decision** : DISMISS, WARN, HIDE_CONTENT, SUSPEND_USER

---

## 🚀 Installation et configuration

### Prérequis
- Java 17 ou supérieur
- MySQL 8.0 ou supérieur
- Maven 3.6+ (ou utiliser le wrapper fourni)

### Étape 1 : Créer la base de données

```sql
CREATE DATABASE IF NOT EXISTS campusshare_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### Étape 2 : Configurer la connexion

Le fichier `src/main/resources/application.properties` contient :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/campusshare_db
spring.datasource.username=root
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

**Modifier le mot de passe** si nécessaire.

### Étape 3 : Lancer l'application

Avec Maven :
```bash
mvn spring-boot:run
```

Ou avec le wrapper Maven :
```bash
./mvnw spring-boot:run      # Linux/Mac
mvnw.cmd spring-boot:run    # Windows
```

### Étape 4 : Vérifier le démarrage

L'application démarre sur le port **8080** (par défaut).

Vérifiez avec :
```bash
curl http://localhost:8080/api/badges
```

---

## 📡 API Endpoints

### Base URL
```
http://localhost:8080/api
```

### Résumé des endpoints

| Ressource | Endpoints principaux |
|-----------|----------------------|
| **Badges** | GET/POST/PUT/DELETE `/badges` |
| **Scores de réputation** | GET/POST/PUT/DELETE `/reputation-scores` |
| **Attribution de badges** | GET/POST/PUT/DELETE `/user-badges` |
| **Signalements** | GET/POST/PUT/DELETE `/reports` |
| **Actions de modération** | GET/POST/PUT/DELETE `/moderation-actions` |
| **Avis** | GET/POST `/reviews` |

📄 **Documentation complète** : Consultez `API_ROUTES_REPUTATION.md`

---

## 🧪 Tests

### Avec IntelliJ IDEA ou VS Code

Ouvrez le fichier `TEST_ENDPOINTS.http` et exécutez les requêtes directement depuis l'IDE.

### Avec Postman

Importez les endpoints depuis `API_ROUTES_REPUTATION.md`.

### Avec curl

```bash
# Créer un badge
curl -X POST http://localhost:8080/api/badges \
  -H "Content-Type: application/json" \
  -d '{"name":"Helper Gold","description":"10 échanges réussis","threshold":10}'

# Obtenir tous les badges
curl http://localhost:8080/api/badges

# Créer un signalement
curl -X POST http://localhost:8080/api/reports \
  -H "Content-Type: application/json" \
  -d '{"reporterId":1,"targetType":"USER","targetId":5,"reason":"Spam","status":"OPEN"}'
```

---

## 📊 Modèle de données

### Relations principales

```
User (User/Auth) ←─── ReputationScore (1:1)
                 ↑
                 │
                 └─── UserBadge (1:N) ──→ Badge (N:1)
                 ↑
                 │
Review (N:1) ────┘

Report (1:1) ──→ ModerationAction
```

### Tables créées automatiquement

Au premier démarrage, Hibernate crée automatiquement :
- `reputation_scores`
- `badges`
- `user_badges`
- `reports`
- `moderation_actions`
- `reviews` (si elle n'existe pas déjà)

---

## 🔄 Intégration avec les autres microservices

### Services appelés (synchrone)
- **User/Auth** : Vérification de l'existence des utilisateurs
- Pas d'appels synchrones pour le moment

### Événements publiés (asynchrone - à implémenter)
- `ReviewCreated` : Quand un avis est créé
- `BadgeAwarded` : Quand un badge est attribué
- `UserSuspended` : Quand un utilisateur est suspendu

### Événements écoutés (asynchrone - à implémenter)
- `ExchangeConfirmed` : Pour créer automatiquement la possibilité d'avis
- `ExchangeCancelled` : Pour mettre à jour les statistiques

---

## 📁 Structure du projet

```
CampusShare/
├── src/main/java/org/example/campusshare/
│   ├── CampusShareApplication.java
│   ├── controller/
│   │   ├── BadgeController.java
│   │   ├── ModerationActionController.java
│   │   ├── ReportController.java
│   │   ├── ReputationScoreController.java
│   │   ├── ReviewController.java (existant)
│   │   └── UserBadgeController.java
│   ├── entity/
│   │   ├── Badge.java
│   │   ├── ModerationAction.java
│   │   ├── Report.java
│   │   ├── ReputationScore.java
│   │   ├── Review.java (existant)
│   │   └── UserBadge.java
│   ├── enums/
│   │   ├── Decision.java
│   │   └── ReportStatus.java
│   ├── repository/
│   │   ├── BadgeRepository.java
│   │   ├── ModerationActionRepository.java
│   │   ├── ReportRepository.java
│   │   ├── ReputationScoreRepository.java
│   │   ├── ReviewRepository.java (existant)
│   │   └── UserBadgeRepository.java
│   └── service/
│       ├── BadgeService.java
│       ├── ModerationActionService.java
│       ├── ReportService.java
│       ├── ReputationScoreService.java
│       ├── ReviewService.java (existant)
│       └── UserBadgeService.java
├── src/main/resources/
│   └── application.properties
├── API_ROUTES_REPUTATION.md
├── REPUTATION_MODERATION_IMPLEMENTATION.md
├── TEST_ENDPOINTS.http
├── README_REPUTATION.md
└── pom.xml
```

---

## 🔐 Sécurité (à implémenter)

### Points à ajouter
1. **JWT Authentication** : Protéger tous les endpoints
2. **Autorisation** : Rôles USER et ADMIN
3. **Validation** : Ajouter `@Valid` sur les entités
4. **Rate limiting** : Limiter les signalements par utilisateur

### Exemple de configuration sécurisée

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    // Configuration JWT à ajouter
}
```

---

## 🐛 Dépannage

### L'application ne démarre pas

1. Vérifiez que MySQL est démarré
2. Vérifiez la connexion dans `application.properties`
3. Vérifiez que le port 8080 n'est pas utilisé

### Erreur de compilation

```bash
# Nettoyer et recompiler
mvn clean compile
```

### Tables non créées

Vérifiez dans `application.properties` :
```properties
spring.jpa.hibernate.ddl-auto=update
```

---

## 📈 Améliorations futures

### Court terme
- [ ] Ajouter la validation des entités (`@NotNull`, `@Size`, etc.)
- [ ] Implémenter la gestion des erreurs avec `@ControllerAdvice`
- [ ] Créer des DTOs pour séparer présentation et données
- [ ] Ajouter Swagger/OpenAPI pour la documentation

### Moyen terme
- [ ] Intégration JWT pour la sécurité
- [ ] Communication RabbitMQ avec les autres services
- [ ] Tests unitaires et d'intégration
- [ ] Pagination des résultats

### Long terme
- [ ] Calcul automatique des scores de réputation
- [ ] Attribution automatique des badges
- [ ] Dashboard de modération
- [ ] Statistiques et analytics

---

## 👥 Équipe

**Projet** : CampusShare+  
**Microservice** : Réputation & Modération  
**Votre nom** : [À compléter]  
**Cours** : AWD (Architecture Web Distribuée)  
**Année** : 2024-2025

---

## 📚 Documentation

- [Architecture globale](CampusShare-dossier-complet.docx)
- [API Routes](API_ROUTES_REPUTATION.md)
- [Guide d'implémentation](REPUTATION_MODERATION_IMPLEMENTATION.md)
- [Tests](TEST_ENDPOINTS.http)

---

## 📞 Support

Pour toute question sur le microservice :
1. Consultez la documentation dans `/Documentation`
2. Vérifiez les logs de l'application
3. Contactez l'équipe du projet

---

## 📄 Licence

Projet académique - CampusShare+ © 2024-2025

---

**🎓 Bon courage avec votre projet !**
