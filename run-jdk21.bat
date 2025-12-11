@echo off
REM Script de démarrage de l'application FootCoach avec JDK 21

echo.
echo ========================================
echo   FootCoach Manager - Démarrage
echo   Avec JDK 21
echo ========================================
echo.

REM Définir le chemin vers JDK 21
set JAVA_HOME=C:\Users\hp\.jdk\jdk-21.0.8
set PATH=%JAVA_HOME%\bin;%PATH%

REM Vérifier la version de Java
echo Vérification de Java...
java -version
echo.

REM Aller au répertoire du projet
cd /d "c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot"

REM Nettoyer les anciennes compilations
echo Nettoyage du projet...
call mvnw clean

REM Compiler et construire le projet
echo.
echo Compilation du projet avec JDK 21...
call mvnw package -DskipTests

REM Vérifier si la construction est réussie
if %errorlevel% neq 0 (
    echo.
    echo ERREUR: La compilation a échoué!
    echo Vérifiez les messages d'erreur ci-dessus.
    pause
    exit /b 1
)

echo.
echo Construction réussie!
echo.

REM Démarrer l'application JavaFX
echo Démarrage de l'application FootCoach...
echo.

REM Utiliser le JAR généré ou lancer via Maven
call mvnw javafx:run

if %errorlevel% neq 0 (
    echo.
    echo ERREUR: Impossible de démarrer l'application!
    pause
    exit /b 1
)

pause
