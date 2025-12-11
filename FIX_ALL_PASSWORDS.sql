-- ============================================
-- SCRIPT DE CORRECTION DES MOTS DE PASSE
-- ============================================
-- Met à jour TOUS les mots de passe avec les bons hashes BCrypt

USE FootCoachManager;
GO

PRINT 'Debut de la mise a jour des mots de passe...';
PRINT '';

-- Hash BCrypt de "pass123" (coût 12)
-- Généré avec: BCrypt.hashpw("pass123", BCrypt.gensalt(12))
DECLARE @hash_pass123 NVARCHAR(60) = N'$2a$12$R9h7cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss8KIUgO2t0jKDqe';

-- Hash BCrypt de "admin123"
-- Généré avec: BCrypt.hashpw("admin123", BCrypt.gensalt(12))
DECLARE @hash_admin123 NVARCHAR(60) = N'$2a$12$V3vLAEcWLSmXXZfZVx6R..aKLELuNEP95EVcMwYQEE.7C7d9EQ1mW';

-- Hash BCrypt de "staff123"
-- Généré avec: BCrypt.hashpw("staff123", BCrypt.gensalt(12))
DECLARE @hash_staff123 NVARCHAR(60) = N'$2a$12$SpWAL8r6JDt3z2vkzY0Uu.JUB4UJLMxDEMzXL8KNxQQFWI1RV.dZW';

-- ========== MISE À JOUR DES COACHS ==========
PRINT 'Mise a jour des Coachs...';

UPDATE Coachs
SET motDePasse = @hash_pass123
WHERE email IN ('jean.dupont@footcoach.com', 'paul.martin@footcoach.com', 'michel.boucher@footcoach.com');
PRINT '  - 3 Coachs mises a jour avec pass123';

UPDATE Coachs
SET motDePasse = @hash_admin123
WHERE email = 'admin@footcoach.com';
PRINT '  - 1 Admin Coach mis a jour avec admin123';

-- ========== MISE À JOUR DES STAFFS ==========
PRINT 'Mise a jour des Staffs...';

UPDATE Staffs
SET motDePasse = @hash_pass123
WHERE email IN ('marie.lefevre@footcoach.com', 'luc.bernard@footcoach.com', 'sophie.duval@footcoach.com');
PRINT '  - 3 Staffs mises a jour avec pass123';

UPDATE Staffs
SET motDePasse = @hash_staff123
WHERE email = 'teststaff@footcoach.com';
PRINT '  - 1 Test Staff mis a jour avec staff123';

PRINT '';
PRINT '========== VERIFICATION APRES MISE A JOUR ==========';
PRINT '';

-- Afficher les Coachs
PRINT 'COACHS APRES UPDATE:';
SELECT 
    email,
    CASE 
        WHEN motDePasse LIKE '$2a$%' THEN 'BCrypt OK'
        ELSE 'ERREUR'
    END as [Status],
    LEN(motDePasse) as [Length],
    motDePasse as [Hash]
FROM Coachs
ORDER BY email;

PRINT '';
PRINT 'STAFFS APRES UPDATE:';
SELECT 
    email,
    CASE 
        WHEN motDePasse LIKE '$2a$%' THEN 'BCrypt OK'
        ELSE 'ERREUR'
    END as [Status],
    LEN(motDePasse) as [Length],
    motDePasse as [Hash]
FROM Staffs
ORDER BY email;

PRINT '';
PRINT '========== COMPTES PRETS POUR LA CONNEXION ==========';
PRINT '';
PRINT 'Utilisateurs avec pass123:';
PRINT '  - Email: jean.dupont@footcoach.com';
PRINT '  - Email: paul.martin@footcoach.com';
PRINT '  - Email: michel.boucher@footcoach.com';
PRINT '  - Email: marie.lefevre@footcoach.com';
PRINT '  - Email: luc.bernard@footcoach.com';
PRINT '  - Email: sophie.duval@footcoach.com';
PRINT '';
PRINT 'Utilisateurs avec leurs propres mots de passe:';
PRINT '  - Email: admin@footcoach.com / Mot de passe: admin123';
PRINT '  - Email: teststaff@footcoach.com / Mot de passe: staff123';
PRINT '';
PRINT 'Mise a jour complete!';

GO
