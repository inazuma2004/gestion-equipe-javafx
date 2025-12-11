# 🔧 Guide Complet - Activation TCP/IP SQL Server & Démarrage FootCoach JDK 21

## 📋 Table des matières
1. [Étape 1: Activer TCP/IP sur SQL Server](#étape-1--activer-tcpip)
2. [Étape 2: Vérifier la connexion à SQL Server](#étape-2--vérifier-la-connexion)
3. [Étape 3: Démarrer l'application](#étape-3--démarrer-lapplication)
4. [Dépannage](#dépannage)

---

## 🚀 Étape 1: Activer TCP/IP

### Méthode 1: Via Script PowerShell (RECOMMANDÉ)

1. **Cliquez droit sur PowerShell** → Sélectionnez **"Exécuter en tant qu'administrateur"**

2. **Exécutez le script:**
```powershell
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
cd "c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot"
.\enable-tcp-ip.ps1
```

3. **Le script va:**
   - ✅ Arrêter le service SQL Server
   - ✅ Activer TCP/IP dans le registre
   - ✅ Redémarrer les services SQL Server
   - ✅ Vérifier la configuration

### Méthode 2: Activation Manuelle

1. **Ouvrez "SQL Server Configuration Manager"** 
   - Accueil Windows → Tapez: `SQLServerManager`
   - Ou: `C:\Windows\System32\mmc.exe` → Fichier → Ajouter un composant enfichable → SQL Server Configuration Manager

2. **Naviguez vers:**
   ```
   SQL Server 2022 Services (ou 2019)
   → Protocoles pour MSSQLSERVER
   ```

3. **Vérifiez que "TCP/IP" est ENABLED (bleu):**
   - Si grisé: Clic-droit → **Enabled**
   - Le texte doit être en **BLEU**

4. **Redémarrez le service:**
   - Allez à: **SQL Server 2022 Services → MSSQLSERVER**
   - Clic-droit → **Restart**

5. **Redémarrez SQL Server Browser** (optionnel mais recommandé):
   - Clic-droit sur **SQL Server Browser** → **Restart**

---

## 🔌 Étape 2: Vérifier la Connexion

### Option A: Avec PowerShell (Simple)
```powershell
Test-NetConnection -ComputerName "localhost" -Port 1433
```

**Résultat attendu:**
```
TcpTestSucceeded : True
```

### Option B: Avec SQL Server Management Studio
1. Ouvrez **SQL Server Management Studio**
2. Serveur: `localhost` ou `.`
3. Authentification: **Windows Authentication**
4. Cliquez **Connect**
5. Si connexion réussie → TCP/IP fonctionne ✅

### Option C: Avec ligne de commande
```cmd
sqlcmd -S localhost -U sa -P YourPassword
```

---

## 🎯 Étape 3: Démarrer l'Application

### Option A: Script PowerShell (FACILE)
```powershell
cd "c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot"
.\run-jdk21.ps1
```

### Option B: Script Batch (CMD)
```cmd
cd c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot
run-jdk21.bat
```

### Option C: Commandes manuelles
```powershell
# Définir JAVA_HOME pour JDK 21
$env:JAVA_HOME = "C:\Users\hp\.jdk\jdk-21.0.8"

# Aller au projet
cd "c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot"

# Compiler
.\mvnw clean package -DskipTests

# Démarrer
.\mvnw javafx:run
```

---

## ⚠️ Dépannage

### Erreur: "Cannot connect to SQL Server"

**Cause:** TCP/IP n'est pas activé

**Solutions:**
1. Exécutez le script `enable-tcp-ip.ps1` en tant qu'administrateur
2. Activez TCP/IP manuellement (voir Étape 2)
3. Vérifiez que SQL Server est en cours d'exécution:
   ```powershell
   Get-Service | Where-Object {$_.Name -like "*SQL*"}
   ```

### Erreur: "Email ou mot de passe incorrect" (Après TCP/IP activation)

**Diagnostic:**
1. Vérifiez la connexion SQL Server (Étape 2)
2. Vérifiez la base de données `FootCoachManager` existe:
   ```sql
   SELECT name FROM sys.databases WHERE name = 'FootCoachManager'
   ```
3. Vérifiez les tables des utilisateurs:
   ```sql
   USE FootCoachManager
   SELECT * FROM Personne  -- ou votre table utilisateurs
   ```

### Erreur: "Java version error"

**Solution:** Vérifiez que JDK 21 est installé:
```powershell
java -version
```

Devrait afficher: `openjdk version "21.0.8"`

Si non:
```powershell
# Définir temporairement JAVA_HOME
$env:JAVA_HOME = "C:\Users\hp\.jdk\jdk-21.0.8"
java -version
```

### Erreur: "Port 1433 is already in use"

**Solution:** Vérifiez quel service utilise le port:
```powershell
netstat -ano | findstr ":1433"
```

Si ce n'est pas SQL Server, changez le port dans `DatabaseConnection.java`:
```java
// Remplacez localhost par localhost,1434 (ou autre port libre)
private static final String CONNECTION_STRING = 
    "jdbc:sqlserver://localhost,1434;databaseName=FootCoachManager;...";
```

### Erreur: Maven/Gradle non trouvé

Le projet utilise un Maven Wrapper (`mvnw`). Si cela ne fonctionne pas:
```powershell
# Installation manuelle de Maven
$env:PATH += ";C:\Users\hp\.maven\apache-maven-3.9.11\bin"

# Ou téléchargez Maven depuis: https://maven.apache.org/download.cgi
```

---

## ✅ Vérification Finale

Avant de démarrer l'application, assurez-vous que tout fonctionne:

```powershell
# 1. JDK 21 ok?
java -version

# 2. SQL Server accessible?
Test-NetConnection -ComputerName "localhost" -Port 1433

# 3. Projet compile?
cd "c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot"
.\mvnw clean compile

# 4. Tout bon? Lancez!
.\mvnw javafx:run
```

---

## 📞 Support Rapide

| Problème | Solution |
|----------|----------|
| TCP/IP non activé | Exécutez `enable-tcp-ip.ps1` en admin |
| SQL Server arrêté | `Get-Service MSSQLSERVER \| Start-Service` |
| Maven wrapper error | Utilisez: `mvnw` (déjà inclus) |
| Port 1433 occupé | Vérifiez: `netstat -ano \| findstr ":1433"` |
| JDK version error | Vérifiez: `java -version` |

---

**Créé: 11 Décembre 2025**
**Version Java: 21 LTS**
**Plateforme: Windows**
