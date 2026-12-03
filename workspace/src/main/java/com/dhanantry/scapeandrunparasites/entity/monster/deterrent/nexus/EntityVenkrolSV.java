package com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIBlockInfest;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Beckon SV (developer/large nexus variant). Ported from EntityVenkrolSV (1.12.2).
 * Uses the SII combat stats and the SIV bomb damage, and only infests blocks.
 */
public class EntityVenkrolSV extends EntityPStationaryArchitect {

    public EntityVenkrolSV(EntityType<? extends EntityVenkrolSV> type, Level level) {
        super(type, level);
        this.bodyCap = 0.5f;
        this.particleInterval = 0; // original SV does not emit top particles
        this.totalP = SRPConfigMobs.venkrolTotalActiveMobs;
        this.mobID = new int[this.totalP + SRPConfigMobs.venkrollimit];
        this.mobPT = new int[this.totalP + SRPConfigMobs.venkrollimit];
        this.stage = 3;
        this.xpReward = (int) (SRPAttributes.XP_ADAPTED * 2);
        if (SRPAttributes.rsBlockI) {
            this.goalSelector.addGoal(3, new EntityAIBlockInfest(this, 2));
        }
        for (int i = 0; i < this.mobID.length; ++i) {
            this.mobID[i] = -777;
        }
        this.setBODY(1.0f);
    }

    @Override
    public int getParasiteIDRegister() {
        return 42;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.VENKROLSII_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.VENKROLSII_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.VENKROLSII_ATTACK_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    public float getEyeHeight(Pose pose) {
        return 8.5f;
    }

    @Override
    public float getBombDamage() {
        return (float) SRPAttributes.VENKROLSIV_ATTACK_DAMAGE;
    }
}
