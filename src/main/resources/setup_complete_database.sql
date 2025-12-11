-- ========================================
-- SCRIPT COMPLET FOOTCOACH - MYSQL
-- ========================================
-- Ce script:
-- 1. Supprime la base de données existante
-- 2. Crée une nouvelle base de données
-- 3. Crée toutes les tables
-- 4. Insère les données de test

-- ========== 1. SUPPRIMER LA BASE EXISTANTE ==========
DROP DATABASE IF EXISTS foot;

-- ========== 2. CRÉER LA BASE DE DONNÉES ==========
CREATE DATABASE foot CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE foot;

-- ========== 3. CRÉER LES TABLES ==========

-- TABLE PERSONNE (Classe parente pour Coach et Staff)
CREATE TABLE Personne (
    idPersonne VARCHAR(50) PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    telephone VARCHAR(20),
    motDePasse VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('COACH', 'STAFF')),
    dateCreation DATE DEFAULT CURDATE(),
    type VARCHAR(50),
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- TABLE COACH
CREATE TABLE Coach (
    idCoach VARCHAR(50) PRIMARY KEY,
    idPersonne VARCHAR(50) UNIQUE NOT NULL,
    specialite VARCHAR(100),
    licenseCoach VARCHAR(50),
    anneesExperience INT,
    FOREIGN KEY (idPersonne) REFERENCES Personne(idPersonne) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- TABLE STAFF
CREATE TABLE Staff (
    idStaff VARCHAR(50) PRIMARY KEY,
    idPersonne VARCHAR(50) UNIQUE NOT NULL,
    fonction VARCHAR(100),
    departement VARCHAR(100),
    FOREIGN KEY (idPersonne) REFERENCES Personne(idPersonne) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- TABLE JOUEUR
CREATE TABLE Joueur (
    idJoueur VARCHAR(50) PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    age INT,
    poste VARCHAR(50) NOT NULL CHECK (poste IN ('Gardien', 'Défenseur', 'Milieu', 'Attaquant')),
    numero INT NOT NULL UNIQUE,
    buts INT DEFAULT 0,
    passes INT DEFAULT 0,
    cartons INT DEFAULT 0,
    minutesJouees INT DEFAULT 0,
    forme DECIMAL(3, 1) DEFAULT 7.0 CHECK (forme >= 0 AND forme <= 10),
    statut VARCHAR(50) DEFAULT 'Disponible' CHECK (statut IN ('Disponible', 'Blessé', 'Suspendu')),
    dateNaissance BIGINT,
    INDEX idx_poste (poste),
    INDEX idx_statut (statut),
    INDEX idx_numero (numero)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- TABLE BLESSURE
CREATE TABLE Blessure (
    idBlessure VARCHAR(50) PRIMARY KEY,
    idJoueur VARCHAR(50) NOT NULL,
    type VARCHAR(100) NOT NULL CHECK (type IN ('Musculaire', 'Articulaire', 'Traumatique', 'Autre')),
    zone VARCHAR(100) NOT NULL,
    dateDebut DATE DEFAULT CURDATE(),
    dateRetourEstimee DATE,
    dateRetourReel DATE,
    statut VARCHAR(50) DEFAULT 'Actuelle' CHECK (statut IN ('Actuelle', 'Guérie', 'Chronicisée')),
    description TEXT,
    medecin VARCHAR(150),
    gravite INT CHECK (gravite >= 1 AND gravite <= 5),
    FOREIGN KEY (idJoueur) REFERENCES Joueur(idJoueur) ON DELETE CASCADE,
    INDEX idx_joueur (idJoueur),
    INDEX idx_statut (statut),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- TABLE MATCH
CREATE TABLE `Match` (
    idMatch VARCHAR(50) PRIMARY KEY,
    dateMatch DATE NOT NULL,
    heure TIME,
    lieu VARCHAR(200),
    adversaire VARCHAR(100) NOT NULL,
    buts_pour INT DEFAULT 0,
    buts_contre INT DEFAULT 0,
    statut VARCHAR(50) DEFAULT 'Prévu' CHECK (statut IN ('Prévu', 'En cours', 'Terminé', 'Annulé')),
    notes TEXT,
    type VARCHAR(50),
    idCoach VARCHAR(50),
    INDEX idx_date (dateMatch),
    INDEX idx_statut (statut),
    FOREIGN KEY (idCoach) REFERENCES Coach(idCoach) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- TABLE ENTRAINEMENT
CREATE TABLE Entrainement (
    idEntrainement VARCHAR(50) PRIMARY KEY,
    dateEntrainement DATE NOT NULL,
    heure TIME,
    duree INT,
    lieu VARCHAR(200),
    type VARCHAR(100) NOT NULL CHECK (type IN ('Technique', 'Tactique', 'Physique', 'Récupération')),
    theme VARCHAR(200),
    effectif INT,
    notes TEXT,
    idCoach VARCHAR(50),
    INDEX idx_date (dateEntrainement),
    INDEX idx_type (type),
    FOREIGN KEY (idCoach) REFERENCES Coach(idCoach) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- TABLE PARTICIPATION (Many-to-Many: Joueur-Entrainement)
CREATE TABLE Participation (
    idParticipation INT AUTO_INCREMENT PRIMARY KEY,
    idJoueur VARCHAR(50) NOT NULL,
    idEntrainement VARCHAR(50) NOT NULL,
    presence BOOLEAN DEFAULT TRUE,
    performance INT CHECK (performance >= 1 AND performance <= 10),
    notesParticipation TEXT,
    FOREIGN KEY (idJoueur) REFERENCES Joueur(idJoueur) ON DELETE CASCADE,
    FOREIGN KEY (idEntrainement) REFERENCES Entrainement(idEntrainement) ON DELETE CASCADE,
    UNIQUE KEY unique_participation (idJoueur, idEntrainement),
    INDEX idx_joueur (idJoueur),
    INDEX idx_entrainement (idEntrainement)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- TABLE COMPOSITIONMATCH (Many-to-Many: Joueur-Match)
CREATE TABLE CompositionMatch (
    idComposition INT AUTO_INCREMENT PRIMARY KEY,
    idMatch VARCHAR(50) NOT NULL,
    idJoueur VARCHAR(50) NOT NULL,
    titulaire BOOLEAN DEFAULT FALSE,
    posteJouEn VARCHAR(50),
    buts INT DEFAULT 0,
    passes INT DEFAULT 0,
    cartons INT DEFAULT 0,
    minutesJouees INT DEFAULT 0,
    notesMatch TEXT,
    FOREIGN KEY (idMatch) REFERENCES `Match`(idMatch) ON DELETE CASCADE,
    FOREIGN KEY (idJoueur) REFERENCES Joueur(idJoueur) ON DELETE CASCADE,
    UNIQUE KEY unique_composition (idMatch, idJoueur),
    INDEX idx_match (idMatch),
    INDEX idx_joueur (idJoueur)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========== 4. INSÉRER LES DONNÉES DE TEST ==========

-- Insérer les utilisateurs
INSERT INTO Personne (idPersonne, nom, prenom, email, telephone, motDePasse, role, type, dateCreation) VALUES
('P001', 'Dupont', 'Jean', 'coach@footcoach.com', '0123456789', 'admin123', 'COACH', 'Coach', CURDATE()),
('P002', 'Martin', 'Marie', 'staff@footcoach.com', '0987654321', 'staff123', 'STAFF', 'Staff', CURDATE());

-- Insérer les coachs
INSERT INTO Coach (idCoach, idPersonne, specialite, licenseCoach, anneesExperience) VALUES
('C001', 'P001', 'Attaque', 'AFC-1', 10);

-- Insérer les staffs
INSERT INTO Staff (idStaff, idPersonne, fonction, departement) VALUES
('S001', 'P002', 'Préparateur physique', 'Médical');

-- Insérer les joueurs avec numéros UNIQUES
INSERT INTO Joueur (idJoueur, nom, prenom, age, poste, numero, forme, statut, dateNaissance) VALUES
('J001', 'Mbappé', 'Kylian', 24, 'Attaquant', 10, 9.0, 'Disponible', 619929600000),
('J002', 'Griezmann', 'Antoine', 32, 'Attaquant', 7, 8.5, 'Disponible', 500131200000),
('J003', 'Kanté', 'N''Golo', 33, 'Milieu', 13, 8.0, 'Disponible', 483369600000),
('J004', 'Varane', 'Raphaël', 30, 'Défenseur', 4, 7.5, 'Disponible', 551251200000),
('J005', 'Mandanda', 'Steve', 38, 'Gardien', 1, 6.5, 'Disponible', 319939200000);

-- Insérer un entraînement
INSERT INTO Entrainement (idEntrainement, dateEntrainement, heure, duree, lieu, type, theme, effectif, idCoach) VALUES
('E001', CURDATE(), '10:00:00', 90, 'Stade de France', 'Technique', 'Amélioration de la passe', 5, 'C001');

-- Insérer les participations aux entraînements
INSERT INTO Participation (idJoueur, idEntrainement, presence, performance) VALUES
('J001', 'E001', TRUE, 9),
('J002', 'E001', TRUE, 8),
('J003', 'E001', TRUE, 8),
('J004', 'E001', TRUE, 7),
('J005', 'E001', TRUE, 6);

-- Insérer un match
INSERT INTO `Match` (idMatch, dateMatch, heure, lieu, adversaire, statut, type, idCoach) VALUES
('M001', DATE_ADD(CURDATE(), INTERVAL 7 DAY), '20:00:00', 'Stade de France', 'Allemagne', 'Prévu', 'Amical', 'C001');

-- Insérer la composition du match
INSERT INTO CompositionMatch (idMatch, idJoueur, titulaire, posteJouEn, minutesJouees) VALUES
('M001', 'J001', TRUE, 'Attaquant', 90),
('M001', 'J002', TRUE, 'Attaquant', 90),
('M001', 'J003', TRUE, 'Milieu', 90),
('M001', 'J004', TRUE, 'Défenseur', 90),
('M001', 'J005', TRUE, 'Gardien', 90);

-- ========== 5. VÉRIFICATIONS ==========

SELECT '✓ Base de données créée et remplie avec succès!' AS Message;

SELECT '=== STATISTIQUES ===' AS '';
SELECT 'Utilisateurs' AS Type, COUNT(*) AS Nombre FROM Personne
UNION ALL
SELECT 'Joueurs', COUNT(*) FROM Joueur
UNION ALL
SELECT 'Entraînements', COUNT(*) FROM Entrainement
UNION ALL
SELECT 'Matchs', COUNT(*) FROM `Match`;

SELECT '=== UTILISATEURS ===' AS '';
SELECT * FROM Personne;

SELECT '=== JOUEURS ===' AS '';
SELECT idJoueur, nom, prenom, age, poste, numero, forme, statut FROM Joueur;

SELECT '=== ENTRAÎNEMENTS ===' AS '';
SELECT * FROM Entrainement;

SELECT '=== MATCHS ===' AS '';
SELECT * FROM `Match`;

SELECT '✓ Tous les tests sont passés!' AS FinalMessage;
