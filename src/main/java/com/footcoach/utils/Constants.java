package com.footcoach.utils;

/**
 * Classe contenant toutes les constantes de l'application
 * Centralize tous les paramètres constants
 */
public class Constants {

    // ========== APPLICATION ==========

    public static final String APP_NAME = "FootCoach Manager";
    public static final String APP_VERSION = "1.0.0";
    public static final String APP_AUTHOR = "FootCoach Team";

    // ========== DATABASE ==========

    public static final String DB_NAME = "FootCoachManager";
    public static final String DB_SERVER = "DESKTOP-1N9FJ97";
    public static final String DB_PORT = "1433";

    // ========== ROLES ==========

    public static final String ROLE_COACH = "COACH";
    public static final String ROLE_STAFF = "STAFF";

    // ========== STATUTS JOUEUR ==========

    public static final String STATUT_DISPONIBLE = "Disponible";
    public static final String STATUT_BLESSE = "Blessé";
    public static final String STATUT_SUSPENDU = "Suspendu";

    // ========== POSTES ==========

    public static final String[] POSTES = {
            "Gardien",
            "Défenseur",
            "Milieu",
            "Attaquant"
    };

    // ========== TYPES ENTRAINEMENT ==========

    public static final String[] TYPES_ENTRAINEMENT = {
            "Technique",
            "Tactique",
            "Physique",
            "Récupération",
            "Amélioration"
    };

    // ========== TYPES BLESSURE ==========

    public static final String[] TYPES_BLESSURE = {
            "Musculaire",
            "Articulaire",
            "Traumatique",
            "Osseuse",
            "Autre"
    };

    // ========== ZONES BLESSURE ==========

    public static final String[] ZONES_BLESSURE = {
            "Tête",
            "Cou",
            "Épaule",
            "Bras",
            "Coude",
            "Poignet",
            "Main",
            "Thorax",
            "Dos",
            "Abdomen",
            "Hanche",
            "Cuisse",
            "Genou",
            "Jambe",
            "Cheville",
            "Pied"
    };

    // ========== STATUTS MATCH ==========

    public static final String STATUT_MATCH_PREVU = "Prévu";
    public static final String STATUT_MATCH_EN_COURS = "En cours";
    public static final String STATUT_MATCH_TERMINE = "Terminé";
    // DB-canonical values for match enum (must match MySQL enum exactly)
    public static final String STATUT_MATCH_PREVU_DB = "planifié";
    public static final String STATUT_MATCH_EN_COURS_DB = "en_cours";
    public static final String STATUT_MATCH_TERMINE_DB = "terminé";

    // ========== STATUTS ENTRAINEMENT ==========

    // UI labels
    public static final String STATUT_ENT_PLANIFIE = "Planifié";
    public static final String STATUT_ENT_EFFECTUE = "Effectué";
    public static final String STATUT_ENT_ANNULE = "Annulé";

    // DB-canonical enum values (must match MySQL enum exactly)
    public static final String STATUT_ENT_PLANIFIE_DB = "planifié";
    public static final String STATUT_ENT_EN_COURS_DB = "en_cours";
    public static final String STATUT_ENT_COMPLETE_DB = "complété";

    // ========== STATUTS BLESSURE ==========

    public static final String STATUT_BLE_ACTUELLE = "Actuelle";
    public static final String STATUT_BLE_GUERIS = "Guérie";
    public static final String STATUT_BLE_CHRONI = "Chronicisée";
    // DB-canonical values for blessure enum
    public static final String STATUT_BLESSURE_ACTIVE_DB = "active";
    public static final String STATUT_BLESSURE_GUERIE_DB = "guérie";

    // ========== VALIDATION ==========

    public static final int AGE_MIN_JOUEUR = 16;
    public static final int AGE_MAX_JOUEUR = 40;
    public static final int NUMERO_MIN = 1;
    public static final int NUMERO_MAX = 99;
    public static final int GRAVITE_MIN = 1;
    public static final int GRAVITE_MAX = 5;
    public static final double FORME_MIN = 0.0;
    public static final double FORME_MAX = 10.0;

    // ========== COMPOSITION EQUIPE ==========

    public static final int NB_JOUEURS_TERRAIN = 11;
    public static final int NB_GARDIENS = 1;
    public static final int NB_DEFENSEURS = 4;
    public static final int NB_MILIEUX = 3;
    public static final int NB_ATTAQUANTS = 3;

    // ========== COULEURS STYLE ==========

    public static final String COLOR_PRIMARY = "#1a472a";
    public static final String COLOR_SECONDARY = "#2d5a3d";
    public static final String COLOR_SUCCESS = "#27ae60";
    public static final String COLOR_WARNING = "#f39c12";
    public static final String COLOR_DANGER = "#e74c3c";
    public static final String COLOR_INFO = "#3498db";

    // ========== MESSAGES ==========

    public static final String MSG_SUCCESS_SAVE = "✓ Enregistrement réussi";
    public static final String MSG_SUCCESS_DELETE = "✓ Suppression réussie";
    public static final String MSG_SUCCESS_UPDATE = "✓ Mise à jour réussie";
    public static final String MSG_ERROR = "✗ Une erreur s'est produite";
    public static final String MSG_VALIDATION_ERROR = "✗ Veuillez remplir tous les champs obligatoires";
    public static final String MSG_DATE_PAST_ERROR = "La date ne peut pas être dans le passé";
    public static final String MSG_DATE_RETOUR_PAST_ERROR = "La date de retour ne peut pas être dans le passé";

}