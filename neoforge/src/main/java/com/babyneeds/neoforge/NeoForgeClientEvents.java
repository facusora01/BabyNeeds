package com.babyneeds.neoforge;

import com.babyneeds.BabyNeeds;
import com.babyneeds.ClientRenderEvents;
import com.babyneeds.ClientStageCache;
import com.babyneeds.MudPrints;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Hands NeoForge's client events to the mod's common code. */
@EventBusSubscriber(modid = BabyNeeds.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class NeoForgeClientEvents {

    @SubscribeEvent
    static void onRenderPre(RenderLivingEvent.Pre<?, ?> event) {
        ClientRenderEvents.onRenderPre(event.getEntity(), event.getPoseStack(), event.getPartialTick());
    }

    @SubscribeEvent
    static void onRenderPost(RenderLivingEvent.Post<?, ?> event) {
        ClientRenderEvents.onRenderPost(event.getEntity(), event.getPoseStack());
    }

    @SubscribeEvent
    static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            ClientStageCache.onLevelUnload();
        }
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        MudPrints.onClientTick();
    }
}
