-- ============================================
-- DIAGNOSTIC COMPLET DES MOTS DE PASSE
-- ============================================
-- Ce script vérifie et corrige les mots de passe

USE FootCoachManager;
GO

-- ========== DIAGNOSTIC ==========
PRINT '========== DIAGNOSTIC DES MOTS DE PASSE ==========';
PRINT '';

-- Afficher tous les utilisateurs (Coachs)
PRINT 'COACHS ACTUELS:';
SELECT 
    idCoach, 
    nom, 
    prenom, 
    email, 
    motDePasse as [Password Stored],
    LEN(motDePasse) as [Length],
    CASE 
        WHEN motDePasse LIKE '$2a$%' THEN 'BCrypt Hash'
        WHEN motDePasse LIKE '$2b$%' THEN 'BCrypt Hash'
        WHEN LEN(motDePasse) = 60 THEN 'Possible BCrypt'
        ELSE 'Plain Text'
    END as [Type]
FROM Coachs
ORDER BY email;

PRINT '';
PRINT 'STAFFS ACTUELS:';
SELECT 
    idStaff, 
    nom, 
    prenom, 
    email, 
    motDePasse as [Password Stored],
    LEN(motDePasse) as [Length],
    CASE 
        WHEN motDePasse LIKE '$2a$%' THEN 'BCrypt Hash'
        WHEN motDePasse LIKE '$2b$%' THEN 'BCrypt Hash'
        WHEN LEN(motDePasse) = 60 THEN 'Possible BCrypt'
        ELSE 'Plain Text'
    END as [Type]
FROM Staffs
ORDER BY email;

-- ========== EXPLICATION ==========
PRINT '';
PRINT '========== INFO IMPORTANTE ==========';
PRINT 'Mot de passe de test: pass123';
PRINT 'Hash BCrypt correct: $2a$12$R9h7cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss8KIUgO2t0jKDqe';
PRINT 'Longueur attendue: 60 caractères';
PRINT '';
PRINT 'REMARQUE: BCrypt ne peut PAS être "déhasé" - on compare directement';
PRINT 'avec BCrypt.checkpw(plainPassword, storedHash)';
PRINT '';

GO
