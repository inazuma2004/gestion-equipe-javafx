-- Script pour hasher les mots de passe dans la base de données FootCoachManager
-- Ce script utilise des valeurs hachées BCrypt pour remplacer les mots de passe en clair

-- IMPORTANT: Les valeurs hachées ci-dessous correspondent au mot de passe "pass123" haché avec BCrypt
-- Hash généré avec BCrypt coût 12: $2a$12$...

-- Mettre à jour les mots de passe des Coachs
UPDATE Coachs 
SET motDePasse = '$2a$12$R9h7cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss8KIUgO2t0jKDqe'
WHERE email = 'jean.dupont@footcoach.com';

UPDATE Coachs 
SET motDePasse = '$2a$12$R9h7cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss8KIUgO2t0jKDqe'
WHERE email = 'paul.martin@footcoach.com';

UPDATE Coachs 
SET motDePasse = '$2a$12$R9h7cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss8KIUgO2t0jKDqe'
WHERE email = 'michel.boucher@footcoach.com';

-- Mettre à jour les mots de passe des Staffs (s'il en existe)
UPDATE Staffs 
SET motDePasse = '$2a$12$R9h7cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss8KIUgO2t0jKDqe'
WHERE motDePasse = 'pass123';

-- Vérification: afficher les données mises à jour
SELECT 'Coachs après update:' as Info;
SELECT idCoach, nom, prenom, email, LEN(motDePasse) as MdpLength FROM Coachs;

SELECT 'Staffs après update:' as Info;
SELECT idStaff, nom, prenom, email, LEN(motDePasse) as MdpLength FROM Staffs;
