@echo off
REM Script pour lancer l'application FootCoach avec MySQL
setlocal enabledelayedexpansion

set JAVA_HOME=C:\Users\hp\.jdk\jdk-21.0.8
set M2_REPO=C:\Users\hp\.m2\repository
set PROJECT_DIR=%~dp0

REM Construire le classpath avec tous les JARs de dépendance
set CLASSPATH=%PROJECT_DIR%target\classes
for /r "%PROJECT_DIR%target\dependency" %%f in (*.jar) do (
    set CLASSPATH=!CLASSPATH!;%%f
)

REM Chemin JavaFX
set JAVAFX_MOD=%M2_REPO%\org\openjfx

REM Option pour 64-bit
set JAVA_OPTS=-Xmx2g

echo ========================================
echo Démarrage de FootCoach Manager
echo Java Home: %JAVA_HOME%
echo Projet: %PROJECT_DIR%
echo ========================================

REM Lancer l'application avec JavaFX
"%JAVA_HOME%\bin\java.exe" ^
  --module-path "%JAVAFX_MOD%/javafx-controls/21.0.1/javafx-controls-21.0.1-win.jar;%JAVAFX_MOD%/javafx-fxml/21.0.1/javafx-fxml-21.0.1-win.jar;%JAVAFX_MOD%/javafx-graphics/21.0.1/javafx-graphics-21.0.1-win.jar;%JAVAFX_MOD%/javafx-base/21.0.1/javafx-base-21.0.1-win.jar" ^
  --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base ^
  -cp "%CLASSPATH%" ^
  %JAVA_OPTS% ^
  com.footcoach.Main

pause
