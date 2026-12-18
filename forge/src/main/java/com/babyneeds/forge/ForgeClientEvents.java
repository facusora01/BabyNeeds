package com.babyneeds.forge;

import com.babyneeds.BabyNeeds;
import com.babyneeds.ClientRenderEvents;
import com.babyneeds.ClientStageCache;
import com.babyneeds.MudPrints;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Hands Forge's client events to the mod's common code. */
@Mod.EventBusSubscriber(modid = BabyNeeds.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ForgeClientEvents {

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
    static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            MudPrints.onClientTick();
        }
    }
}
