package com.dhanantry.scapeandrunparasites.entity.ai.misc;

/**
 * Interfaz de los parasitos que pagan puntos para invocar a otros
 * (Venkrol/Beckon y Dispatcher/Dod).
 *
 * Port 1.20.1 de la interfaz 1.12.2 EntityCanSummon.
 */
public interface EntityCanSummon {
    int getTotalParasites();

    int getActualParasites();

    void setActualParasites(int i);

    void addID(int id, int points);
}
