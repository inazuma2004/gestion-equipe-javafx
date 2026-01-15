-- Migration: create entrainement_joueur_assignment
-- This creates a flexible assignment table to allow notes/exercises per player
CREATE TABLE IF NOT EXISTS entrainement_joueur_assignment (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  id_ent INT NOT NULL,
  id_joueur INT NOT NULL,
  present TINYINT(1) DEFAULT 0,
  note VARCHAR(255) DEFAULT NULL,
  exercice TEXT DEFAULT NULL,
  dateCreation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_eja_ent FOREIGN KEY (id_ent) REFERENCES entrainement(id_ent) ON DELETE CASCADE,
  CONSTRAINT fk_eja_joueur FOREIGN KEY (id_joueur) REFERENCES joueur(id_joueur) ON DELETE CASCADE,
  UNIQUE KEY uq_ent_joueur (id_ent, id_joueur)
);

-- Optional: keep legacy entrainement_joueur for compatibility (no-op if exists)
CREATE TABLE IF NOT EXISTS entrainement_joueur (
  id_ent INT NOT NULL,
  id_joueur INT NOT NULL,
  present TINYINT(1) DEFAULT 0,
  PRIMARY KEY (id_ent, id_joueur)
);
