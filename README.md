# 🏆 FootCoach Manager - Application de Gestion d'Équipe de Football

## 📋 Vue d'ensemble

**FootCoach Manager** est une application JavaFX professionnelle pour la gestion complète d'une équipe de football. Elle permet de :

- ⚽ **Gérer les joueurs** : enregistrer, modifier, supprimer, filtrer par poste et statut
- 🎯 **Planifier les matchs** : créer, suivre les résultats, analyser les statistiques
- 🏃 **Organiser les entraînements** : planifier les séances, suivre la participation
- 🏥 **Suivi médical** : enregistrer les blessures, estimer la durée d'absence
- 📊 **Analyses & recommandations** : rapports détaillés, meilleure composition 11, classements
- 📈 **Dashboard** : vue d'ensemble en temps réel de l'équipe

## 🛠️ Spécifications Techniques

### Technologies
- **Langage** : Java 17
- **Framework UI** : JavaFX 21
- **Build** : Apache Maven 3.9.11
- **Base de données** : SQL Server 2019+
- **Driver JDBC** : Microsoft SQL Server JDBC 11.2.3

### Architecture
```
src/
├── main/
│   ├── java/com/footcoach/
│   │   ├── Main.java                 # Point d'entrée
│   │   ├── controllers/              # Contrôleurs FXML (8 vues)
│   │   ├── services/                 # Logique métier (6 services)
│   │   ├── dao/                      # Accès base de données (7 DAOs)
│   │   ├── models/                   # Modèles de données (7 classes)
│   │   └── utils/                    # Utilitaires (SceneManager, AnimationManager, Constants)
│   └── resources/
│       ├── views/                    # Fichiers FXML (8 vues)
│       └── css/                      # Feuilles de style
```

## 📦 Dépendances Principales

```xml
- JavaFX Controls 21.0.1
- JavaFX FXML 21.0.1
- JavaFX Graphics 21.0.1
- Microsoft SQL Server JDBC 11.2.3.jre17
- SLF4J API & Simple 2.0.5
- JUnit 4.13.2
```

## 🚀 Installation et Lancement

### Prérequis
1. **Java 17+** installé et dans le PATH
   ```powershell
   java -version  # Vérifier la version
   ```

2. **Maven 3.9+** installé et dans le PATH
   ```powershell
   mvn -version  # Vérifier la version
   ```

3. **SQL Server 2019+** en cours d'exécution avec base `FootCoachManager`

4. **Git** (optionnel, si récupération depuis repository)

### Configuration de la Base de Données

Avant de lancer l'application, configurez votre connexion SQL Server dans :
`src/main/java/com/footcoach/dao/DatabaseConnection.java`

```java
private static final String CONNECTION_STRING = 
    "jdbc:sqlserver://VOTRE_SERVEUR;databaseName=FootCoachManager;...";
private static final String USER = "votre_username";
private static final String PASSWORD = "votre_password";
```

### Étapes de Lancement

#### 1. **Nettoyer et Compiler le Projet**
```powershell
cd c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot
mvn clean compile
```

#### 2. **Lancer l'Application**

**Option A** : Via Maven (recommandé)
```powershell
mvn javafx:run
```

**Option B** : Via JAR exécutable
```powershell
mvn clean package
java -jar target/FootCoachManager-jar-with-dependencies.jar
```

**Option C** : Depuis l'IDE (Eclipse, IntelliJ)
1. Ouvrir le projet dans l'IDE
2. Cliquer droit sur `Main.java`
3. Sélectionner "Run As" → "Java Application"

## 🔐 Identifiants de Test

**Email** : jean.dupont@footcoach.com  
**Mot de passe** : pass123

## ✨ Fonctionnalités Principales

### 1. **Gestion des Joueurs**
- ✅ CRUD complet (Create, Read, Update, Delete)
- ✅ Recherche et filtrage (par poste, statut)
- ✅ Suivi des statistiques (buts, passes, cartons)
- ✅ Gestion de la forme physique (0-10)
- ✅ Statuts : Disponible, Blessé, Suspendu

### 2. **Gestion des Matchs**
- ✅ Planification des rencontres
- ✅ Enregistrement des résultats
- ✅ Suivi des statistiques saisonnières
- ✅ Composition des équipes

