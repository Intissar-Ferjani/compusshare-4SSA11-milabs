# ⚡ Quick Start - Service Moderation

## Communication Synchrone & Asynchrone avec RabbitMQ et OpenFeign

---

## 🎯 En 5 Minutes

### 1️⃣ Prérequis (10 min)
```bash
# Installer dans cet ordre :
1. Java 17
2. Maven
3. MySQL
4. Erlang → https://www.erlang.org/downloads
5. RabbitMQ → https://www.rabbitmq.com/download.html
```

### 2️⃣ Configuration RabbitMQ (5 min)
```cmd
# CMD en Administrateur
rabbitmq-plugins enable rabbitmq_management
rabbitmq-service start
rabbitmqctl status

# Vérifier : http://localhost:15672 (guest/guest)
```

### 3️⃣ Démarrage (2 min)
```powershell
# PowerShell
cd Backend\moderation
.\start-services.ps1
```

### 4️⃣ Test (1 min)
```
http://localhost:8088/api/reports

POST avec body:
{
  "reporterId": 1,
  "targetType": "USER",
  "targetId": 2,
  "reason": "Test"
}
```

---

## 📚 Documentation

| Besoin | Document |
|--------|----------|
| 🏠 Aperçu général | [README.md](./README.md) |
| 📚 Navigation docs | [INDEX_DOCUMENTATION.md](./INDEX_DOCUMENTATION.md) |
| 🏁 Installation complète | [README_COMMUNICATION.md](./README_COMMUNICATION.md) |
| 🔧 Référence technique | [COMMUNICATION_SYNC_ASYNC.md](./COMMUNICATION_SYNC_ASYNC.md) |
| 📊 Diagrammes | [SEQUENCE_DIAGRAMS.md](./SEQUENCE_DIAGRAMS.md) |
| 🎓 Présentation | [PRESENTATION_FINALE.md](./PRESENTATION_FINALE.md) |
| 🧪 Tests | [TEST_COMMUNICATION.http](./TEST_COMMUNICATION.http) |

---

## ✅ Vérifications Rapides

```bash
# RabbitMQ UI
http://localhost:15672  ✓

# Eureka Dashboard
http://localhost:8761  ✓

# Moderation API
http://localhost:8088/swagger-ui.html  ✓

# RabbitMQ Queues (après démarrage)
Queues: 10  ✓
```

---

## 🎯 Ce qui est implémenté

- ✅ 7 événements RabbitMQ consommés
- ✅ 3 événements RabbitMQ produits
- ✅ 2 clients OpenFeign (User, Catalogue)
- ✅ Tolérance aux pannes
- ✅ Documentation complète (100+ pages)
- ✅ 40+ tests HTTP prêts

---

## 🚨 Problème ?

```bash
# RabbitMQ ne démarre pas ?
erl -version  # Vérifier Erlang
rabbitmq-service start

# Service ne se connecte pas ?
# Vérifier http://localhost:8761 (Eureka)

# Plus d'aide :
# Voir README_COMMUNICATION.md → Troubleshooting
```

---

## 🎓 Parcours Recommandés

### Débutant
```
1. README.md (aperçu)
2. start-services.ps1 (démarrer)
3. TEST_COMMUNICATION.http (tester)
```

### Développeur
```
1. COMMUNICATION_SYNC_ASYNC.md (technique)
2. Code source (explorer)
3. SEQUENCE_DIAGRAMS.md (comprendre)
```

### Présentateur
```
1. PRESENTATION_FINALE.md (slides)
2. SEQUENCE_DIAGRAMS.md (visuels)
3. TEST_COMMUNICATION.http (démo)
```

---

**🚀 Bon développement !**

*Pour plus de détails : [INDEX_DOCUMENTATION.md](./INDEX_DOCUMENTATION.md)*
