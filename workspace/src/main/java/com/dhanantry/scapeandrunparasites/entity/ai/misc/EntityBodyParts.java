package com.dhanantry.scapeandrunparasites.entity.ai.misc;

import net.minecraft.world.damagesource.DamageSource;

/**
 * Migracion de EntityBodyParts (1.12.2): implementado por las entidades que
 * exponen partes del cuerpo atacables (cabezas fisicas de los SIV).
 */
public interface EntityBodyParts {
    boolean attackEntityBodyFrom(DamageSource source, float amount, int partId, boolean notify);

    void setBodyPartDead(int partId);
}