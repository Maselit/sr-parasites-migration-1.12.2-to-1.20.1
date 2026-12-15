package com.dhanantry.scapeandrunparasites.client;

import com.dhanantry.scapeandrunparasites.init.SRPEntities;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.*;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.adapted.*;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.ancient.*;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.crude.*;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.deterrent.*;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.deterrent.nexus.*;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.feral.*;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.hijacked.*;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.inborn.*;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.infected.*;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.infected.head.*;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.misc.*;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.primitive.*;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.pure.*;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.pure.preeminent.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "srparasites", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class SRPClientSetup {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(SRPEntities.ENTITYBODY.get(),
            com.dhanantry.scapeandrunparasites.client.renderer.entity.misc.RenderEntityBodyModel::new);
        event.registerEntityRenderer(SRPEntities.ENTITYLEEM.get(), RenderLeem::new);
        event.registerEntityRenderer(SRPEntities.ENTITYLEEMSII.get(), RenderLeemSII::new);
        event.registerEntityRenderer(SRPEntities.ENTITYLEEMSIII.get(), RenderLeemSIII::new);
        event.registerEntityRenderer(SRPEntities.ENTITYLEEMSIV.get(), RenderLeemSIV::new);
        event.registerEntityRenderer(SRPEntities.ENTITYLEEMB.get(), RenderLeemB::new);
        event.registerEntityRenderer(SRPEntities.ENTITYALAFHA.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderAlafha(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYANGED.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderAnged(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYATA.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderAta(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYBANO.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderBano(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYBANOADAPTED.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderBanoAdapted(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYBIOMASS.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderBiomass(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYBOMB.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderBomb(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYBUTHOL.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderButhol(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYCANRA.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderCanra(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYCANRAADAPTED.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderCanraAdapted(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYCRUX.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderCrux(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYDOD.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderDod(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYDODSII.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderDodSII(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYDODSIII.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderDodSIII(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYDODSIV.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderDodSIV(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYDODT.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderDodT(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYDORPA.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderDorpa(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYELVIA.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderElvia(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYEMANA.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderEmana(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYEMANAADAPTED.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderEmanaAdapted(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYESOR.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderEsor(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYFERBEAR.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderFerBear(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYFERCOW.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderFerCow(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYFERENDERMAN.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderFerEnderman(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYFERHORSE.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderFerHorse(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYFERHUMAN.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderFerHuman(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYFERPIG.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderFerPig(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYFERSHEEP.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderFerSheep(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYFERVILLAGER.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderFerVillager(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYFLAM.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderFlam(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYFLOG.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderFlog(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYGANRO.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderGanro(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYGORE.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderGore(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYGOTHOL.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderGothol(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYHEED.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderHeed(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYHIGOLEM.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderHiGolem(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYHOST.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderHost(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYHOSTII.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderHostII(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYHULL.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderHull(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYHULLADAPTED.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderHullAdapted(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYIKI.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderIki(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFBEAR.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfBear(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFCOW.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfCow(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFCOWHEAD.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfCowHead(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFDRAGONE.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfDragonE(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFDRAGONEHEAD.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfDragonEHead(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFENDERMAN.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfEnderman(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFENDERMANHEAD.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfEndermanHead(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFHORSE.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfHorse(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFHORSEHEAD.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfHorseHead(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFHUMAN.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfHuman(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFHUMANHEAD.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfHumanHead(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFPIG.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfPig(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFPIGHEAD.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfPigHead(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFPLAYER.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfPlayer(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFPLAYERHEAD.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfPlayerHead(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFSHEEP.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfSheep(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFSHEEPHEAD.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfSheepHead(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFSQUID.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfSquid(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFVILLAGER.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfVillager(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFVILLAGERHEAD.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfVillagerHead(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFWOLF.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfWolf(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINFWOLFHEAD.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInfWolfHead(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINHOOM.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInhooM(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYINHOOS.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderInhooS(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYJINJO.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderJinjo(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYKOL.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderKol(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYLENCIA.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderLencia(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYLESH.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderLesh(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYLODO.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderLodo(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYLUM.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderLum(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYMES.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderMes(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYMUDO.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderMudo(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYNADE.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderNade(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYNAK.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderNak(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYNOGLA.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderNogla(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYNOGLAADAPTED.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderNoglaAdapted(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYNUUH.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderNuuh(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYOMBOO.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderOmboo(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYORCH.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderOrch(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYORONCO.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderOronco(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYORONCOTEN.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderOroncoTen(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYPHEON.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderPheon(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYPROJECTILEHOMMING.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderProjectileHomming(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYRANRAC.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderRanrac(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYRANRACADAPTED.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderRanracAdapted(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYRATHOL.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderRathol(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYREMAIN.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderRemain(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYROF.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderRof(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYSCARYORB.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderScaryOrb(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYSHYCO.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderShyco(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYSHYCOADAPTED.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderShycoAdapted(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYSOURCE.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderSource(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYTENDRIL.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderTendril(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYTERLA.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderTerla(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYTONRO.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderTonro(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYUNVO.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderUnvo(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYVENKROL.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderVenkrol(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYVENKROLSII.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderVenkrolSII(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYVENKROLSIII.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderVenkrolSIII(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYVENKROLSIV.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderVenkrolSIV(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYVENKROLSV.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderVenkrolSV(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYVESTA.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderVesta(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYWAVE.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderWave(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYWAVESHOCK.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderWaveShock(ctx)));
        event.registerEntityRenderer(SRPEntities.ENTITYWYMO.get(), (net.minecraft.client.renderer.entity.EntityRendererProvider) (ctx -> new RenderWymo(ctx)));
    }

    @SubscribeEvent
    public static void clientSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            registerBowProperties(com.dhanantry.scapeandrunparasites.init.SRPItems.weapon_bow.get());
            registerBowProperties(com.dhanantry.scapeandrunparasites.init.SRPItems.weapon_bow_sentient.get());
            net.minecraft.client.renderer.item.ItemProperties.register(
                com.dhanantry.scapeandrunparasites.init.SRPItems.biomeCompass.get(),
                new net.minecraft.resources.ResourceLocation("angle"),
                new com.dhanantry.scapeandrunparasites.client.renderer.item.CompassAngleProperty());
        });
    }

    private static void registerBowProperties(net.minecraft.world.item.Item item) {
        net.minecraft.client.renderer.item.ItemProperties.register(item,
            new net.minecraft.resources.ResourceLocation("pull"),
            (stack, level, entity, seed) -> {
                if (entity == null) {
                    return 0.0F;
                }
                if (!(entity.getUseItem().getItem() instanceof com.dhanantry.scapeandrunparasites.item.tool.WeaponToolRangeBase)) {
                    return 0.0F;
                }
                return (float) (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
            });
        net.minecraft.client.renderer.item.ItemProperties.register(item,
            new net.minecraft.resources.ResourceLocation("pulling"),
            (stack, level, entity, seed) ->
                entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
        net.minecraft.client.renderer.item.ItemProperties.register(item,
            new net.minecraft.resources.ResourceLocation("vinni"),
            (stack, level, entity, seed) ->
                com.dhanantry.scapeandrunparasites.util.config.SRPConfig.useVinniT ? 1.0F : 0.0F);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(com.dhanantry.scapeandrunparasites.client.model.entity.misc.ModelScaryOrb.LAYER_LOCATION, com.dhanantry.scapeandrunparasites.client.model.entity.misc.ModelScaryOrb::createBodyLayer);
        event.registerLayerDefinition(com.dhanantry.scapeandrunparasites.client.model.entity.misc.ModelNade.LAYER_LOCATION, com.dhanantry.scapeandrunparasites.client.model.entity.misc.ModelNade::createBodyLayer);
        event.registerLayerDefinition(com.dhanantry.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelDodSIVH.LAYER_LOCATION, com.dhanantry.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelDodSIVH::createBodyLayer);
    }
}