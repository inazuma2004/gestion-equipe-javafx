@echo off
REM Script de configuration MySQL XAMPP pour FootCoach
REM Crée la base de données et les tables

echo.
echo ========================================
echo   Configuration MySQL XAMPP - FootCoach
echo ========================================
echo.

REM Vérifier si XAMPP existe
if not exist "C:\xampp\mysql\bin\mysql.exe" (
    echo ERREUR: XAMPP non trouvé!
    echo Veuillez installer XAMPP depuis: https://www.apachefriends.org/
    echo Chemin attendu: C:\xampp\mysql\bin\mysql.exe
    pause
    exit /b 1
)

echo ✓ XAMPP MySQL trouvé
echo.

REM Vérifier si le fichier SQL existe
if not exist "src\main\resources\create_mysql_database.sql" (
    echo ERREUR: Fichier SQL non trouvé!
    echo Attendu: src\main\resources\create_mysql_database.sql
    pause
    exit /b 1
)

echo ✓ Fichier SQL trouvé
echo.

REM Demander si l'utilisateur veut continuer
echo Ceci va créer la base de données 'foot' dans MySQL XAMPP
echo Utilisateur: root (sans mot de passe)
echo.
echo Assurez-vous que XAMPP MySQL est DÉMARRÉ avant de continuer!
echo.

setlocal enabledelayedexpansion

echo Création de la base de données...
cd /d "c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot"

REM Exécuter le fichier SQL
"C:\xampp\mysql\bin\mysql.exe" -u root < "src\main\resources\create_mysql_database.sql"

if %errorlevel% neq 0 (
    echo.
    echo ERREUR: La création de la base de données a échoué!
    echo Vérifiez que XAMPP MySQL est en cours d'exécution.
    echo.
    echo SOLUTION ALTERNATIVE:
    echo 1. Ouvrez phpMyAdmin: http://localhost/phpmyadmin
    echo 2. Créez une base de données nommée 'foot'
    echo 3. Allez à l'onglet 'Import'
    echo 4. Sélectionnez: src/main/resources/create_mysql_database.sql
    echo 5. Cliquez 'Go'
    echo.
    pause
    exit /b 1
)

echo.
echo ✓ Base de données créée avec succès!
echo.
echo ========================================
echo   Prochaines étapes:
echo ========================================
echo.
echo 1. Compilez le projet:
echo    .\mvnw clean package
echo.
echo 2. Lancez l'application:
echo    .\mvnw javafx:run
echo.
echo 3. Ou utilisez le script de démarrage:
echo    .\run-jdk21.bat
echo.
echo 4. Vérifiez phpMyAdmin:
echo    http://localhost/phpmyadmin
echo.
pause
