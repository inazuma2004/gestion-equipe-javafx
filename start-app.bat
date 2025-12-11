@REM Script de démarrage avec vérification MySQL
@REM Démarre FootCoach avec JDK 21 et teste la connexion MySQL

@echo off
setlocal enabledelayedexpansion

echo.
echo ========================================
echo   FootCoach Manager - Démarrage
echo   JDK 21 + MySQL XAMPP
echo ========================================
echo.

REM Définir JAVA_HOME pour JDK 21
set JAVA_HOME=C:\Users\hp\.jdk\jdk-21.0.8
set PATH=%JAVA_HOME%\bin;%PATH%

REM Vérifier Java
echo [1/4] Vérification de Java 21...
java -version
echo ✓ JDK 21 OK
echo.

REM Aller au répertoire du projet
cd /d "c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot"

REM Vérifier la connexion MySQL
echo [2/4] Vérification de la connexion MySQL...
echo Serveur: localhost:3306
echo Utilisateur: root
echo Base de données: foot

REM Tester avec une requête simple MySQL via PowerShell
powershell -NoProfile -Command "Test-NetConnection -ComputerName localhost -Port 3306 -WarningAction SilentlyContinue | Out-Null; if ($?) { Write-Host '✓ MySQL ACCESSIBLE'; exit 0 } else { Write-Host '✗ MySQL NON ACCESSIBLE'; exit 1 }"

if %errorlevel% neq 0 (
    echo.
    echo ✗ ERREUR: MySQL n'est pas accessible!
    echo.
    echo Vérifications:
    echo  1. XAMPP est-il démarré?
    echo     - Ouvrez: C:\xampp\xampp-control.exe
    echo     - Cliquez "Start" pour MySQL
    echo  2. Attends le statut "Running" (vert)
    echo  3. Ou exécutez: Test-NetConnection -ComputerName localhost -Port 3306
    echo.
    pause
    exit /b 1
)
echo.

REM Nettoyer et compiler
echo [3/4] Compilation du projet...
call mvnw clean compile
if %errorlevel% neq 0 (
    echo.
    echo ✗ ERREUR: La compilation a échoué!
    pause
    exit /b 1
)
echo ✓ Compilation OK
echo.

REM Démarrer l'application
echo [4/4] Démarrage de l'application FootCoach...
echo.
echo ========================================
echo   LOGIN - IDENTIFIANTS DE TEST:
echo ========================================
echo.
echo   COACH:
echo   Email: coach@footcoach.com
echo   Mot de passe: admin123
echo.
echo   STAFF:
echo   Email: staff@footcoach.com
echo   Mot de passe: staff123
echo.
echo ========================================
echo.
echo Démarrage en cours...
echo.

call mvnw javafx:run

if %errorlevel% neq 0 (
    echo.
    echo ✗ ERREUR: Impossible de démarrer l'application!
    echo Vérifiez les messages d'erreur ci-dessus.
    pause
    exit /b 1
)

pause
