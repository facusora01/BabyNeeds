package com.babyneeds.forge;

import com.babyneeds.*;

import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = BabyNeeds.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class BabyNeedsClient {

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Deferred to the main thread: it edits shared rendering state that Forge has already
        // finished building, and setup events run off-thread by default.
        event.enqueueWork(MurkyWaterRendering::install);
        BabyNeeds.LOGGER.info("BabyNeeds client setup complete.");
    }

    /** Bolts the mud coating onto the pig renderer rather than replacing it. */
    @SubscribeEvent
    static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        PigRenderer renderer = event.getEntityRenderer(EntityType.PIG);
        if (renderer == null) return;
        renderer.addLayer(new MudLayer<>(renderer));
    }
}
