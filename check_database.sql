-- Vérifier les données dans la base
SELECT 'Personne Table:' AS '';
SELECT * FROM foot.Personne;

SELECT '' AS '';
SELECT 'Coach Table:' AS '';
SELECT * FROM foot.Coach;

SELECT '' AS '';
SELECT 'Staff Table:' AS '';
SELECT * FROM foot.Staff;

SELECT '' AS '';
SELECT 'Join Coach Query:' AS '';
SELECT p.idPersonne, p.nom, p.prenom, p.email, p.motDePasse, p.role, c.idCoach, c.specialite, c.licenseCoach, c.anneesExperience 
FROM Personne p 
LEFT JOIN Coach c ON p.idPersonne = c.idPersonne 
WHERE p.email = 'coach@footcoach.com' AND p.role = 'COACH';
