-- ========================================
-- SCRIPT DE NETTOYAGE ET RÉINSERTION
-- ========================================
-- Exécutez ceci dans MySQL pour nettoyer et insérer les bonnes données

USE foot;

-- Supprimer les données existantes (dans l'ordre des dépendances)
TRUNCATE TABLE CompositionMatch;
TRUNCATE TABLE Participation;
TRUNCATE TABLE Entrainement;
TRUNCATE TABLE `Match`;
TRUNCATE TABLE Blessure;
TRUNCATE TABLE Joueur;
TRUNCATE TABLE Staff;
TRUNCATE TABLE Coach;
TRUNCATE TABLE Personne;

-- ========== RÉINSÉRER LES DONNÉES CORRECTEMENT ==========

-- Insérer les utilisateurs (Personne)
INSERT INTO Personne (idPersonne, nom, prenom, email, telephone, motDePasse, role, type, dateCreation) VALUES
('P001', 'Dupont', 'Jean', 'coach@footcoach.com', '0123456789', 'admin123', 'COACH', 'Coach', CURDATE()),
('P002', 'Martin', 'Marie', 'staff@footcoach.com', '0987654321', 'staff123', 'STAFF', 'Staff', CURDATE());

-- Insérer le coach
INSERT INTO Coach (idCoach, idPersonne, specialite, licenseCoach, anneesExperience) VALUES
('C001', 'P001', 'Attaque', 'AFC-1', 10);

-- Insérer le staff
INSERT INTO Staff (idStaff, idPersonne, fonction, departement) VALUES
('S001', 'P002', 'Préparateur physique', 'Médical');

-- Insérer les joueurs (CORRECTION: numéros UNIQUES!)
INSERT INTO Joueur (idJoueur, nom, prenom, age, poste, numero, forme, statut, dateNaissance) VALUES
('J001', 'Mbappé', 'Kylian', 24, 'Attaquant', 10, 9.0, 'Disponible', 619929600000),
('J002', 'Griezmann', 'Antoine', 32, 'Attaquant', 7, 8.5, 'Disponible', 500131200000),
('J003', 'Kanté', 'N''Golo', 33, 'Milieu', 13, 8.0, 'Disponible', 483369600000),
('J004', 'Varane', 'Raphaël', 30, 'Défenseur', 4, 7.5, 'Disponible', 551251200000),
('J005', 'Mandanda', 'Steve', 38, 'Gardien', 1, 6.5, 'Disponible', 319939200000);

-- Insérer un entraînement
INSERT INTO Entrainement (idEntrainement, dateEntrainement, heure, duree, lieu, type, theme, effectif, idCoach) VALUES
('E001', CURDATE(), '10:00:00', 90, 'Stade de France', 'Technique', 'Amélioration de la passe', 20, 'C001');

-- Insérer les participations aux entraînements
INSERT INTO Participation (idJoueur, idEntrainement, presence, performance) VALUES
('J001', 'E001', TRUE, 9),
('J002', 'E001', TRUE, 8),
('J003', 'E001', TRUE, 8),
('J004', 'E001', TRUE, 7),
('J005', 'E001', TRUE, 6);

-- Insérer un match
INSERT INTO `Match` (idMatch, dateMatch, heure, lieu, adversaire, statut, type, idCoach) VALUES
('M001', CURDATE() + INTERVAL 7 DAY, '20:00:00', 'Stade de France', 'Allemagne', 'Prévu', 'Amical', 'C001');

-- Insérer la composition du match
INSERT INTO CompositionMatch (idMatch, idJoueur, titulaire, posteJouEn, minutesJouees) VALUES
('M001', 'J001', TRUE, 'Attaquant', 90),
('M001', 'J002', TRUE, 'Attaquant', 90),
('M001', 'J003', TRUE, 'Milieu', 90),
('M001', 'J004', TRUE, 'Défenseur', 90),
('M001', 'J005', TRUE, 'Gardien', 90);

-- ========== VÉRIFICATIONS ==========
SELECT '✓ Nettoyage et réinsertion complète!' AS Message;
SELECT COUNT(*) AS NombreUtilisateurs FROM Personne;
SELECT COUNT(*) AS NombreJoueurs FROM Joueur;
SELECT COUNT(*) AS NombreEntrainements FROM Entrainement;
SELECT COUNT(*) AS NombreMatchs FROM `Match`;

-- Afficher les données insérées
SELECT '--- UTILISATEURS ---' AS '';
SELECT * FROM Personne;

SELECT '--- JOUEURS ---' AS '';
SELECT * FROM Joueur;

SELECT '--- ENTRAÎNEMENTS ---' AS '';
SELECT * FROM Entrainement;

SELECT '--- MATCHS ---' AS '';
SELECT * FROM `Match`;
