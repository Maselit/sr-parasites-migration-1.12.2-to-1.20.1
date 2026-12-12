package com.dhanantry.scapeandrunparasites.entity.ai.misc;

import com.dhanantry.scapeandrunparasites.entity.monster.deterrent.EntityLeemB;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Port 1.20.1 de EntityPRooster (1.12.2).
 *
 * Base de los Leem: reparte el efecto PIVOT entre los parasitos cercanos,
 * redirige el dano hacia los {@link EntityLeemB} (rooterballs) y los invoca
 * cuando no quedan.
 */
public abstract class EntityPRooster extends EntityPStationaryArchitect {
    protected int leemRange = 4;
    protected int leemRangeEffect = 8;
    protected int leemBalls = 3;
    protected int leemCooldown = 0;
    protected int leemCooldownReset = 100;
    private int leemTimer = 0;

    public EntityPRooster(EntityType<? extends EntityPRooster> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (this.leemCooldown > 0) {
            --this.leemCooldown;
        }
        ++this.leemTimer;
        if (this.leemTimer < 10) {
            return;
        }
        this.leemTimer = 0;
        if (this.leemCooldown > 0) {
            return;
        }
        this.leemCooldown = this.leemCooldownReset;
        int r = this.leemRangeEffect;
        AABB area = new AABB(this.getX(), this.getY(), this.getZ(),
                this.getX() + 1.0, this.getY() + 1.0, this.getZ() + 1.0).inflate(r, r, r);
        for (EntityParasiteBase mob : this.level().getEntitiesOfClass(EntityParasiteBase.class, area)) {
            if (!mob.isAlive() || mob instanceof EntityPRooster || mob.getParasiteIDRegister() == 314) {
                continue;
            }
            mob.addEffect(new MobEffectInstance(SRPPotions.PIVOT_E.get(), 300,
                    Math.max(0, this.stage - 1), false, false));
            mob.setRooter(this);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide) {
            return false;
        }
        AABB area = new AABB(this.getX(), this.getY(), this.getZ(),
                this.getX() + 1.0, this.getY() + 1.0, this.getZ() + 1.0)
                .inflate(this.leemRange + 1, this.leemRange, this.leemRange + 1);
        java.util.List<EntityLeemB> balls = this.level().getEntitiesOfClass(EntityLeemB.class, area);
        if (!balls.isEmpty()) {
            float part = amount / (float) balls.size();
            for (EntityLeemB ball : balls) {
                ball.hurt(source, part);
            }
            return super.hurt(source, 0.0f);
        }
        this.spawnLeemB(this.leemBalls);
        return super.hurt(source, amount);
    }

    protected void spawnLeemB(int in) {
        if (in <= 0) {
            return;
        }
        int cap = this.getRandom().nextInt(in) + 1;
        for (int i = 0; i < cap; ++i) {
            ParasiteEventEntity.SummonM(this, new String[]{"srparasites:rooterball;1;1"},
                    Math.max(1, this.leemRange), this.getX(), this.getY(), this.getZ(), null, false);
        }
    }
}