### 3. **Gestion des Entraînements**
- ✅ Planification des séances
- ✅ Types d'entraînement (Tactique, Physique, Contrôle)
- ✅ Suivi des participants
- ✅ Notes et descriptions

### 4. **Suivi Médical**
- ✅ Enregistrement des blessures
- ✅ Classification (Légère, Modérée, Grave)
- ✅ Estimation jours d'absence
- ✅ Notes médicales
- ✅ Historique des blessures

### 5. **Analyses et Recommandations**
- ✅ Rapport global d'équipe
- ✅ Meilleure composition 11
- ✅ Classement des joueurs
- ✅ Recommandations personnalisées

### 6. **Dashboard**
- ✅ Vue d'ensemble en temps réel
- ✅ Statistiques clés
- ✅ Accès rapide à tous les modules

## 🎨 Design & Animations

### Thème Couleur
- **Primaire** : Vert foncé (#1a472a) - Couleur football
- **Secondaire** : Vert moyen (#2d5a3d)
- **Accents** : Orange (#f39c12), Bleu (#3498db)
- **États** : Succès (vert), Erreur (rouge), Avertissement (orange)

### Animations Prédéfinies
- **Fade In/Out** : Transitions de fondu
- **Slide** : Glissements (gauche, droite, haut, bas)
- **Zoom** : Grossissements/réductions
- **Pulse** : Effet d'impulsion
- **Bounce** : Effet rebond
- **Shake** : Secousse (erreurs)
- **Rotate** : Rotation continue (loader)

Classes disponibles :
```java
// Utilisation dans les contrôleurs
AnimationManager.fadeIn(node, 300).play();
AnimationManager.slideInFromLeft(node, 400, 50).play();
AnimationManager.pulse(button, 600).play();
```

## 📊 Structure Base de Données

### Tables Principales
- **Personnes** : Utilisateurs du système (coach, staff)
- **Joueurs** : Profils des joueurs (numéro, poste, statistiques)
- **Matchs** : Historique des rencontres
- **Entraînements** : Séances planifiées
- **Blessures** : Suivi médical
- **Compositions** : Équipes de match

## 🔧 Commandes Utiles

```powershell
# Compiler uniquement
mvn compile

# Exécuter les tests
mvn test

# Créer un package JAR
mvn package

# Nettoyer les fichiers générés
mvn clean

# Tout nettoyer + compiler + tester
mvn clean test

# Générer la documentation
mvn javadoc:javadoc

# Lancer avec mode debug
mvn -Ddebug javafx:run
```

## 📝 Fichiers de Journaux

Les journaux de l'application sont affichés dans la console :
- ✓ Messages de succès (vert)
- ✗ Messages d'erreur (rouge)
- ⚠ Messages d'avertissement (orange)

## 🐛 Dépannage

### Erreur : "Driver SQL Server non trouvé"
**Solution** : Vérifier que le jar JDBC SQL Server est téléchargé dans `~/.m2/repository/`
```powershell
mvn dependency:resolve
```

### Erreur : "Connexion à la base de données refusée"
**Solution** : 
1. Vérifier que SQL Server est en cours d'exécution
2. Confirmer les identifiants dans `DatabaseConnection.java`
3. Vérifier le nom du serveur et la base de données

### Erreur : "Ressource FXML non trouvée"
**Solution** : Vérifier que les fichiers `.fxml` sont dans `src/main/resources/views/`

### Application se ferme immédiatement
**Solution** : Vérifier la connexion database - elle doit être établie avant de charger l'interface

## 📚 Documentation Supplémentaire

- **JavaFX Guide** : https://openjfx.io/
- **SQL Server Docs** : https://learn.microsoft.com/sql/
- **Maven Guide** : https://maven.apache.org/guides/

## 👨‍💻 Développeur

**Projet** : FootCoach Manager v1.0.0  
**Date** : Décembre 2024  
**Statut** : ✅ Prêt pour Production

## 📞 Support

Pour toute question ou problème :
1. Vérifier ce README
2. Consulter les logs de la console
3. Vérifier la configuration database

---

**Bon courage! ⚽ Que l'application serve votre équipe!**
