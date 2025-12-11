# 🛠️ GUIDE DE CORRECTION - MODIFICATIONS DÉTAILLÉES

## Format de ce document
Pour chaque fichier à corriger, vous trouverez:
- **Fichier:** Le chemin complet
- **Problème:** Description du problème
- **Avant:** Le code actuel (ERREUR)
- **Après:** Le code corrigé (CORRECT)
- **Temps:** Temps estimé pour la correction

---

## 1. MatchDAO.java

**Fichier:** `src/main/java/com/footcoach/dao/MatchDAO.java`

**Problème:** Les noms de colonnes n'existent pas en SQL
- `date` doit être `dateMatch`
- `scoreEquipe` doit être `buts_pour`
- `scoreAdversaire` doit être `buts_contre`

**Temps estimé:** 3 minutes

### Correction 1.1 - Méthode create()

**Avant (Ligne 23-31):**
```java
@Override
public void create(Match match) {
    String query = "INSERT INTO Matchs (idMatch, date, heure, adversaire, scoreEquipe, scoreAdversaire, statut, lieu) " +
                  "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    
    try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
        pstmt.setString(1, match.getIdMatch());
        pstmt.setDate(2, Date.valueOf(match.getDate()));
        pstmt.setTime(3, Time.valueOf(match.getHeure()));
        pstmt.setString(4, match.getAdversaire());
        pstmt.setInt(5, match.getScoreEquipe());
        pstmt.setInt(6, match.getScoreAdversaire());
        pstmt.setString(7, match.getStatut());
        pstmt.setString(8, match.getLieu());
```

**Après (Corrigé):**
```java
@Override
public void create(Match match) {
    String query = "INSERT INTO `Match` (idMatch, dateMatch, heure, adversaire, buts_pour, buts_contre, statut, lieu) " +
                  "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    
    try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
        pstmt.setString(1, match.getIdMatch());
        pstmt.setDate(2, Date.valueOf(match.getDate()));
        pstmt.setTime(3, Time.valueOf(match.getHeure()));
        pstmt.setString(4, match.getAdversaire());
        pstmt.setInt(5, match.getScoreEquipe());
        pstmt.setInt(6, match.getScoreAdversaire());
        pstmt.setString(7, match.getStatut());
        pstmt.setString(8, match.getLieu());
```

