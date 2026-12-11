# ========================================
# Script PowerShell pour démarrer l'écosystème CampusShare
# Service Moderation - Communication Sync/Async
# ========================================

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "   CAMPUSSHARE - Démarrage des Services" -ForegroundColor Cyan
Write-Host "   Service Moderation avec RabbitMQ + OpenFeign" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Fonction pour vérifier si un port est utilisé
function Test-Port {
    param([int]$Port)
    $connection = Test-NetConnection -ComputerName localhost -Port $Port -WarningAction SilentlyContinue
    return $connection.TcpTestSucceeded
}

# Fonction pour démarrer un service Spring Boot
function Start-SpringService {
    param(
        [string]$ServiceName,
        [string]$Path,
        [int]$Port,
        [int]$DelaySeconds = 20
    )
    
    Write-Host "[$ServiceName] Vérification du port $Port..." -ForegroundColor Yellow
    
    if (Test-Port -Port $Port) {
        Write-Host "[$ServiceName] ✅ Déjà démarré sur le port $Port" -ForegroundColor Green
        return
    }
    
    Write-Host "[$ServiceName] 🚀 Démarrage..." -ForegroundColor Yellow
    
    $servicePath = Join-Path $PSScriptRoot $Path
    
    if (-not (Test-Path $servicePath)) {
        Write-Host "[$ServiceName] ❌ Chemin non trouvé: $servicePath" -ForegroundColor Red
        return
    }
    
    # Démarrer dans une nouvelle fenêtre PowerShell
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$servicePath'; Write-Host '[$ServiceName] Démarrage en cours...' -ForegroundColor Cyan; .\mvnw.cmd spring-boot:run"
    
    Write-Host "[$ServiceName] ⏳ Attente de $DelaySeconds secondes..." -ForegroundColor Yellow
    Start-Sleep -Seconds $DelaySeconds
    
    if (Test-Port -Port $Port) {
        Write-Host "[$ServiceName] ✅ Démarré avec succès sur le port $Port" -ForegroundColor Green
    } else {
        Write-Host "[$ServiceName] ⚠️  Le service démarre encore... Vérifier la fenêtre" -ForegroundColor Yellow
    }
    
    Write-Host ""
}

# ========================================
# Étape 1 : Vérifier RabbitMQ
# ========================================
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "Étape 1/6 : Vérification de RabbitMQ" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan

if (Test-Port -Port 5672) {
    Write-Host "[RabbitMQ] ✅ RabbitMQ est démarré (port 5672)" -ForegroundColor Green
} else {
    Write-Host "[RabbitMQ] ❌ RabbitMQ n'est pas démarré !" -ForegroundColor Red
    Write-Host "[RabbitMQ] 📋 Pour démarrer RabbitMQ :" -ForegroundColor Yellow
    Write-Host "    1. Ouvrir CMD en administrateur" -ForegroundColor White
    Write-Host "    2. Exécuter: rabbitmq-service start" -ForegroundColor White
    Write-Host ""
    
    $response = Read-Host "Voulez-vous continuer quand même ? (o/n)"
    if ($response -ne "o") {
        Write-Host "Arrêt du script." -ForegroundColor Red
        exit
    }
}

if (Test-Port -Port 15672) {
    Write-Host "[RabbitMQ] ✅ Interface web accessible : http://localhost:15672" -ForegroundColor Green
    Write-Host "[RabbitMQ]    Identifiants : guest / guest" -ForegroundColor White
} else {
    Write-Host "[RabbitMQ] ⚠️  Interface web non accessible (port 15672)" -ForegroundColor Yellow
}

Write-Host ""
Start-Sleep -Seconds 3

# ========================================
# Étape 2 : Vérifier MySQL
# ========================================
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "Étape 2/6 : Vérification de MySQL" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan

if (Test-Port -Port 3306) {
    Write-Host "[MySQL] ✅ MySQL est démarré (port 3306)" -ForegroundColor Green
} else {
    Write-Host "[MySQL] ⚠️  MySQL ne semble pas démarré (port 3306)" -ForegroundColor Yellow
    Write-Host "[MySQL] 📋 Assurez-vous que MySQL est démarré et que la DB campusshare_db existe" -ForegroundColor Yellow
}

Write-Host ""
Start-Sleep -Seconds 2

# ========================================
# Étape 3 : Démarrer Eureka Server
# ========================================
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "Étape 3/6 : Démarrage d'Eureka Server" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan

Start-SpringService -ServiceName "Eureka" -Path "..\eureka" -Port 8761 -DelaySeconds 25

