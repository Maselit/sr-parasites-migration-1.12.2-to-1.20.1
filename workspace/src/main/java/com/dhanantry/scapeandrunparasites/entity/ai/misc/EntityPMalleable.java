package com.dhanantry.scapeandrunparasites.entity.ai.misc;

/**
 * Base de las criaturas con adaptacion (1.12.2).
 *
 * En la migracion la jerarquia se aplano: las entidades concretas heredan
 * directamente de {@link EntityParasiteBase}, por lo que el estado de
 * resistencias ({@code resistanceS/I}, {@code colonySpawned}) y su
 * aprendizaje viven en la clase base. Esta clase se conserva por
 * compatibilidad con el codigo/registro de la version original.
 */
public abstract class EntityPMalleable extends EntityParasiteBase {
    public EntityPMalleable(net.minecraft.world.level.Level level) {
        super(level);
    }
}
