package com.footcoach.models;

import java.util.Map;

/**
 * POJO représentant le rapport d'analyse globale
 */
public class RapportAnalyse {
    private final String etatGlobal;
    private final double formeMoyenne;
    private final Map<String, Object> statsMatchs;
    private final Map<String, Object> statsBlessures;

    public RapportAnalyse(String etatGlobal, double formeMoyenne,
                          Map<String, Object> statsMatchs, Map<String, Object> statsBlessures) {
        this.etatGlobal = etatGlobal;
        this.formeMoyenne = formeMoyenne;
        this.statsMatchs = statsMatchs;
        this.statsBlessures = statsBlessures;
    }

    public String getEtatGlobal() {
        return etatGlobal;
    }

    public double getFormeMoyenne() {
        return formeMoyenne;
    }

    public Map<String, Object> getStatsMatchs() {
        return statsMatchs;
    }

    public Map<String, Object> getStatsBlessures() {
        return statsBlessures;
    }
}