# ========================================
# Étape 4 : Démarrer Moderation Service
# ========================================
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "Étape 4/6 : Démarrage de Moderation Service" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan

Start-SpringService -ServiceName "Moderation" -Path "." -Port 8088 -DelaySeconds 20

# ========================================
# Étape 5 : Démarrer User Service (optionnel)
# ========================================
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "Étape 5/6 : Démarrage de User Service (optionnel)" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan

$startUser = Read-Host "Démarrer User Service ? (o/n)"
if ($startUser -eq "o") {
    Start-SpringService -ServiceName "User" -Path "..\user-service" -Port 8081 -DelaySeconds 20
} else {
    Write-Host "[User] ⏭️  Ignoré" -ForegroundColor Gray
}

Write-Host ""

# ========================================
# Étape 6 : Démarrer Catalogue Service (optionnel)
# ========================================
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "Étape 6/6 : Démarrage de Catalogue Service (optionnel)" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan

$startCatalogue = Read-Host "Démarrer Catalogue Service ? (o/n)"
if ($startCatalogue -eq "o") {
    Start-SpringService -ServiceName "Catalogue" -Path "..\catalogue" -Port 8082 -DelaySeconds 20
} else {
    Write-Host "[Catalogue] ⏭️  Ignoré" -ForegroundColor Gray
}

Write-Host ""

# ========================================
# Résumé Final
# ========================================
Write-Host "================================================" -ForegroundColor Green
Write-Host "   ✅ DÉMARRAGE TERMINÉ" -ForegroundColor Green
Write-Host "================================================" -ForegroundColor Green
Write-Host ""

Write-Host "📋 Services démarrés :" -ForegroundColor Cyan
Write-Host ""

if (Test-Port -Port 5672) {
    Write-Host "  ✅ RabbitMQ       : http://localhost:15672 (guest/guest)" -ForegroundColor Green
} else {
    Write-Host "  ❌ RabbitMQ       : NON DÉMARRÉ" -ForegroundColor Red
}

if (Test-Port -Port 8761) {
    Write-Host "  ✅ Eureka         : http://localhost:8761" -ForegroundColor Green
} else {
    Write-Host "  ⚠️  Eureka         : EN COURS DE DÉMARRAGE..." -ForegroundColor Yellow
}

if (Test-Port -Port 8088) {
    Write-Host "  ✅ Moderation     : http://localhost:8088" -ForegroundColor Green
    Write-Host "                     http://localhost:8088/swagger-ui.html" -ForegroundColor Gray
} else {
    Write-Host "  ⚠️  Moderation     : EN COURS DE DÉMARRAGE..." -ForegroundColor Yellow
}

if (Test-Port -Port 8081) {
    Write-Host "  ✅ User           : http://localhost:8081" -ForegroundColor Green
} else {
    Write-Host "  ⏭️  User           : NON DÉMARRÉ" -ForegroundColor Gray
}

if (Test-Port -Port 8082) {
    Write-Host "  ✅ Catalogue      : http://localhost:8082" -ForegroundColor Green
} else {
    Write-Host "  ⏭️  Catalogue      : NON DÉMARRÉ" -ForegroundColor Gray
}

Write-Host ""
Write-Host "📋 Prochaines étapes :" -ForegroundColor Cyan
Write-Host ""
Write-Host "  1. Vérifier Eureka : http://localhost:8761" -ForegroundColor White
Write-Host "     → Tous les services doivent être enregistrés" -ForegroundColor Gray
Write-Host ""
Write-Host "  2. Vérifier RabbitMQ : http://localhost:15672" -ForegroundColor White
Write-Host "     → Queues and Streams → voir les 10 queues" -ForegroundColor Gray
Write-Host ""
Write-Host "  3. Tester les endpoints : Ouvrir TEST_COMMUNICATION.http" -ForegroundColor White
Write-Host "     → Tester les scénarios synchrones et asynchrones" -ForegroundColor Gray
Write-Host ""
Write-Host "  4. Observer les logs dans les fenêtres PowerShell ouvertes" -ForegroundColor White
Write-Host "     → Chercher les événements RabbitMQ (📩 EVENT REÇU)" -ForegroundColor Gray
Write-Host ""

Write-Host "================================================" -ForegroundColor Green
Write-Host "   Bon test ! 🚀" -ForegroundColor Green
Write-Host "================================================" -ForegroundColor Green
Write-Host ""

# Garder la fenêtre ouverte
Read-Host "Appuyez sur Entrée pour fermer cette fenêtre..."
