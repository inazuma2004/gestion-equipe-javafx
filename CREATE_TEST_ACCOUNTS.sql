-- ============================================
-- CREATE NEW TEST ACCOUNTS
-- ============================================
USE FootCoachManager;
GO

-- Delete existing test accounts if they exist
DELETE FROM Coachs WHERE email IN ('admin@footcoach.com');
DELETE FROM Staffs WHERE email IN ('teststaff@footcoach.com');
GO

-- Create new COACH account with simple password
INSERT INTO Coachs (idCoach, nom, prenom, email, telephone, experience, licence, motDePasse)
VALUES ('C999', 'Test', 'Admin', 'admin@footcoach.com', '0123456789', 10, 'A', 'admin123');

-- Create new STAFF account with simple password
INSERT INTO Staffs (idStaff, nom, prenom, email, telephone, role, specialite, motDePasse)
VALUES ('S999', 'Test', 'Staff', 'teststaff@footcoach.com', '0123456789', 'Assistant', 'General', 'staff123');

-- Display the new accounts
SELECT '=== NEW TEST ACCOUNTS CREATED ===' as INFO;
SELECT 'COACH ACCOUNT:' as Type, email as 'Email', motDePasse as 'Password' FROM Coachs WHERE email='admin@footcoach.com';
SELECT 'STAFF ACCOUNT:' as Type, email as 'Email', motDePasse as 'Password' FROM Staffs WHERE email='teststaff@footcoach.com';

-- Also verify original jean.dupont account
SELECT '=== ORIGINAL ACCOUNTS ===' as INFO;
SELECT 'COACH ACCOUNT:' as Type, email as 'Email', LEN(motDePasse) as 'Hash Length', SUBSTRING(motDePasse,1,20) as 'Hash Start' FROM Coachs WHERE email='jean.dupont@footcoach.com';
