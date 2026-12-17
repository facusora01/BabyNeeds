package com.babyneeds.forge;

import com.babyneeds.*;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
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

    /**
     * Swaps in the pig renderer whose model can sit. Registered rather than patched: the only thing
     * that changes is the model, and a sitting pose has to be applied from inside setupAnim because
     * the render event fires before vanilla writes the standing one.
     */
    @SubscribeEvent
    static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityType.PIG, PosedPigRenderer::new);
        event.registerEntityRenderer(EntityType.COW, PosedCowRenderer::new);
        event.registerEntityRenderer(EntityType.MOOSHROOM, PosedMooshroomRenderer::new);
        event.registerEntityRenderer(EntityType.SHEEP, PosedSheepRenderer::new);
        event.registerEntityRenderer(EntityType.GOAT, PosedGoatRenderer::new);
        event.registerEntityRenderer(EntityType.CHICKEN, PosedChickenRenderer::new);
        event.registerEntityRenderer(EntityType.LLAMA, PosedLlamaRenderer::new);
        event.registerEntityRenderer(EntityType.HORSE, PosedHorseRenderer::new);
        event.registerEntityRenderer(EntityType.DONKEY,
                context -> new PosedHorseRenderer.Chested<>(context, 0.87f, ModelLayers.DONKEY));
        event.registerEntityRenderer(EntityType.MULE,
                context -> new PosedHorseRenderer.Chested<>(context, 0.92f, ModelLayers.MULE));
    }

    /** Bolts the mud coating onto the pig renderer rather than replacing it. */
    @SubscribeEvent
    static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        LivingEntityRenderer<Pig, EntityModel<Pig>> renderer = event.getEntityRenderer(EntityType.PIG);
        if (renderer == null) return;
        renderer.addLayer(new MudLayer<>(renderer));
    }
}
