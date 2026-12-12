package com.dhanantry.scapeandrunparasites.util.handlers;

import com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityAta;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "srparasites", bus = Mod.EventBusSubscriber.Bus.MOD)
public class SRPEntityAttributeHandler {
    @SubscribeEvent
    public static void register(EntityAttributeCreationEvent event) {
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYATA.get(), EntityAta.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYLODO.get(), com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityLodo.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYKOL.get(), com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityKol.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYNUUH.get(), com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityNuuh.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYRATHOL.get(), com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityRathol.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYBUTHOL.get(), com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityButhol.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYMUDO.get(), com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityMudo.createAttributes().build());
        // focused + primitive (Bano, Iki, Lum, Ranrac, Wymo)
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYBANO.get(), com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityBano.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYIKI.get(), com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityIki.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYLUM.get(), com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityLum.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYRANRAC.get(), com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityRanrac.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYWYMO.get(), com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityWymo.createAttributes().build());
        // biomass/tendril/wave (EntityParasiteBase subclasses)
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYBIOMASS.get(), com.dhanantry.scapeandrunparasites.entity.monster.EntityBiomass.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYDROPPOD.get(), com.dhanantry.scapeandrunparasites.entity.projectile.EntityDropPod.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYTENDRIL.get(), com.dhanantry.scapeandrunparasites.entity.monster.EntityTendril.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYWAVE.get(), com.dhanantry.scapeandrunparasites.entity.monster.EntityWave.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYWAVESHOCK.get(), com.dhanantry.scapeandrunparasites.entity.monster.EntityWaveShock.createAttributes().build());
        // carrier_light uses EntityGothol
        net.minecraft.resources.ResourceLocation cl = new net.minecraft.resources.ResourceLocation("srparasites", "carrier_light");
        net.minecraft.world.entity.EntityType<?> clType = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(cl);
        if (clType != null) event.put((net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity>) clType, com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityGothol.createAttributes().build());
        // infected
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYDORPA.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityDorpa.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFBEAR.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfBear.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFCOW.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfCow.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFDRAGONE.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfDragonE.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFENDERMAN.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfEnderman.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFHORSE.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfHorse.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFHUMAN.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfHuman.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFPIG.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfPig.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFPLAYER.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfPlayer.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFSHEEP.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfSheep.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFSQUID.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfSquid.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFVILLAGER.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfVillager.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFWOLF.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfWolf.createAttributes().build());
        // infected heads
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFCOWHEAD.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.head.EntityInfCowHead.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFDRAGONEHEAD.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.head.EntityInfDragonEHead.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFENDERMANHEAD.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.head.EntityInfEndermanHead.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFHORSEHEAD.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.head.EntityInfHorseHead.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFHUMANHEAD.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.head.EntityInfHumanHead.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFPIGHEAD.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.head.EntityInfPigHead.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFPLAYERHEAD.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.head.EntityInfPlayerHead.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFSHEEPHEAD.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.head.EntityInfSheepHead.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFVILLAGERHEAD.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.head.EntityInfVillagerHead.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINFWOLFHEAD.get(), com.dhanantry.scapeandrunparasites.entity.monster.infected.head.EntityInfWolfHead.createAttributes().build());
        // ancient
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYORONCO.get(), com.dhanantry.scapeandrunparasites.entity.monster.ancient.EntityOronco.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYORONCOTEN.get(), com.dhanantry.scapeandrunparasites.entity.monster.ancient.EntityOroncoTen.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYTERLA.get(), com.dhanantry.scapeandrunparasites.entity.monster.ancient.EntityTerla.createAttributes().build());
        // deterrent
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYDODT.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.EntityDodT.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYNAK.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.EntityNak.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYROF.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.EntityRof.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYTONRO.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.EntityTonro.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYUNVO.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.EntityUnvo.createAttributes().build());
        // nexus (Dod)
        // nexus
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYDOD.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDod.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYDODSII.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSII.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYDODSIII.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSIII.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYDODSIV.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSIV.createAttributes().build());
        // Leem (rooster) nexus
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYLEEM.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeem.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYLEEMSII.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSII.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYLEEMSIII.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSIII.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYLEEMSIV.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSIV.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYLEEMB.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.EntityLeemB.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYVENKROL.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrol.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYVENKROLSII.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSII.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYVENKROLSIII.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSIII.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYVENKROLSIV.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSIV.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYVENKROLSV.get(), com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSV.createAttributes().build());
        // pure
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYALAFHA.get(), com.dhanantry.scapeandrunparasites.entity.monster.pure.EntityAlafha.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYANGED.get(), com.dhanantry.scapeandrunparasites.entity.monster.pure.EntityAnged.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYESOR.get(), com.dhanantry.scapeandrunparasites.entity.monster.pure.EntityEsor.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYFLOG.get(), com.dhanantry.scapeandrunparasites.entity.monster.pure.EntityFlog.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYGANRO.get(), com.dhanantry.scapeandrunparasites.entity.monster.pure.EntityGanro.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYOMBOO.get(), com.dhanantry.scapeandrunparasites.entity.monster.pure.EntityOmboo.createAttributes().build());
        // preeminent
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYELVIA.get(), com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityElvia.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYFLAM.get(), com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityFlam.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYJINJO.get(), com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityJinjo.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYLENCIA.get(), com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityLencia.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYPHEON.get(), com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityPheon.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYSOO.get(), com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntitySoo.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYTENN.get(), com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityTenn.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYVESTA.get(), com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityVesta.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYORCH.get(), com.dhanantry.scapeandrunparasites.entity.monster.pure.EntityOrch.createAttributes().build());
        // adapted
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYBANOADAPTED.get(), com.dhanantry.scapeandrunparasites.entity.monster.adapted.EntityBanoAdapted.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYCANRAADAPTED.get(), com.dhanantry.scapeandrunparasites.entity.monster.adapted.EntityCanraAdapted.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYEMANAADAPTED.get(), com.dhanantry.scapeandrunparasites.entity.monster.adapted.EntityEmanaAdapted.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYHULLADAPTED.get(), com.dhanantry.scapeandrunparasites.entity.monster.adapted.EntityHullAdapted.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYNOGLAADAPTED.get(), com.dhanantry.scapeandrunparasites.entity.monster.adapted.EntityNoglaAdapted.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYRANRACADAPTED.get(), com.dhanantry.scapeandrunparasites.entity.monster.adapted.EntityRanracAdapted.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYSHYCOADAPTED.get(), com.dhanantry.scapeandrunparasites.entity.monster.adapted.EntityShycoAdapted.createAttributes().build());
        // crude
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYCRUX.get(), com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityCrux.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYHEED.get(), com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityHeed.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYHOST.get(), com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityHost.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYHOSTII.get(), com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityHostII.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINHOOS.get(), com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityInhooS.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINHOOM.get(), com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityInhooM.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYLESH.get(), com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityLesh.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYMES.get(), com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityMes.createAttributes().build());
        // hijacked
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYHIBLAZE.get(), com.dhanantry.scapeandrunparasites.entity.monster.hijacked.EntityHiBlaze.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYHIGOLEM.get(), com.dhanantry.scapeandrunparasites.entity.monster.hijacked.EntityHiGolem.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYHISKELETON.get(), com.dhanantry.scapeandrunparasites.entity.monster.hijacked.EntityHiSkeleton.createAttributes().build());
        // feral
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYFERBEAR.get(), com.dhanantry.scapeandrunparasites.entity.monster.feral.EntityFerBear.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYFERCOW.get(), com.dhanantry.scapeandrunparasites.entity.monster.feral.EntityFerCow.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYFERENDERMAN.get(), com.dhanantry.scapeandrunparasites.entity.monster.feral.EntityFerEnderman.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYFERHORSE.get(), com.dhanantry.scapeandrunparasites.entity.monster.feral.EntityFerHorse.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYFERHUMAN.get(), com.dhanantry.scapeandrunparasites.entity.monster.feral.EntityFerHuman.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYFERPIG.get(), com.dhanantry.scapeandrunparasites.entity.monster.feral.EntityFerPig.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYFERSHEEP.get(), com.dhanantry.scapeandrunparasites.entity.monster.feral.EntityFerSheep.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYFERVILLAGER.get(), com.dhanantry.scapeandrunparasites.entity.monster.feral.EntityFerVillager.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYFERWOLF.get(), com.dhanantry.scapeandrunparasites.entity.monster.feral.EntityFerWolf.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYSHYCO.get(), com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityShyco.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYHULL.get(), com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityHull.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYNOGLA.get(), com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityNogla.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYCANRA.get(), com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityCanra.createAttributes().build());
        event.put(com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYEMANA.get(), com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityEmana.createAttributes().build());
    }
}