# 🔄 Migration SQL Server → MySQL XAMPP - Guide Complet

## 📋 Table des matières
1. [Configuration XAMPP](#étape-1--configuration-xampp)
2. [Création de la base de données](#étape-2--création-de-la-base)
3. [Compilation avec les nouveaux drivers](#étape-3--compilation)
4. [Lancement de l'application](#étape-4--lancement)
5. [Dépannage](#dépannage)

---

## 🚀 Étape 1: Configuration XAMPP

### Vérification de XAMPP

1. **Téléchargez XAMPP** (si pas installé):
   - Site: https://www.apachefriends.org/
   - Installer dans: `C:\xampp`

2. **Lancez XAMPP Control Panel**:
   - Double-cliquez: `C:\xampp\xampp-control.exe`
   - Cliquez **Start** pour **Apache** et **MySQL**
   - Attendez que le statut passe à "Running" (vert)

3. **Vérifiez la connexion MySQL**:
   ```powershell
   Test-NetConnection -ComputerName "localhost" -Port 3306
   # Devrait afficher: TcpTestSucceeded : True
   ```

4. **Accédez à phpMyAdmin** (optionnel):
   - URL: http://localhost/phpmyadmin
   - Utilisateur: `root`
   - Mot de passe: (vide)

---

## 🗄️ Étape 2: Création de la Base de Données

### Méthode 1: Script PowerShell (RECOMMANDÉ)

```powershell
cd "c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot"
.\setup-mysql.ps1
```

Le script va:
- ✅ Vérifier XAMPP
- ✅ Créer la base de données `foot`
- ✅ Créer toutes les tables
- ✅ Insérer des données de test

### Méthode 2: Script Batch

```cmd
cd c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot
setup-mysql.bat
```

### Méthode 3: phpMyAdmin (Manuel)

1. Ouvrez http://localhost/phpmyadmin
2. **Créer base de données**:
   - Nom: `foot`
   - Encodage: `utf8mb4_unicode_ci`
   - Cliquez **Créer**

3. **Importer les tables**:
   - Sélectionnez la base `foot`
   - Allez à l'onglet **Import**
   - Choisissez le fichier: `src/main/resources/create_mysql_database.sql`
   - Cliquez **Go**

### Méthode 4: Ligne de commande MySQL

```powershell
# Ouvrir MySQL Command Line Client (inclus dans XAMPP)
cd "C:\xampp\mysql\bin"
mysql.exe -u root

# Puis dans MySQL:
SOURCE "c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot\src\main\resources\create_mysql_database.sql";
```

---

## 📦 Étape 3: Compilation avec Maven

### Changements effectués:

✅ **pom.xml:**
- Remplacé: `mssql-jdbc` (SQL Server) → `mysql-connector-j` (MySQL)
- Version MySQL JDBC: 8.0.33
- Java: 21 LTS (JDK 21)

✅ **DatabaseConnection.java:**
- Driver: `com.microsoft.sqlserver.jdbc.SQLServerDriver` → `com.mysql.cj.jdbc.Driver`
- URL: `jdbc:sqlserver://...` → `jdbc:mysql://localhost:3306/foot?...`
- Authentification: Windows → Utilisateur/Mot de passe (`root`/vide)

### Compilation

```powershell
cd "c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot"

# Nettoyer
.\mvnw clean

# Télécharger les dépendances MySQL
.\mvnw dependency:resolve

# Compiler
.\mvnw compile

# Ou: compilation + packaging complète
.\mvnw clean package -DskipTests
```

**Vérification:**
- Aucune erreur `mssql-jdbc`
- Erreurs `mysql-connector-j` disparaissent

---

## 🎯 Étape 4: Lancement de l'Application

### Option 1: Via Script PowerShell (FACILE)

```powershell
cd "c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot"
.\run-jdk21.ps1
```

### Option 2: Via Script Batch

```cmd
cd c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot
run-jdk21.bat
```

### Option 3: Commandes manuelles

```powershell
cd "c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot"

# Définir JDK 21
$env:JAVA_HOME = "C:\Users\hp\.jdk\jdk-21.0.8"

# Démarrer l'application
.\mvnw javafx:run
```

---

## ✅ Test de Connexion

### Vérifier que tout fonctionne:

1. **L'application démarre sans erreur MySQL**
2. **Vous pouvez vous connecter avec:**
   - Email: `coach@footcoach.com`
   - Mot de passe: `admin123`

   Ou:
   - Email: `staff@footcoach.com`
   - Mot de passe: `staff123`

3. **Vérifiez les données dans phpMyAdmin**:
   - URL: http://localhost/phpmyadmin
   - Database: `foot`
   - Vérifiez les tables et les données de test

---

## ⚠️ Dépannage

### Erreur: "Access denied for user 'root'@'localhost'"

**Cause**: Mot de passe mal configuré

**Solutions**:
1. XAMPP a peut-être un mot de passe défini
2. Dans `DatabaseConnection.java`, changez:
   ```java
   private static final String PASSWORD = "";  // Vide
   ```
   Par:
   ```java
   private static final String PASSWORD = "votre_mot_de_passe";
   ```
3. Ou réinitialisez l'utilisateur `root` dans phpMyAdmin

### Erreur: "No suitable driver found"

**Cause**: `mysql-connector-j` pas téléchargé

**Solutions**:
```powershell
.\mvnw clean dependency:resolve
.\mvnw dependency:tree | findstr mysql-connector
```

### Erreur: "Communications link failure"

**Cause**: MySQL XAMPP n'est pas en cours d'exécution

**Solutions**:
1. Lancez XAMPP Control Panel
2. Cliquez **Start** pour MySQL
3. Attends le status "Running" (vert)
4. Test: `Test-NetConnection -ComputerName localhost -Port 3306`

### Erreur: "Unknown database 'foot'"

**Cause**: La base de données n'a pas été créée

**Solutions**:
1. Exécutez `setup-mysql.ps1` ou `setup-mysql.bat`
2. Ou créez manuellement via phpMyAdmin
3. Vérifiez: http://localhost/phpmyadmin → Databases

### Erreur: "Tables do not exist"

**Cause**: Les tables n'ont pas été créées

**Solutions**:
```sql
-- Dans phpMyAdmin, ouvrez la base 'foot' et importez:
-- src/main/resources/create_mysql_database.sql
```

---

## 📊 Structure de la Base de Données

### Tables créées:

| Table | Description |
|-------|------------|
| `Personne` | Utilisateurs (Coach, Staff) |
| `Coach` | Coachs (hérité de Personne) |
| `Staff` | Staffs (hérité de Personne) |
| `Joueur` | Joueurs de l'équipe |
| `Blessure` | Blessures des joueurs |
| `Match` | Matchs prévus/joués |
| `Entrainement` | Séances d'entraînement |
| `Participation` | Participations aux entraînements |
| `CompositionMatch` | Compo des matchs |

### Données de test pré-insérées:

- **Utilisateurs:**
  - Coach: `coach@footcoach.com` / `admin123`
  - Staff: `staff@footcoach.com` / `staff123`

- **Joueurs:**
  - Mbappé, Griezmann, Kanté, Varane, Mandanda

- **Entraînements et Matchs:**
  - 1 entraînement (aujourd'hui)
  - 1 match (dans 7 jours)

---

## 🎯 Résumé des Changements

### Java/Maven:
- ✅ JDK 21 LTS (déjà en place)
- ✅ MySQL Connector 8.0.33
- ✅ DatabaseConnection.java mis à jour

### Base de Données:
- ✅ SQL Server → MySQL
- ✅ Authentification Windows → Utilisateur/Mot de passe
- ✅ Toutes les tables converties au format MySQL

### Configuration XAMPP:
- ✅ Port: 3306 (défaut MySQL)
- ✅ Utilisateur: `root`
- ✅ Mot de passe: vide (par défaut)
- ✅ Base: `foot`

---

## 📞 Support Rapide

| Étape | Commande |
|-------|----------|
| Vérifier MySQL | `Test-NetConnection -ComputerName localhost -Port 3306` |
| Setup DB | `.\setup-mysql.ps1` |
| Compiler | `.\mvnw clean compile` |
| Lancer app | `.\run-jdk21.ps1` |
| Admin DB | http://localhost/phpmyadmin |

---

**Créé: 11 Décembre 2025**
**Plateforme: Windows + XAMPP**
**Database: MySQL 8.0+**
**JDK: 21 LTS**
