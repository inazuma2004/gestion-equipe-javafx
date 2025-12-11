# Script pour activer TCP/IP sur SQL Server
# Exécuter en tant qu'ADMINISTRATEUR

Write-Host "========================================" -ForegroundColor Green
Write-Host "Configuration SQL Server - Activation TCP/IP" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

# Vérifier si le script s'exécute en tant qu'administrateur
$isAdmin = ([Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole] "Administrator")
if (-not $isAdmin) {
    Write-Host "ERREUR: Ce script doit s'exécuter en tant qu'administrateur!" -ForegroundColor Red
    Write-Host "Faites un clic-droit sur PowerShell et sélectionnez 'Exécuter en tant qu'administrateur'" -ForegroundColor Yellow
    exit
}

Write-Host "✓ Exécution en tant qu'administrateur confirmée" -ForegroundColor Green
Write-Host ""

# Étape 1: Arrêter le service SQL Server si en cours d'exécution
Write-Host "Étape 1: Arrêt du service SQL Server..." -ForegroundColor Cyan
try {
    $service = Get-Service -Name "MSSQLSERVER" -ErrorAction SilentlyContinue
    if ($service) {
        if ($service.Status -eq "Running") {
            Stop-Service -Name "MSSQLSERVER" -Force
            Write-Host "✓ Service MSSQLSERVER arrêté" -ForegroundColor Green
        } else {
            Write-Host "✓ Service MSSQLSERVER déjà arrêté" -ForegroundColor Green
        }
    } else {
        Write-Host "⚠ Service MSSQLSERVER non trouvé - vérifiez l'installation SQL Server" -ForegroundColor Yellow
    }
} catch {
    Write-Host "✗ Erreur lors de l'arrêt du service: $_" -ForegroundColor Red
}

Write-Host ""

# Étape 2: Modifier le registre pour activer TCP/IP
Write-Host "Étape 2: Activation de TCP/IP via le registre..." -ForegroundColor Cyan
try {
    $regPath = "HKLM:\SOFTWARE\Microsoft\Microsoft SQL Server\MSSQL16.MSSQLSERVER\MSSQLServer\SuperSocketNetLib\Tcp"
    
    # Vérifier si le chemin existe
    if (Test-Path $regPath) {
        Set-ItemProperty -Path $regPath -Name "Enabled" -Value 1
        Write-Host "✓ TCP/IP activé dans le registre" -ForegroundColor Green
    } else {
        Write-Host "⚠ Clé registre SQL Server 2022 (MSSQL16) non trouvée" -ForegroundColor Yellow
        Write-Host "  Tentative avec SQL Server 2019 (MSSQL15)..." -ForegroundColor Yellow
        
        $regPath = "HKLM:\SOFTWARE\Microsoft\Microsoft SQL Server\MSSQL15.MSSQLSERVER\MSSQLServer\SuperSocketNetLib\Tcp"
        if (Test-Path $regPath) {
            Set-ItemProperty -Path $regPath -Name "Enabled" -Value 1
            Write-Host "✓ TCP/IP activé (SQL Server 2019)" -ForegroundColor Green
        } else {
            Write-Host "⚠ Clés registre SQL Server non trouvées" -ForegroundColor Yellow
            Write-Host "  SQL Server Configuration Manager est requis" -ForegroundColor Yellow
        }
    }
} catch {
    Write-Host "✗ Erreur lors de la modification du registre: $_" -ForegroundColor Red
}

Write-Host ""

# Étape 3: Redémarrer le service SQL Server
Write-Host "Étape 3: Redémarrage du service SQL Server..." -ForegroundColor Cyan
try {
    $service = Get-Service -Name "MSSQLSERVER" -ErrorAction SilentlyContinue
    if ($service) {
        Start-Service -Name "MSSQLSERVER"
        Write-Host "✓ Service MSSQLSERVER redémarré" -ForegroundColor Green
        Start-Sleep -Seconds 3
    }
} catch {
    Write-Host "✗ Erreur lors du redémarrage du service: $_" -ForegroundColor Red
}

Write-Host ""

# Étape 4: Redémarrer SQL Server Browser
Write-Host "Étape 4: Redémarrage de SQL Server Browser..." -ForegroundColor Cyan
try {
    $browser = Get-Service -Name "SQLBrowser" -ErrorAction SilentlyContinue
    if ($browser) {
        Restart-Service -Name "SQLBrowser" -Force
        Write-Host "✓ SQL Server Browser redémarré" -ForegroundColor Green
    }
} catch {
    Write-Host "⚠ SQL Server Browser non trouvé ou erreur de redémarrage" -ForegroundColor Yellow
}

Write-Host ""

# Étape 5: Vérifier les services
Write-Host "Étape 5: Vérification des services..." -ForegroundColor Cyan
$mssqlService = Get-Service -Name "MSSQLSERVER" -ErrorAction SilentlyContinue
if ($mssqlService.Status -eq "Running") {
    Write-Host "✓ MSSQLSERVER: EN COURS D'EXÉCUTION" -ForegroundColor Green
} else {
    Write-Host "✗ MSSQLSERVER: ARRÊTÉ" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "Configuration terminée!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "Prochaines étapes:" -ForegroundColor Cyan
Write-Host "1. Ouvrez 'SQL Server Configuration Manager'" -ForegroundColor White
Write-Host "2. Allez à: SQL Server 2022 Services (ou 2019) → MSSQLSERVER" -ForegroundColor White
Write-Host "3. Cliquez droit et sélectionnez 'Properties'" -ForegroundColor White
Write-Host "4. Allez à l'onglet 'Service' → Start Type = 'Automatic'" -ForegroundColor White
Write-Host "5. Allez à SQL Server Network Configuration → Protocoles pour MSSQLSERVER" -ForegroundColor White
Write-Host "6. Vérifiez que 'TCP/IP' est ENABLED (en bleu)" -ForegroundColor White
Write-Host "7. Redémarrez MSSQLSERVER si changements appliqués" -ForegroundColor White
Write-Host ""
