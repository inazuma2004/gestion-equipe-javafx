-- ========================================
-- BASE DE DONNÉES FOOTCOACH - MYSQL
-- ========================================
-- Script de création complet pour MySQL
-- À exécuter dans phpmyadmin de XAMPP

-- Créer la base de données
CREATE DATABASE IF NOT EXISTS foot CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE foot;

-- ========== TABLE PERSONNE ==========
-- Classe parente pour Coach et Staff
CREATE TABLE IF NOT EXISTS Personne (
    idPersonne VARCHAR(50) PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    telephone VARCHAR(20),
    motDePasse VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('COACH', 'STAFF')),
    dateCreation DATE DEFAULT CURDATE(),
    type VARCHAR(50),  -- Coach ou Staff (pour l'héritage)
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========== TABLE COACH (hérite de Personne) ==========
CREATE TABLE IF NOT EXISTS Coach (
    idCoach VARCHAR(50) PRIMARY KEY,
    idPersonne VARCHAR(50) UNIQUE NOT NULL,
    specialite VARCHAR(100),
    licenseCoach VARCHAR(50),
    anneesExperience INT,
    FOREIGN KEY (idPersonne) REFERENCES Personne(idPersonne) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========== TABLE STAFF (hérite de Personne) ==========
CREATE TABLE IF NOT EXISTS Staff (
    idStaff VARCHAR(50) PRIMARY KEY,
    idPersonne VARCHAR(50) UNIQUE NOT NULL,
    fonction VARCHAR(100),
    departement VARCHAR(100),
    FOREIGN KEY (idPersonne) REFERENCES Personne(idPersonne) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========== TABLE JOUEURS ==========
CREATE TABLE IF NOT EXISTS Joueurs (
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

-- ========== TABLE BLESSURES ==========
CREATE TABLE IF NOT EXISTS Blessures (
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
    FOREIGN KEY (idJoueur) REFERENCES Joueurs(idJoueur) ON DELETE CASCADE,
    INDEX idx_joueur (idJoueur),
    INDEX idx_statut (statut),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========== TABLE MATCHS ==========
CREATE TABLE IF NOT EXISTS Matchs (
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

-- ========== TABLE ENTRAINEMENTS ==========
CREATE TABLE IF NOT EXISTS Entrainements (
    idEntrainement VARCHAR(50) PRIMARY KEY,
    dateEntrainement DATE NOT NULL,
    heure TIME,
    duree INT,  -- durée en minutes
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

-- ========== TABLE PARTICIPATION (Many-to-Many: Joueurs-Entrainements) ==========
CREATE TABLE IF NOT EXISTS Participation (
    idParticipation INT AUTO_INCREMENT PRIMARY KEY,
    idJoueur VARCHAR(50) NOT NULL,
    idEntrainement VARCHAR(50) NOT NULL,
    presence BOOLEAN DEFAULT TRUE,
    performance INT CHECK (performance >= 1 AND performance <= 10),
    notesParticipation TEXT,
    FOREIGN KEY (idJoueur) REFERENCES Joueurs(idJoueur) ON DELETE CASCADE,
    FOREIGN KEY (idEntrainement) REFERENCES Entrainements(idEntrainement) ON DELETE CASCADE,
    UNIQUE KEY unique_participation (idJoueur, idEntrainement),
    INDEX idx_joueur (idJoueur),
    INDEX idx_entrainement (idEntrainement)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========== TABLE COMPOSITIONMATCH (Many-to-Many: Joueurs-Matchs) ==========
CREATE TABLE IF NOT EXISTS CompositionMatch (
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
    FOREIGN KEY (idMatch) REFERENCES Matchs(idMatch) ON DELETE CASCADE,
    FOREIGN KEY (idJoueur) REFERENCES Joueurs(idJoueur) ON DELETE CASCADE,
    UNIQUE KEY unique_composition (idMatch, idJoueur),
    INDEX idx_match (idMatch),
    INDEX idx_joueur (idJoueur)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========== INDEXS ADDITIONNELS ==========
CREATE INDEX idx_personnes_email ON Personne(email);
CREATE INDEX idx_joueurs_numero ON Joueurs(numero);
CREATE INDEX idx_match_date ON Matchs(dateMatch);
CREATE INDEX idx_entrainement_date ON Entrainements(dateEntrainement);

-- ========== INSERT DE DONNÉES DE TEST ==========

-- Créer des comptes utilisateurs (Coach et Staff)
INSERT INTO Personne (idPersonne, nom, prenom, email, telephone, motDePasse, role, type, dateCreation) VALUES
('P001', 'Dupont', 'Jean', 'coach@footcoach.com', '0123456789', 'admin123', 'COACH', 'Coach', CURDATE()),
('P002', 'Martin', 'Marie', 'staff@footcoach.com', '0987654321', 'staff123', 'STAFF', 'Staff', CURDATE());

-- Créer des coachs
INSERT INTO Coach (idCoach, idPersonne, specialite, licenseCoach, anneesExperience) VALUES
('C001', 'P001', 'Attaque', 'AFC-1', 10);

-- Créer des staffs
INSERT INTO Staff (idStaff, idPersonne, fonction, departement) VALUES
('S001', 'P002', 'Préparateur physique', 'Médical');

-- Créer des joueurs
INSERT INTO Joueurs (idJoueur, nom, prenom, age, poste, numero, forme, statut, dateNaissance) VALUES
('J001', 'Mbappé', 'Kylian', 24, 'Attaquant', 10, 9.0, 'Disponible', 619929600000),
('J002', 'Griezmann', 'Antoine', 32, 'Attaquant', 7, 8.5, 'Disponible', 500131200000),
('J003', 'Kanté', 'N''Golo', 33, 'Milieu', 13, 8.0, 'Disponible', 483369600000),
('J004', 'Varane', 'Raphaël', 30, 'Défenseur', 4, 7.5, 'Disponible', 551251200000),
('J005', 'Mandanda', 'Steve', 38, 'Gardien', 1, 6.5, 'Disponible', 319939200000);

-- Créer un entraînement
INSERT INTO Entrainements (idEntrainement, dateEntrainement, heure, duree, lieu, type, theme, effectif, idCoach) VALUES
('E001', CURDATE(), '10:00:00', 90, 'Stade de France', 'Technique', 'Amélioration de la passe', 20, 'C001');

-- Enregistrer les participations
INSERT INTO Participation (idJoueur, idEntrainement, presence, performance) VALUES
('J001', 'E001', TRUE, 9),
('J002', 'E001', TRUE, 8),
('J003', 'E001', TRUE, 8),
('J004', 'E001', TRUE, 7),
('J005', 'E001', TRUE, 6);

-- Créer un match
INSERT INTO Matchs (idMatch, dateMatch, heure, lieu, adversaire, statut, type, idCoach) VALUES
('M001', CURDATE() + INTERVAL 7 DAY, '20:00:00', 'Stade de France', 'Allemagne', 'Prévu', 'Amical', 'C001');

-- Composition du match
INSERT INTO CompositionMatch (idMatch, idJoueur, titulaire, posteJouEn, minutesJouees) VALUES
('M001', 'J001', TRUE, 'Attaquant', 90),
('M001', 'J002', TRUE, 'Attaquant', 90),
('M001', 'J003', TRUE, 'Milieu', 90),
('M001', 'J004', TRUE, 'Défenseur', 90),
('M001', 'J005', TRUE, 'Gardien', 90);

-- ========== VÉRIFICATIONS ==========
SELECT '✓ Base de données créée avec succès' AS Message;
SELECT COUNT(*) AS NombreUtilisateurs FROM Personne;
SELECT COUNT(*) AS NombreJoueurs FROM Joueurs;
SELECT COUNT(*) AS NombreMatchs FROM Matchs;
