package com.dhanantry.scapeandrunparasites.item.tool;

import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;

/**
 * Port 1.20.1 de WeaponToolArmorBase (1.12.2): armadura del mod.
 *
 * Ademas de los atributos de armadura del material (ArmorItem), reproduce el
 * efecto de "scent" (PREY) cuando la armadura es sentient y el tooltip de
 * adaptacion acumulada guardada en el NBT del item.
 */
public class WeaponToolArmorBase extends ArmorItem {
    protected boolean calling;
    protected int idTool;

    public WeaponToolArmorBase(ArmorMaterial material, String name, int renderI, boolean fear, int id, EquipmentSlot eq) {
        super(material, slotToType(eq), new Properties().durability(material.getDurabilityForType(slotToType(eq))));
        this.calling = fear;
        this.idTool = id;
    }

    private static ArmorItem.Type slotToType(EquipmentSlot slot) {
        switch (slot) {
            case HEAD: return ArmorItem.Type.HELMET;
            case CHEST: return ArmorItem.Type.CHESTPLATE;
            case LEGS: return ArmorItem.Type.LEGGINGS;
            default: return ArmorItem.Type.BOOTS;
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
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
        CompoundTag compound = stack.getTag();
        if (compound == null) {
            return;
        }
        if (!compound.contains("sprresistances") || !compound.contains("sprresistancei")) {
            return;
        }
        ArrayList<String> resistanceS = new ArrayList<>();
        ArrayList<Integer> resistanceI = new ArrayList<>();
        ListTag allResS = compound.getList("sprresistances", 10);
        ListTag allResI = compound.getList("sprresistancei", 10);
        if (allResS.size() != allResI.size()) {
            return;
        }
        for (int i = 0; i < allResS.size(); ++i) {
            resistanceS.add(i, allResS.getCompound(i).getString("resistance" + i));
            resistanceI.add(i, allResI.getCompound(i).getInt("resistance" + i));
        }
        tooltip.add(Component.literal("Current Adaptation:").withStyle(ChatFormatting.DARK_PURPLE));
        for (int i = 0; i < resistanceS.size(); ++i) {
            double reduc = Math.min(resistanceI.get(i), this.calling ? SRPConfig.sentientPointCap : SRPConfig.livingPointCap);
            double d = this.calling ? (double) SRPConfig.sentientPointReduction : (double) SRPConfig.livingPointReduction;
            DecimalFormat format = new DecimalFormat("##.##");
            format.setRoundingMode(RoundingMode.DOWN);
            String result = format.format((reduc *= d) * 100.0);
            tooltip.add(Component.literal("-> " + resistanceS.get(i)).withStyle(ChatFormatting.YELLOW));
            tooltip.add(Component.literal(" reduction: " + result + "%").withStyle(ChatFormatting.YELLOW));
        }
    }
}