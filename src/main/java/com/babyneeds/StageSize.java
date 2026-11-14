package com.babyneeds;

import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;

/**
 * Makes the hitbox grow with the animal. Vanilla only knows baby and adult; the four stages are
 * drawn at four sizes, and without this a calf drawn at sixty percent still had the full baby box
 * around it - clicks landed on air and the animal fit through gaps it looked too big for.
 *
 * Both sides have to agree on the box or the client predicts collisions the server does not have,
 * so each reads the stage from where it lives: persistent data on the server, the synced cache on
 * the client. Whenever the stage changes, the side that learns of it refreshes the dimensions.
 */
@Mod.EventBusSubscriber(modid = BabyNeeds.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StageSize {

    private StageSize() {
    }

    @SubscribeEvent
    static void onSize(EntityEvent.Size event) {
        Entity entity = event.getEntity();
        if (!AnimalState.isSupported(entity) || Config.UNINSTALL_MODE.get()) return;

        GrowthStage stage = entity.level().isClientSide()
                ? DistExecutor.unsafeCallWhenOn(Dist.CLIENT, () -> () -> ClientStageCache.stageOf(entity.getId()))
                // Fires from the constructor too, before there is any data to read.
                : AnimalState.isInitialized(entity) ? AnimalState.stage(entity) : null;
        if (stage == null || stage.renderScale() == 1.0f) return;

        event.setNewSize(event.getNewSize().scale(stage.renderScale()), true);
    }
}
