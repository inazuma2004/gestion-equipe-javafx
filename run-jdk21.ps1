# Script de démarrage FootCoach avec JDK 21

Write-Host "========================================" -ForegroundColor Green
Write-Host "  FootCoach Manager - Démarrage" -ForegroundColor Green
Write-Host "  Avec JDK 21" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

# Définir JAVA_HOME et PATH
$env:JAVA_HOME = "C:\Users\hp\.jdk\jdk-21.0.8"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

# Vérifier Java
Write-Host "Vérification de Java..." -ForegroundColor Cyan
java -version
Write-Host ""

# Aller au répertoire du projet
$projectPath = "c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot"
Set-Location $projectPath
Write-Host "Projet: $projectPath" -ForegroundColor White
Write-Host ""

# Vérifier la connexion à SQL Server avant de démarrer
Write-Host "Vérification de la connexion à SQL Server..." -ForegroundColor Cyan
Write-Host "  ⏳ Tentative de connexion à localhost (TCP/IP port 1433)..." -ForegroundColor White

$tcpConnection = Test-NetConnection -ComputerName "localhost" -Port 1433 -WarningAction SilentlyContinue
if ($tcpConnection.TcpTestSucceeded) {
    Write-Host "  ✓ SQL Server TCP/IP est ACCESSIBLE" -ForegroundColor Green
} else {
    Write-Host "  ✗ SQL Server TCP/IP N'EST PAS ACCESSIBLE!" -ForegroundColor Red
    Write-Host ""
    Write-Host "SOLUTION:" -ForegroundColor Yellow
    Write-Host "1. Exécutez en tant qu'administrateur: .\enable-tcp-ip.ps1" -ForegroundColor White
    Write-Host "2. Ou activez TCP/IP manuellement:" -ForegroundColor White
    Write-Host "   - Ouvrez 'SQL Server Configuration Manager'" -ForegroundColor White
    Write-Host "   - SQL Server 2022/2019 Network Configuration → Protocoles pour MSSQLSERVER" -ForegroundColor White
    Write-Host "   - Clic-droit sur 'TCP/IP' → Enabled" -ForegroundColor White
    Write-Host ""
}

Write-Host ""

# Nettoyage
Write-Host "Nettoyage du projet..." -ForegroundColor Cyan
& ".\mvnw" clean

Write-Host ""

# Compilation
Write-Host "Compilation du projet avec JDK 21..." -ForegroundColor Cyan
& ".\mvnw" package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "ERREUR: La compilation a échoué!" -ForegroundColor Red
    Write-Host "Vérifiez les messages d'erreur ci-dessus." -ForegroundColor Yellow
    Write-Host ""
    Read-Host "Appuyez sur Entrée pour quitter"
    exit 1
}

Write-Host ""
Write-Host "Construction réussie!" -ForegroundColor Green
Write-Host ""

# Démarrage de l'application
Write-Host "Démarrage de l'application FootCoach..." -ForegroundColor Cyan
Write-Host ""

& ".\mvnw" javafx:run

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "ERREUR: Impossible de démarrer l'application!" -ForegroundColor Red
    Write-Host ""
    Read-Host "Appuyez sur Entrée pour quitter"
    exit 1
}

Read-Host "Appuyez sur Entrée pour quitter"
