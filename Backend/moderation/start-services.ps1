# ========================================
# Script PowerShell pour démarrer l'écosystème CampusShare
# Moderation (8088) + Eureka (8761) + Gateway (5000) + User (8081) + Notification (8089)
# ========================================

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "   CAMPUSSHARE - Démarrage des Services" -ForegroundColor Cyan
Write-Host "   Moderation + User + Notification + Gateway" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

function Test-Port {
    param([int]$Port)
    try {
        $client = New-Object System.Net.Sockets.TcpClient
        $async = $client.BeginConnect("127.0.0.1", $Port, $null, $null)
        $wait = $async.AsyncWaitHandle.WaitOne(1000, $false)
        if ($wait -and $client.Connected) {
            $client.EndConnect($async)
            $client.Close()
            return $true
        }
        $client.Close()
        return $false
    } catch {
        return $false
    }
}

function Start-ServiceWindow {
    param(
        [string]$ServiceName,
        [string]$RelativePath,
        [string]$Command,
        [int]$Port,
        [int]$DelaySeconds = 18
    )

    Write-Host "[$ServiceName] Vérification du port $Port..." -ForegroundColor Yellow
    if (Test-Port -Port $Port) {
        Write-Host "[$ServiceName] Déjà démarré sur le port $Port" -ForegroundColor Green
        return
    }

    $servicePath = Join-Path $PSScriptRoot $RelativePath
    if (-not (Test-Path $servicePath)) {
        Write-Host "[$ServiceName] Chemin introuvable: $servicePath" -ForegroundColor Red
        return
    }

    Write-Host "[$ServiceName] Démarrage..." -ForegroundColor Yellow
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$servicePath'; Write-Host '[$ServiceName] Démarrage en cours...' -ForegroundColor Cyan; $Command"

    Write-Host "[$ServiceName] Attente de $DelaySeconds secondes..." -ForegroundColor Yellow
    Start-Sleep -Seconds $DelaySeconds

    if (Test-Port -Port $Port) {
        Write-Host "[$ServiceName] Démarré avec succès sur le port $Port" -ForegroundColor Green
    } else {
        Write-Host "[$ServiceName] Démarre encore... vérifier la fenêtre dédiée" -ForegroundColor Yellow
    }
    Write-Host ""
}

# 1. Vérifier RabbitMQ, MySQL et PostgreSQL
Write-Host "--- Vérification infrastructure ---" -ForegroundColor Cyan
if (Test-Port -Port 5672) {
    Write-Host "[RabbitMQ] OK (5672) | UI: http://localhost:15672 (guest/guest)" -ForegroundColor Green
} else {
    Write-Host "[RabbitMQ] Non détecté sur 5672 ! Démarrez RabbitMQ avant de continuer." -ForegroundColor Red
}
if (Test-Port -Port 3306) {
    Write-Host "[MySQL] OK (3306) - base campusshare_db" -ForegroundColor Green
} else {
    Write-Host "[MySQL] Non détecté sur 3306" -ForegroundColor Yellow
}
if (Test-Port -Port 5432) {
    Write-Host "[PostgreSQL] OK (5432) - base campusshare_user_db" -ForegroundColor Green
} else {
    Write-Host "[PostgreSQL] Non détecté sur 5432" -ForegroundColor Yellow
}
Write-Host ""

# 2. Démarrer Eureka (8761)
Start-ServiceWindow -ServiceName "Eureka" -RelativePath "..\eureka" -Command ".\mvnw.cmd spring-boot:run" -Port 8761 -DelaySeconds 20

$mvnwModeration = Join-Path $PSScriptRoot "mvnw.cmd"

# 3. Démarrer User Service (8081)
Start-ServiceWindow -ServiceName "UserService" -RelativePath "..\user-service" -Command "& '$mvnwModeration' -f pom.xml spring-boot:run" -Port 8081 -DelaySeconds 18

# 4. Démarrer Notification Service (8089)
Start-ServiceWindow -ServiceName "NotificationService" -RelativePath "..\notification-service" -Command "& '$mvnwModeration' -f pom.xml spring-boot:run" -Port 8089 -DelaySeconds 15

# 5. Démarrer Moderation Service (8088)
Start-ServiceWindow -ServiceName "Moderation" -RelativePath "." -Command ".\mvnw.cmd spring-boot:run" -Port 8088 -DelaySeconds 18

# 6. Démarrer API Gateway (5000)
Start-ServiceWindow -ServiceName "Gateway" -RelativePath "..\Gateway" -Command ".\mvnw.cmd spring-boot:run" -Port 5000 -DelaySeconds 15

Write-Host "================================================" -ForegroundColor Green
Write-Host "   RÉCAPITULATIF DES PORTS" -ForegroundColor Green
Write-Host "================================================" -ForegroundColor Green
Write-Host "  Eureka       : http://localhost:8761"
Write-Host "  Gateway      : http://localhost:5000/swagger-ui.html"
Write-Host "  Moderation   : http://localhost:8088"
Write-Host "  User         : http://localhost:8081"
Write-Host "  Notification : http://localhost:8089"
Write-Host "  RabbitMQ UI  : http://localhost:15672 (guest/guest)"
