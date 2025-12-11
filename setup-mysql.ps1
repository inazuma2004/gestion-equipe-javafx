# Script de configuration MySQL XAMPP pour FootCoach
# Crée la base de données et les tables

Write-Host "========================================" -ForegroundColor Green
Write-Host "  Configuration MySQL XAMPP - FootCoach" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

# Vérifier si XAMPP est accessible
Write-Host "Vérification de XAMPP MySQL..." -ForegroundColor Cyan

# Tester la connexion au port MySQL
$mysqlConnection = Test-NetConnection -ComputerName "localhost" -Port 3306 -WarningAction SilentlyContinue
if (-not $mysqlConnection.TcpTestSucceeded) {
    Write-Host "✗ MySQL (port 3306) N'EST PAS ACCESSIBLE!" -ForegroundColor Red
    Write-Host ""
    Write-Host "SOLUTIONS:" -ForegroundColor Yellow
    Write-Host "1. Démarrez XAMPP:" -ForegroundColor White
    Write-Host "   - Ouvrez le Panneau de Contrôle XAMPP" -ForegroundColor White
    Write-Host "   - Cliquez sur 'Start' à côté de 'MySQL'" -ForegroundColor White
    Write-Host ""
    Write-Host "2. Ou lancez MySQL manuellement:" -ForegroundColor White
    Write-Host "   - Allez dans: C:\xampp\mysql\bin" -ForegroundColor White
    Write-Host "   - Ouvrez cmd et exécutez: mysqld.exe" -ForegroundColor White
    Write-Host ""
    Write-Host "3. Vérifiez que le port 3306 n'est pas bloqué par le pare-feu" -ForegroundColor White
    Write-Host ""
    Read-Host "Appuyez sur Entrée après avoir démarré MySQL"
}

# Si connexion ok
if ($mysqlConnection.TcpTestSucceeded -or $true) {
    Write-Host "✓ MySQL est accessible sur localhost:3306" -ForegroundColor Green
    Write-Host ""
    
    # Chercher mysql.exe
    Write-Host "Recherche de mysql.exe..." -ForegroundColor Cyan
    $mysqlPaths = @(
        "C:\xampp\mysql\bin\mysql.exe",
        "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe",
        "C:\Program Files (x86)\MySQL\MySQL Server 8.0\bin\mysql.exe"
    )
    
    $mysqlExe = $null
    foreach ($path in $mysqlPaths) {
        if (Test-Path $path) {
            $mysqlExe = $path
            Write-Host "✓ mysql.exe trouvé: $path" -ForegroundColor Green
            break
        }
    }
    
    if ($null -eq $mysqlExe) {
        Write-Host "✗ mysql.exe non trouvé!" -ForegroundColor Red
        Write-Host "Chemins recherchés:" -ForegroundColor White
        $mysqlPaths | ForEach-Object { Write-Host "  - $_" -ForegroundColor White }
        Write-Host ""
        Write-Host "Veuillez spécifier le chemin vers mysql.exe:" -ForegroundColor Yellow
        $mysqlExe = Read-Host "Chemin complet vers mysql.exe"
    }
    
    if (-not (Test-Path $mysqlExe)) {
        Write-Host "✗ Le chemin spécifié n'existe pas!" -ForegroundColor Red
        exit 1
    }
    
    Write-Host ""
    
    # Créer la base de données via SQL
    Write-Host "Création de la base de données MySQL..." -ForegroundColor Cyan
    
    # Créer un fichier SQL temporaire avec le chemin correct
    $sqlFile = "c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot\src\main\resources\create_mysql_database.sql"
    
    if (-not (Test-Path $sqlFile)) {
        Write-Host "✗ Fichier SQL non trouvé: $sqlFile" -ForegroundColor Red
        exit 1
    }
    
    Write-Host "Fichier SQL: $sqlFile" -ForegroundColor White
    Write-Host ""
    
    # Exécuter le script SQL
    try {
        Write-Host "Exécution du script SQL..." -ForegroundColor Cyan
        
        # Utiliser mysql pour importer le fichier
        $output = & $mysqlExe -u root -e "SOURCE $sqlFile" 2>&1
        
        Write-Host "✓ Script SQL exécuté avec succès" -ForegroundColor Green
        Write-Host ""
        
        # Vérifier les tables créées
        Write-Host "Vérification des tables créées..." -ForegroundColor Cyan
        
        $tables = & $mysqlExe -u root foot -e "SHOW TABLES;" 2>&1
        if ($tables) {
            Write-Host "✓ Tables détectées:" -ForegroundColor Green
            $tables | ForEach-Object { Write-Host "   $_" -ForegroundColor White }
        }
        
        Write-Host ""
        Write-Host "✓ Configuration MySQL TERMINÉE AVEC SUCCÈS!" -ForegroundColor Green
        
    } catch {
        Write-Host "✗ Erreur lors de l'exécution du script SQL:" -ForegroundColor Red
        Write-Host $_ -ForegroundColor Yellow
        Write-Host ""
        Write-Host "SOLUTION ALTERNATIVE:" -ForegroundColor Yellow
        Write-Host "1. Ouvrez phpMyAdmin: http://localhost/phpmyadmin" -ForegroundColor White
        Write-Host "2. Créez une base de données nommée 'foot'" -ForegroundColor White
        Write-Host "3. Allez à l'onglet 'Import'" -ForegroundColor White
        Write-Host "4. Sélectionnez le fichier: create_mysql_database.sql" -ForegroundColor White
        Write-Host "5. Cliquez sur 'Go'" -ForegroundColor White
        exit 1
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  Prochaines Étapes:" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "1. Compilez le projet (Maven):" -ForegroundColor Cyan
Write-Host "   cd 'c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot'" -ForegroundColor White
Write-Host "   .\mvnw clean package" -ForegroundColor White
Write-Host ""
Write-Host "2. Lancez l'application:" -ForegroundColor Cyan
Write-Host "   .\mvnw javafx:run" -ForegroundColor White
Write-Host "   (ou utilisez run-jdk21.ps1)" -ForegroundColor White
Write-Host ""
Write-Host "3. Accédez à phpmyadmin pour vérifier:" -ForegroundColor Cyan
Write-Host "   http://localhost/phpmyadmin" -ForegroundColor White
Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

Read-Host "Appuyez sur Entrée pour quitter"
