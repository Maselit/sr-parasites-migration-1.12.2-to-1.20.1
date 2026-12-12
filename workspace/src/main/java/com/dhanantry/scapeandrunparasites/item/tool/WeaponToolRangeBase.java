package com.dhanantry.scapeandrunparasites.item.tool;

import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

/**
 * Port 1.20.1 de WeaponToolRangeBase (1.12.2): arco del mod.
 *
 * Disparo fiel al original: velocidad por tiempo de carga, bonus progresivo
 * (seconds * bonus, tope damage * damageCap), encantamientos Power/Punch/Flame
 * e Infinity, flechas creativas/tiro con inventario.
 */
public class WeaponToolRangeBase extends Item {
    protected int bonus;
    protected int damageCap;
    protected int damage;
    protected boolean calling;
    protected int idTool;

    public WeaponToolRangeBase(String name, int durability, int bonus, int damageC, int damage, boolean fear, int id) {
        super(new Properties().durability(durability));
        this.bonus = bonus;
        this.damageCap = damageC;
        this.damage = damage;
        this.calling = fear;
        this.idTool = id;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!this.findAmmo(player).isEmpty() || player.getAbilities().instabuild
                || EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS, stack) > 0) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.fail(stack);
    }

    private ItemStack findAmmo(Player player) {
        ItemStack off = player.getOffhandItem();
        if (this.isArrow(off)) {
            return off;
        }
        ItemStack main = player.getMainHandItem();
        if (this.isArrow(main)) {
            return main;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); ++i) {
            ItemStack stack = player.getInventory().getItem(i);
            if (this.isArrow(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private boolean isArrow(ItemStack stack) {
        return stack.getItem() instanceof ArrowItem;
    }

    private static float getPowerForTime(int useTicks) {
        float f = (float) useTicks / 20.0F;
        f = (f * f + f * 2.0F) / 3.0F;
        return Math.min(f, 1.0F);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) {
            return;
        }
        boolean infinity = player.getAbilities().instabuild
                || EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS, stack) > 0;
        ItemStack ammo = this.findAmmo(player);
        int useTicks = this.getUseDuration(stack) - timeLeft;
        float power = getPowerForTime(useTicks);
        if (power < 0.1F || (ammo.isEmpty() && !infinity)) {
            return;
        }
        if (ammo.isEmpty()) {
            ammo = new ItemStack(Items.ARROW);
        }
        boolean creativeArrow = player.getAbilities().instabuild
                || (ammo.getItem() instanceof ArrowItem arrowItem && arrowItem.isInfinite(ammo, stack, player));
        if (!level.isClientSide) {
            ArrowItem arrowItem = ammo.getItem() instanceof ArrowItem ai ? ai : (ArrowItem) Items.ARROW;
            AbstractArrow arrow = arrowItem.createArrow(level, ammo, player);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, power * 4.4F, 0.0F);
            if (power == 1.0F) {
                arrow.setCritArrow(true);
            }
            int powerLevel = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER_ARROWS, stack);
            if (powerLevel > 0) {
                arrow.setBaseDamage(arrow.getBaseDamage() + (double) powerLevel * 0.5 + 0.5);
            }
            int punchLevel = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PUNCH_ARROWS, stack);
            if (punchLevel > 0) {
                arrow.setKnockback(punchLevel);
            }
            if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS, stack) > 0) {
                arrow.setSecondsOnFire(100);
            }
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(net.minecraft.world.entity.EquipmentSlot.MAINHAND));
            if (creativeArrow || (player.getAbilities().instabuild
                    && (ammo.is(Items.SPECTRAL_ARROW) || ammo.is(Items.TIPPED_ARROW)))) {
                arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            }
            double seconds = (72000 - timeLeft) / 20.0D;
            double bonusD = seconds * (double) this.bonus;
            if (bonusD > (double) (this.damage * this.damageCap)) {
                bonusD = this.damage * this.damageCap;
            }
            arrow.setBaseDamage(arrow.getBaseDamage() * bonusD + (double) this.damage);
            level.addFreshEntity(arrow);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT,
                SoundSource.PLAYERS, 1.0F,
                1.0F / (level.random.nextFloat() * 0.4F + 1.2F) + power * 0.5F);
        if (!creativeArrow && !player.getAbilities().instabuild) {
            ammo.shrink(1);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (!level.isClientSide && this.calling && SRPConfigSystems.useScent && entity instanceof LivingEntity living
                && level.random.nextInt(10) == 0 && entity.tickCount % 40 == 0) {
            living.addEffect(new net.minecraft.world.effect.MobEffectInstance(SRPPotions.PREY_E.get(), 1200, 0, false, false));
        }
    }

    public boolean canCall() {
        return this.calling;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, java.util.List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tootip.srparasites.weaponr." + this.idTool).withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tootip.srparasites.weaponr." + (this.idTool * 10)).withStyle(ChatFormatting.RED));
        if (this.calling && SRPConfigSystems.useScent) {
            tooltip.add(Component.translatable("tootip.srparasites.weaponr." + (this.idTool * 100)).withStyle(ChatFormatting.BLACK));
        }
    }
}