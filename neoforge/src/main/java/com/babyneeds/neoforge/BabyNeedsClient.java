package com.babyneeds.neoforge;

import com.babyneeds.*;

import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = BabyNeeds.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class BabyNeedsClient {

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Deferred to the main thread: it edits shared rendering state that NeoForge has already
        // finished building, and setup events run off-thread by default.
        event.enqueueWork(MurkyWaterRendering::install);
        BabyNeeds.LOGGER.info("BabyNeeds client setup complete.");
    }

    /** Bolts the mud coating onto the pig renderer rather than replacing it. */
    @SubscribeEvent
    static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        PigRenderer renderer = event.getRenderer(EntityType.PIG);
        if (renderer == null) return;
        renderer.addLayer(new MudLayer<>(renderer));
    }
}
