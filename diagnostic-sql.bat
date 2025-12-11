@echo off
REM ========================================
REM Test de Connexion SQL Server
REM Avant de lancer FootCoach Manager
REM ========================================

echo.
echo ===== DIAGNOSTIC SQL SERVER =====
echo.

echo 1. Verification des services SQL Server...
tasklist /FI "IMAGENAME eq sqlserver.exe" 2>NUL | find /I /N "sqlserver.exe">NUL
if "%ERRORLEVEL%"=="0" (
    echo [OK] SQL Server est actif
) else (
    echo [ERREUR] SQL Server ne semble pas demarrer
    echo.
    echo Solutions:
    echo - Ouvrir Services (services.msc)
    echo - Chercher "SQL Server (MSSQLSERVER)"
    echo - Clic droit ^> Demarrer
    pause
    exit /b 1
)

echo.
echo 2. Test de la connexion sur le port 1433...
netstat -ano | find "1433" >NUL 2>&1
if "%ERRORLEVEL%"=="0" (
    echo [OK] Port 1433 ecoute
) else (
    echo [AVERTISSEMENT] Port 1433 ne semble pas ecouter
    echo Solution: Verifier TCP/IP dans SQL Server Configuration Manager
)

echo.
echo 3. Verification de la base FootCoachManager...
echo [INFO] Vous pouvez verifier dans SQL Server Management Studio:
echo       - Databases
echo       - Chercher "FootCoachManager"
echo       - Elle doit exister avec les tables

echo.
echo ===== ETAPES DE RESOLUTION =====
echo.
echo Si SQL Server ne demarre pas:
echo   1. Ouvrir "Services" (services.msc)
echo   2. Chercher "SQL Server (MSSQLSERVER)"
echo   3. Clic droit ^> Proprietes
echo   4. Type de demarrage: Automatique
echo   5. Bouton "Demarrer"
echo.
echo Si les protocols ne sont pas actifs:
echo   1. Ouvrir "SQL Server Configuration Manager"
echo   2. Protocoles pour MSSQLSERVER
echo   3. TCP/IP doit etre "Active"
echo   4. Redemarrer SQL Server
echo.
echo Pour relancer l'application:
echo   .\run.bat
echo.
pause