**⚠️ Attention:** Remarquez le changement:
- `Matchs` → `` `Match` `` (avec backticks car c'est un mot réservé SQL)
- `date` → `dateMatch`
- `scoreEquipe` → `buts_pour`
- `scoreAdversaire` → `buts_contre`

---

### Correction 1.2 - Méthode update()

**Avant (Ligne 72-78):**
```java
@Override
public void update(Match match) {
    String query = "UPDATE Matchs SET date = ?, heure = ?, adversaire = ?, scoreEquipe = ?, " +
                  "scoreAdversaire = ?, statut = ?, lieu = ? WHERE idMatch = ?";
    
    try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
        pstmt.setDate(1, Date.valueOf(match.getDate()));
        pstmt.setTime(2, Time.valueOf(match.getHeure()));
        pstmt.setString(3, match.getAdversaire());
        pstmt.setInt(4, match.getScoreEquipe());
        pstmt.setInt(5, match.getScoreAdversaire());
```

**Après (Corrigé):**
```java
@Override
public void update(Match match) {
    String query = "UPDATE `Match` SET dateMatch = ?, heure = ?, adversaire = ?, buts_pour = ?, " +
                  "buts_contre = ?, statut = ?, lieu = ? WHERE idMatch = ?";
    
    try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
        pstmt.setDate(1, Date.valueOf(match.getDate()));
        pstmt.setTime(2, Time.valueOf(match.getHeure()));
        pstmt.setString(3, match.getAdversaire());
        pstmt.setInt(4, match.getScoreEquipe());
        pstmt.setInt(5, match.getScoreAdversaire());
```

---

### Correction 1.3 - Méthode mapResultSetToMatch()

**Avant (Ligne 175-182):**
```java
private Match mapResultSetToMatch(ResultSet rs) throws SQLException {
    Match match = new Match();
    match.setIdMatch(rs.getString("idMatch"));
    match.setDate(rs.getDate("date").toLocalDate());
    match.setHeure(rs.getTime("heure").toLocalTime());
    match.setAdversaire(rs.getString("adversaire"));
    match.setScoreEquipe(rs.getInt("scoreEquipe"));
    match.setScoreAdversaire(rs.getInt("scoreAdversaire"));
```

**Après (Corrigé):**
```java
private Match mapResultSetToMatch(ResultSet rs) throws SQLException {
    Match match = new Match();
    match.setIdMatch(rs.getString("idMatch"));
    match.setDate(rs.getDate("dateMatch").toLocalDate());
    match.setHeure(rs.getTime("heure").toLocalTime());
    match.setAdversaire(rs.getString("adversaire"));
    match.setScoreEquipe(rs.getInt("buts_pour"));
    match.setScoreAdversaire(rs.getInt("buts_contre"));
```

---

## 2. EntrainementDAO.java

**Fichier:** `src/main/java/com/footcoach/dao/EntrainementDAO.java`

**Problèmes:**
1. La colonne `date` doit être `dateEntrainement`
2. La table `Entrainement_Joueurs` doit être `Participation`
3. Les colonnes `description` et `statut` n'existent pas en SQL

**Temps estimé:** 10 minutes

### Correction 2.1 - Méthode create()

**Avant (Ligne 20-31):**
```java
@Override
public void create(Entrainement entrainement) {
    String query = "INSERT INTO Entrainements (idEntrainement, date, heure, type, duree, lieu, description, statut) " +
                  "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    
    try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
        pstmt.setString(1, entrainement.getIdEntrainement());
        pstmt.setDate(2, Date.valueOf(entrainement.getDate()));
        pstmt.setTime(3, Time.valueOf(entrainement.getHeure()));
        pstmt.setString(4, entrainement.getType());
        pstmt.setInt(5, entrainement.getDuree());
        pstmt.setString(6, entrainement.getLieu());
        pstmt.setString(7, entrainement.getDescription());
        pstmt.setString(8, entrainement.getStatut());
```

**Après (Corrigé):**
```java
@Override
public void create(Entrainement entrainement) {
    String query = "INSERT INTO Entrainement (idEntrainement, dateEntrainement, heure, type, duree, lieu, theme, notes) " +
                  "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    
    try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
        pstmt.setString(1, entrainement.getIdEntrainement());
        pstmt.setDate(2, Date.valueOf(entrainement.getDate()));
        pstmt.setTime(3, Time.valueOf(entrainement.getHeure()));
        pstmt.setString(4, entrainement.getType());
        pstmt.setInt(5, entrainement.getDuree());
        pstmt.setString(6, entrainement.getLieu());
        pstmt.setString(7, entrainement.getDescription());
        pstmt.setString(8, entrainement.getDescription());  // Utiliser description pour notes
```

**Note:** Le SQL utilise `theme` et `notes`, mais le Model n'a que `description`. 
Pour l'instant, on utilise `description` pour les deux.

---

### Correction 2.2 - Méthode update()

**Avant (Ligne 72-80):**
```java
@Override
public void update(Entrainement entrainement) {
    String query = "UPDATE Entrainements SET date = ?, heure = ?, type = ?, duree = ?, " +
                  "lieu = ?, description = ?, statut = ? WHERE idEntrainement = ?";
    
    try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
        pstmt.setDate(1, Date.valueOf(entrainement.getDate()));
        pstmt.setTime(2, Time.valueOf(entrainement.getHeure()));
        pstmt.setString(3, entrainement.getType());
        pstmt.setInt(4, entrainement.getDuree());
        pstmt.setString(5, entrainement.getLieu());
        pstmt.setString(6, entrainement.getDescription());
        pstmt.setString(7, entrainement.getStatut());
```

**Après (Corrigé):**
```java
@Override
public void update(Entrainement entrainement) {
    String query = "UPDATE Entrainement SET dateEntrainement = ?, heure = ?, type = ?, duree = ?, " +
                  "lieu = ?, theme = ?, notes = ? WHERE idEntrainement = ?";
    
    try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
        pstmt.setDate(1, Date.valueOf(entrainement.getDate()));
        pstmt.setTime(2, Time.valueOf(entrainement.getHeure()));
        pstmt.setString(3, entrainement.getType());
        pstmt.setInt(4, entrainement.getDuree());
        pstmt.setString(5, entrainement.getLieu());
        pstmt.setString(6, entrainement.getDescription());
        pstmt.setString(7, entrainement.getDescription());  // Utiliser description pour notes
```

---

### Correction 2.3 - Méthode delete()

**Avant (Ligne 109-119):**
```java
@Override
public void delete(String id) {
    String queryDeleteParticipants = "DELETE FROM Entrainement_Joueurs WHERE idEntrainement = ?";
    String queryDelete = "DELETE FROM Entrainements WHERE idEntrainement = ?";
    
    try (PreparedStatement pstmt1 = dbConnection.getConnection().prepareStatement(queryDeleteParticipants)) {
        pstmt1.setString(1, id);
        pstmt1.executeUpdate();
        
        try (PreparedStatement pstmt2 = dbConnection.getConnection().prepareStatement(queryDelete)) {
            pstmt2.setString(1, id);
            pstmt2.executeUpdate();
```

**Après (Corrigé):**
```java
@Override
public void delete(String id) {
    String queryDeleteParticipants = "DELETE FROM Participation WHERE idEntrainement = ?";
    String queryDelete = "DELETE FROM Entrainement WHERE idEntrainement = ?";
    
    try (PreparedStatement pstmt1 = dbConnection.getConnection().prepareStatement(queryDeleteParticipants)) {
        pstmt1.setString(1, id);
        pstmt1.executeUpdate();
        
        try (PreparedStatement pstmt2 = dbConnection.getConnection().prepareStatement(queryDelete)) {
            pstmt2.setString(1, id);
            pstmt2.executeUpdate();
```

---

### Correction 2.4 - Méthode ajouterParticipant()

**Avant (Ligne 130-137):**
```java
public void ajouterParticipant(String idEntrainement, String idJoueur) {
    String query = "INSERT INTO Entrainement_Joueurs (idEntrainement, idJoueur) VALUES (?, ?)";
    
    try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
        pstmt.setString(1, idEntrainement);
        pstmt.setString(2, idJoueur);
        pstmt.executeUpdate();
```

**Après (Corrigé):**
```java
public void ajouterParticipant(String idEntrainement, String idJoueur) {
    String query = "INSERT INTO Participation (idJoueur, idEntrainement, presence, performance) VALUES (?, ?, ?, ?)";
    
    try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
        pstmt.setString(1, idJoueur);
        pstmt.setString(2, idEntrainement);
        pstmt.setBoolean(3, true);  // presence = TRUE par défaut
        pstmt.setInt(4, 5);         // performance = 5 par défaut
        pstmt.executeUpdate();
```

---

### Correction 2.5 - Méthode getParticipants()

**Avant (Ligne 145-159):**
```java
public List<Joueur> getParticipants(String idEntrainement) {
    String query = "SELECT j.* FROM Joueurs j " +
                  "INNER JOIN Entrainement_Joueurs ej ON j.idJoueur = ej.idJoueur " +
                  "WHERE ej.idEntrainement = ?";
```

**Après (Corrigé):**
```java
public List<Joueur> getParticipants(String idEntrainement) {
    String query = "SELECT j.* FROM Joueurs j " +
                  "INNER JOIN Participation p ON j.idJoueur = p.idJoueur " +
                  "WHERE p.idEntrainement = ?";
```

---

### Correction 2.6 - Méthode mapResultSetToEntrainement()

**Avant (Ligne 167-176):**
```java
private Entrainement mapResultSetToEntrainement(ResultSet rs) throws SQLException {
    Entrainement entrainement = new Entrainement();
    entrainement.setIdEntrainement(rs.getString("idEntrainement"));
    entrainement.setDate(rs.getDate("date").toLocalDate());
    entrainement.setHeure(rs.getTime("heure").toLocalTime());
    entrainement.setType(rs.getString("type"));
    entrainement.setDuree(rs.getInt("duree"));
    entrainement.setLieu(rs.getString("lieu"));
    entrainement.setDescription(rs.getString("description"));
    entrainement.setStatut(rs.getString("statut"));
```

**Après (Corrigé):**
```java
private Entrainement mapResultSetToEntrainement(ResultSet rs) throws SQLException {
    Entrainement entrainement = new Entrainement();
    entrainement.setIdEntrainement(rs.getString("idEntrainement"));
    entrainement.setDate(rs.getDate("dateEntrainement").toLocalDate());
    entrainement.setHeure(rs.getTime("heure").toLocalTime());
    entrainement.setType(rs.getString("type"));
    entrainement.setDuree(rs.getInt("duree"));
    entrainement.setLieu(rs.getString("lieu"));
    // Utiliser 'theme' au lieu de 'description'
    String theme = rs.getString("theme");
    entrainement.setDescription(theme != null ? theme : "");
    // Ignorer 'statut' car il n'existe pas en SQL
    entrainement.setStatut("Planifié");  // Valeur par défaut
```

---

## 3. PersonneDAO.java

**Fichier:** `src/main/java/com/footcoach/dao/PersonneDAO.java`

**Problème:** Noms de tables invalides:
- `Coachs` doit être `Coach`
- `Staffs` doit être `Staff`

**Temps estimé:** 2 minutes

### Correction 3.1 - Méthode getCoachById()

**Avant (Ligne 161-163):**
```java
public Coach getCoachById(String id) {
    String query = "SELECT * FROM Coachs WHERE idCoach = ?";
    
    try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
```

**Après (Corrigé):**
```java
public Coach getCoachById(String id) {
    String query = "SELECT * FROM Coach WHERE idCoach = ?";
    
    try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
```

---

### Correction 3.2 - Méthode getStaffById()

**Avant (Ligne 176-178):**
```java
public Staff getStaffById(String id) {
    String query = "SELECT * FROM Staffs WHERE idStaff = ?";
    
    try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
```

**Après (Corrigé):**
```java
public Staff getStaffById(String id) {
    String query = "SELECT * FROM Staff WHERE idStaff = ?";
    
    try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
```

---

## 4. Staff.java - Model

**Fichier:** `src/main/java/com/footcoach/models/Staff.java`

**Problème:** Attribut `departement` manquant

**Temps estimé:** 3 minutes

### Correction 4.1 - Ajouter l'attribut

**Avant (Ligne 10-13):**
```java
public class Staff extends Personne {
    
    private String idStaff;
    private String role; // Médecin, Kinésithérapeute, Analyste, etc.
    private String specialite;
```

**Après (Corrigé):**
```java
public class Staff extends Personne {
    
    private String idStaff;
    private String role; // Médecin, Kinésithérapeute, Analyste, etc.
    private String specialite;
    private String departement;
```

### Correction 4.2 - Ajouter getter et setter

**Ajouter à la fin des getters/setters (avant le toString):**
```java
public String getDepartement() {
    return departement;
}

public void setDepartement(String departement) {
    this.departement = departement;
}
```

---

## 5. Match.java - Model

**Fichier:** `src/main/java/com/footcoach/models/Match.java`

**Problème:** Attributs `notes` et `type` manquants

**Temps estimé:** 3 minutes

### Correction 5.1 - Ajouter les attributs

**Avant (Ligne 15-22):**
```java
private String idMatch;
private LocalDate date;
private LocalTime heure;
private String adversaire;
private int scoreEquipe;
private int scoreAdversaire;
private String statut; // Prévu, En cours, Terminé
private String lieu;
```

**Après (Corrigé):**
```java
private String idMatch;
private LocalDate date;
private LocalTime heure;
private String adversaire;
private int scoreEquipe;
private int scoreAdversaire;
private String statut; // Prévu, En cours, Terminé
private String lieu;
private String notes;
private String type;
```

### Correction 5.2 - Ajouter getters et setters

**Ajouter avant le dernier `}`:**
```java
public String getNotes() {
    return notes;
}

public void setNotes(String notes) {
    this.notes = notes;
}

public String getType() {
    return type;
}

public void setType(String type) {
    this.type = type;
}
```

---

## 6. Entrainement.java - Model (Optionnel - pour cohérence)

**Fichier:** `src/main/java/com/footcoach/models/Entrainement.java`

**Problème:** Attributs manquants: `theme`, `effectif`, `notes`

**Temps estimé:** 5 minutes

### Correction 6.1 - Ajouter les attributs

**Avant (Ligne 14-22):**
```java
private String idEntrainement;
private LocalDate date;
private LocalTime heure;
private String type; // Technique, Tactique, Physique, Récupération
private int duree; // En minutes
private String lieu;
private Coach coach;
private List<Joueur> participants;
private String description;
private String statut; // Planifié, Effectué, Annulé
```

**Après (Corrigé):**
```java
private String idEntrainement;
private LocalDate date;
private LocalTime heure;
private String type; // Technique, Tactique, Physique, Récupération
private int duree; // En minutes
private String lieu;
private Coach coach;
private List<Joueur> participants;
private String description;
private String statut; // Planifié, Effectué, Annulé
private String theme;   // Nouveau
private int effectif;   // Nouveau
private String notes;   // Nouveau
```

### Correction 6.2 - Ajouter getters et setters

**Ajouter avant le dernier `}`:**
```java
public String getTheme() {
    return theme;
}

public void setTheme(String theme) {
    this.theme = theme;
}

public int getEffectif() {
    return effectif;
}

public void setEffectif(int effectif) {
    this.effectif = effectif;
}

public String getNotes() {
    return notes;
}

public void setNotes(String notes) {
    this.notes = notes;
}
```

---

## 📋 CHECKLIST DE VÉRIFICATION

Après chaque correction, vérifiez que:

- [ ] **MatchDAO.java**
  - [ ] Ligne 23: `dateMatch` au lieu de `date`
  - [ ] Ligne 23: `buts_pour` et `buts_contre`
  - [ ] Ligne 72: UPDATE utilise les bons noms
  - [ ] Ligne 175: mapResultSet utilise les bons noms

- [ ] **EntrainementDAO.java**
  - [ ] Ligne 20: `dateEntrainement` au lieu de `date`
  - [ ] Ligne 20: `Participation` au lieu de `Entrainement_Joueurs`
  - [ ] Ligne 110: DELETE utilise `Participation`
  - [ ] Ligne 131: INSERT utilise `Participation`
  - [ ] Ligne 147: JOIN utilise `Participation`

- [ ] **PersonneDAO.java**
  - [ ] Ligne 161: `Coach` au lieu de `Coachs`
  - [ ] Ligne 176: `Staff` au lieu de `Staffs`

- [ ] **Models**
  - [ ] Staff: Ajout de `departement`
  - [ ] Match: Ajout de `notes` et `type`
  - [ ] Entrainement: Ajout de `theme`, `effectif`, `notes`

---

## ⏱️ TEMPS TOTAL ESTIMÉ

- MatchDAO: 3 minutes
- EntrainementDAO: 10 minutes
- PersonneDAO: 2 minutes
- Staff Model: 3 minutes
- Match Model: 3 minutes
- Entrainement Model: 5 minutes (optionnel)

**Total: ~26 minutes (20 minutes si vous skippez Entrainement)**

---

## ✅ APRÈS LES CORRECTIONS

Une fois toutes les modifications appliquées:
1. Compilez le projet: `mvn clean compile`
2. Testez les DAO: Vérifiez qu'aucune erreur SQL ne survient
3. Testez l'application: Créez/modifiez des Match et Entrainement

---

**Bon courage! 💪**
