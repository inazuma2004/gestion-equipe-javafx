#!/usr/bin/env pwsh

# ====================================
# FootCoach Manager - Script de Lancement
# PowerShell Script pour Windows
# ====================================

Write-Host ""
Write-Host "====================================" -ForegroundColor Green
Write-Host "  FootCoach Manager v1.0.0" -ForegroundColor Green
Write-Host "====================================" -ForegroundColor Green
Write-Host ""

# Vérifier Java
Write-Host "[1/3] Vérification de Java..." -ForegroundColor Cyan
try {
    $javaVersion = java -version 2>&1
    Write-Host "OK - Java trouvé" -ForegroundColor Green
} catch {
    Write-Host "ERREUR: Java n'est pas installé ou n'est pas dans le PATH" -ForegroundColor Red
    Write-Host "Téléchargez Java 17+ depuis: https://adoptium.net/" -ForegroundColor Yellow
    Read-Host "Appuyez sur Entrée pour quitter"
    exit 1
}

# Vérifier Maven
Write-Host "[2/3] Vérification de Maven..." -ForegroundColor Cyan
try {
    $mavenVersion = mvn -version 2>&1 | Select-Object -First 1
    Write-Host "OK - Maven trouvé" -ForegroundColor Green
} catch {
    Write-Host "ERREUR: Maven n'est pas installé ou n'est pas dans le PATH" -ForegroundColor Red
    Write-Host "Téléchargez Maven depuis: https://maven.apache.org/" -ForegroundColor Yellow
    Read-Host "Appuyez sur Entrée pour quitter"
    exit 1
}

# Compiler et lancer
Write-Host "[3/3] Compilation et lancement de l'application..." -ForegroundColor Cyan
Write-Host ""

$scriptPath = Split-Path -Parent -Path $MyInvocation.MyCommand.Definition
Set-Location $scriptPath

# Nettoyer
Write-Host "Nettoyage des builds précédents..." -ForegroundColor Yellow
mvn clean 2>&1 | Out-Null

# Compiler
Write-Host "Compilation du projet..." -ForegroundColor Yellow
$compileResult = mvn compile 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "ERREUR: La compilation a échoué" -ForegroundColor Red
    Write-Host "Vérifiez votre configuration Java et Maven" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Détails de l'erreur:" -ForegroundColor Red
    Write-Host $compileResult
    Read-Host "Appuyez sur Entrée pour quitter"
    exit 1
}

Write-Host ""
Write-Host "====================================" -ForegroundColor Green
Write-Host "  Lancement de l'application..." -ForegroundColor Green
Write-Host "====================================" -ForegroundColor Green
Write-Host ""

# Lancer
mvn javafx:run

Write-Host ""
Write-Host "====================================" -ForegroundColor Green
Write-Host "  Fermeture de l'application" -ForegroundColor Green
Write-Host "====================================" -ForegroundColor Green
Write-Host ""
Read-Host "Appuyez sur Entrée pour fermer cette fenêtre"
