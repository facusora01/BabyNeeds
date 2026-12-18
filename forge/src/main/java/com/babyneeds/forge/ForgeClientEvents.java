package com.babyneeds.forge;

import com.babyneeds.BabyNeeds;
import com.babyneeds.ClientRenderEvents;
import com.babyneeds.ClientStageCache;
import com.babyneeds.MudPrints;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Hands Forge's client events to the mod's common code. */
@Mod.EventBusSubscriber(modid = BabyNeeds.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ForgeClientEvents {

    @SubscribeEvent
    static void onRenderPre(RenderLivingEvent.Pre<?, ?, ?> event) {
        ClientRenderEvents.onRenderPre(event.getState(), event.getPoseStack());
    }

    @SubscribeEvent
    static void onRenderPost(RenderLivingEvent.Post<?, ?, ?> event) {
        ClientRenderEvents.onRenderPost(event.getState(), event.getPoseStack());
    }

    @SubscribeEvent
    static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            ClientStageCache.onLevelUnload();
        }
    }

    @SubscribeEvent
    static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        MudPrints.onClientTick();
    }

    /**
     * Bolts the mud coating onto the pig renderer rather than replacing it. Since 1.21.10 this event
     * is fired on the game bus, not the mod bus.
     */
    @SubscribeEvent
    static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        PigRenderer renderer = event.getEntityRenderer(EntityTypes.PIG);
        if (renderer == null) return;
        renderer.addLayer(new com.babyneeds.MudLayer<>(renderer));
    }
}
