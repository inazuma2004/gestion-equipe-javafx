@echo off
REM ====================================
REM  FootCoach Manager - Script de Lancement
REM  Windows Batch Script
REM ====================================

echo.
echo ====================================
echo  FootCoach Manager v1.0.0
echo ====================================
echo.

REM Vérifier Java
echo [1/3] Vérification de Java...
java -version >nul 2>&1
if errorlevel 1 (
    echo ERREUR: Java n'est pas installé ou n'est pas dans le PATH
    echo Téléchargez Java 17+ depuis: https://adoptium.net/
    pause
    exit /b 1
)
echo OK - Java trouvé

REM Vérifier Maven
echo [2/3] Vérification de Maven...
mvn -version >nul 2>&1
if errorlevel 1 (
    echo ERREUR: Maven n'est pas installé ou n'est pas dans le PATH
    echo Téléchargez Maven depuis: https://maven.apache.org/
    pause
    exit /b 1
)
echo OK - Maven trouvé

REM Compiler et lancer
echo [3/3] Compilation et lancement de l'application...
echo.

cd /d "%~dp0"

REM Nettoyer les builds précédents
echo Nettoyage...
call mvn clean >nul 2>&1

REM Compiler
echo Compilation...
call mvn compile >nul 2>&1
if errorlevel 1 (
    echo ERREUR: La compilation a échoué
    echo Vérifiez votre configuration Java et Maven
    pause
    exit /b 1
)

echo.
echo ====================================
echo  Lancement de l'application...
echo ====================================
echo.

REM Lancer l'application
call mvn javafx:run

echo.
echo ====================================
echo  Fermeture de l'application
echo ====================================
echo.
pause
