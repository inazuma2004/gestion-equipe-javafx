# Script de démarrage FootCoach avec vérification MySQL
# JDK 21 + MySQL XAMPP

Write-Host "========================================" -ForegroundColor Green
Write-Host "  FootCoach Manager - Démarrage" -ForegroundColor Green
Write-Host "  JDK 21 + MySQL XAMPP" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

# Étape 1: Vérifier Java
Write-Host "[1/4] Vérification de Java 21..." -ForegroundColor Cyan
$env:JAVA_HOME = "C:\Users\hp\.jdk\jdk-21.0.8"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

try {
    java -version 2>&1 | Out-Host
    Write-Host "✓ JDK 21 OK" -ForegroundColor Green
} catch {
    Write-Host "✗ ERREUR: JDK 21 non trouvé!" -ForegroundColor Red
    Write-Host "Chemin: $($env:JAVA_HOME)" -ForegroundColor Yellow
    exit 1
}
Write-Host ""

# Étape 2: Vérifier MySQL
Write-Host "[2/4] Vérification de la connexion MySQL..." -ForegroundColor Cyan
Write-Host "Serveur: localhost:3306" -ForegroundColor White
Write-Host "Utilisateur: root" -ForegroundColor White
Write-Host "Base de données: foot" -ForegroundColor White
Write-Host ""

$mysqlTest = Test-NetConnection -ComputerName "localhost" -Port 3306 -WarningAction SilentlyContinue
if ($mysqlTest.TcpTestSucceeded) {
    Write-Host "✓ MySQL ACCESSIBLE" -ForegroundColor Green
} else {
    Write-Host "✗ ERREUR: MySQL n'est pas accessible sur le port 3306!" -ForegroundColor Red
    Write-Host ""
    Write-Host "SOLUTIONS:" -ForegroundColor Yellow
    Write-Host "1. Démarrez XAMPP:" -ForegroundColor White
    Write-Host "   - Ouvrez: C:\xampp\xampp-control.exe" -ForegroundColor White
    Write-Host "   - Cliquez 'Start' pour MySQL" -ForegroundColor White
    Write-Host "2. Attends le statut 'Running' (vert)" -ForegroundColor White
    Write-Host "3. Relancez ce script" -ForegroundColor White
    Write-Host ""
    Read-Host "Appuyez sur Entrée pour quitter"
    exit 1
}
Write-Host ""

# Aller au répertoire du projet
$projectPath = "c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot"
Set-Location $projectPath

# Étape 3: Compiler
Write-Host "[3/4] Compilation du projet..." -ForegroundColor Cyan
& ".\mvnw" clean compile

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "✗ ERREUR: La compilation a échoué!" -ForegroundColor Red
    Write-Host "Vérifiez les messages d'erreur ci-dessus." -ForegroundColor Yellow
    Read-Host "Appuyez sur Entrée pour quitter"
    exit 1
}
Write-Host "✓ Compilation OK" -ForegroundColor Green
Write-Host ""

# Étape 4: Démarrer l'application
Write-Host "[4/4] Démarrage de l'application FootCoach..." -ForegroundColor Cyan
Write-Host ""

Write-Host "========================================" -ForegroundColor Green
Write-Host "   LOGIN - IDENTIFIANTS DE TEST:" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

Write-Host "   COACH:" -ForegroundColor Yellow
Write-Host "   Email: coach@footcoach.com" -ForegroundColor White
Write-Host "   Mot de passe: admin123" -ForegroundColor White
Write-Host ""

Write-Host "   STAFF:" -ForegroundColor Yellow
Write-Host "   Email: staff@footcoach.com" -ForegroundColor White
Write-Host "   Mot de passe: staff123" -ForegroundColor White
Write-Host ""

Write-Host "========================================" -ForegroundColor Green
Write-Host ""

Write-Host "Démarrage de l'application en cours..." -ForegroundColor Cyan
Write-Host ""

& ".\mvnw" javafx:run

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "✗ ERREUR: Impossible de démarrer l'application!" -ForegroundColor Red
    Read-Host "Appuyez sur Entrée pour quitter"
    exit 1
}
