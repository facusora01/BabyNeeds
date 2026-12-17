package com.babyneeds.fabric;

import com.babyneeds.ClientStageCache;
import com.babyneeds.MudLayer;
import com.babyneeds.MudPrints;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EntityType;

/** Poses come from the model mixins in common; here only the packet, the mud and the water. */
public class BabyNeedsFabricClient implements ClientModInitializer {

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(StagePacket.TYPE,
                (packet, context) -> ClientStageCache.accept(packet.payload()));

        // The mud coating rides on whatever renders the pig, as on Forge.
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (type == EntityType.PIG && renderer instanceof PigRenderer pig) {
                // The helper is typed per renderer and Fabric hands it over unparameterised.
                RenderLayer layer = new MudLayer<>(pig);
                helper.register(layer);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> MudPrints.onClientTick());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientStageCache.onLevelUnload());

        MurkyWaterRendering.install();
    }
}
