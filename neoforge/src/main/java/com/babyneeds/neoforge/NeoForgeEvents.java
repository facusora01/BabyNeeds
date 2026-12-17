package com.babyneeds.neoforge;

import com.babyneeds.AnimalEvents;
import com.babyneeds.BabyNeeds;
import com.babyneeds.ModCommands;
import com.babyneeds.Motherhood;
import com.babyneeds.PastureRegrowth;
import com.babyneeds.WallowEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import com.babyneeds.LegacyDataFiles;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Hands NeoForge's game events to the mod's common code. */
@EventBusSubscriber(modid = BabyNeeds.MODID)
public class NeoForgeEvents {

    @SubscribeEvent
    static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        AnimalEvents.onEntityJoinLevel(event.getLevel(), event.getEntity());
    }

    @SubscribeEvent
    static void onBabySpawn(BabyEntitySpawnEvent event) {
        if (AnimalEvents.onBabySpawn(event.getParentA(), event.getParentB(), event.getChild())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void onStartTracking(PlayerEvent.StartTracking event) {
        AnimalEvents.onStartTracking(event.getEntity(), event.getTarget());
    }

    @SubscribeEvent
    static void onLivingTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof LivingEntity living) {
            AnimalEvents.onLivingTick(living);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void onLivingDrops(LivingDropsEvent event) {
        AnimalEvents.onLivingDrops(event.getEntity(), event.getSource(), event.getDrops());
    }

    @SubscribeEvent
    static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        AnimalEvents.Interaction interaction =
                new AnimalEvents.Interaction(event.getEntity(), event.getTarget(), event.getItemStack());
        AnimalEvents.onEntityInteract(interaction);
        if (interaction.isCanceled()) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    @SubscribeEvent
    static void onLivingAttack(LivingIncomingDamageEvent event) {
        if (AnimalEvents.onCactus(event.getEntity(), event.getSource())) {
            event.setCanceled(true);
            return;
        }
        Motherhood.onDefenderAttacks(event.getEntity(), event.getSource());
    }

    @SubscribeEvent
    static void onLivingDeath(LivingDeathEvent event) {
        AnimalEvents.onPreyKilled(event.getEntity(), event.getSource());
    }

    @SubscribeEvent
    static void onLivingHurt(LivingDamageEvent.Pre event) {
        Motherhood.onLivingHurt(event.getEntity(), event.getSource());
        Motherhood.onHerdAlarm(event.getEntity(), event.getSource());
    }

    @SubscribeEvent
    static void onRegisterCommands(RegisterCommandsEvent event) {
        ModCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            PastureRegrowth.onLevelTick(level);
        }
    }

    @SubscribeEvent
    static void onServerTick(ServerTickEvent.Post event) {
        WallowEvents.onServerTick(event.getServer());
    }

    @SubscribeEvent
    static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        WallowEvents.onBlockChanged(event.getLevel(), event.getPos());
    }

    @SubscribeEvent
    static void onBlockBroken(BreakBlockEvent event) {
        WallowEvents.onBlockChanged(event.getLevel(), event.getPos());
    }

    @SubscribeEvent
    static void onLevelLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level) LegacyDataFiles.onLevelLoad(level);
    }
}
