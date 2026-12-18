package com.babyneeds.fabric;

import com.babyneeds.ClientStageCache;
import com.babyneeds.MudLayer;
import com.babyneeds.MudPrints;
import com.babyneeds.PosedChickenRenderer;
import com.babyneeds.PosedCowRenderer;
import com.babyneeds.PosedGoatRenderer;
import com.babyneeds.PosedHorseRenderer;
import com.babyneeds.PosedLlamaRenderer;
import com.babyneeds.PosedMooshroomRenderer;
import com.babyneeds.PosedPigRenderer;
import com.babyneeds.PosedSheepRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;

public class BabyNeedsFabricClient implements ClientModInitializer {

    @Override
    @SuppressWarnings("unchecked")
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(StagePacket.TYPE,
                (packet, player, responseSender) -> ClientStageCache.accept(packet.payload()));

        EntityRendererRegistry.register(EntityType.PIG, PosedPigRenderer::new);
        EntityRendererRegistry.register(EntityType.COW, PosedCowRenderer::new);
        EntityRendererRegistry.register(EntityType.MOOSHROOM, PosedMooshroomRenderer::new);
        EntityRendererRegistry.register(EntityType.SHEEP, PosedSheepRenderer::new);
        EntityRendererRegistry.register(EntityType.GOAT, PosedGoatRenderer::new);
        EntityRendererRegistry.register(EntityType.CHICKEN, PosedChickenRenderer::new);
        EntityRendererRegistry.register(EntityType.LLAMA, PosedLlamaRenderer::new);
        EntityRendererRegistry.register(EntityType.HORSE, PosedHorseRenderer::new);
        EntityRendererRegistry.register(EntityType.DONKEY,
                context -> new PosedHorseRenderer.Chested<>(context, 0.87f, ModelLayers.DONKEY));
        EntityRendererRegistry.register(EntityType.MULE,
                context -> new PosedHorseRenderer.Chested<>(context, 0.92f, ModelLayers.MULE));

        // The mud coating rides on whatever renders the pig, as on Forge.
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (type == EntityType.PIG) {
                LivingEntityRenderer<Pig, EntityModel<Pig>> pig = (LivingEntityRenderer<Pig, EntityModel<Pig>>) renderer;
                helper.register(new MudLayer<>(pig));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> MudPrints.onClientTick());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientStageCache.onLevelUnload());

        MurkyWaterRendering.install();
    }
}
