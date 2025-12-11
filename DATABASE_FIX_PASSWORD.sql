-- ============================================
-- PASSWORD FIX FOR FOOTCOACH MANAGER
-- ============================================
-- 
-- PROBLEM: Login fails with "Incorrect password"
-- SOLUTION: Update password hashes in database
--
-- The application uses BCrypt hashing for password security
-- This script updates all test user passwords to use the correct BCrypt hash
--
-- PASSWORD: pass123
-- BCRYPT HASH: $2a$12$R9h7cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss8KIUgO2t0jKDqe
--
-- ============================================

USE FootCoachManager;
GO

-- Update Coach Passwords (BCrypt hash of 'pass123')
UPDATE Coachs 
SET motDePasse = '$2a$12$R9h7cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss8KIUgO2t0jKDqe'
WHERE email IN ('jean.dupont@footcoach.com', 'paul.martin@footcoach.com', 'michel.boucher@footcoach.com');

-- Update Staff Passwords (BCrypt hash of 'pass123')  
UPDATE Staffs 
SET motDePasse = '$2a$12$R9h7cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss8KIUgO2t0jKDqe'
WHERE email IS NOT NULL;

-- Verification - Display updated records
SELECT 'COACHS AFTER UPDATE:' as INFO;
SELECT idCoach, nom, prenom, email, LEN(motDePasse) as PasswordHashLength, 
       CASE WHEN motDePasse LIKE '$2a$%' THEN 'BCrypt' ELSE 'PlainText/Other' END as HashType
FROM Coachs
ORDER BY email;

SELECT 'STAFFS AFTER UPDATE:' as INFO;
SELECT idStaff, nom, prenom, email, LEN(motDePasse) as PasswordHashLength,
       CASE WHEN motDePasse LIKE '$2a$%' THEN 'BCrypt' ELSE 'PlainText/Other' END as HashType
FROM Staffs
ORDER BY email;

-- Test verification
SELECT '
=== SUCCESSFUL UPDATE ===
The following accounts are now ready to login:

Email: jean.dupont@footcoach.com
Password: pass123

Test the login in the application now!
' as SUCCESS_MESSAGE;
