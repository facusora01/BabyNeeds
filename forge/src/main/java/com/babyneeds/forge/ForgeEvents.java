package com.babyneeds.forge;

import com.babyneeds.AnimalEvents;
import com.babyneeds.BabyNeeds;
import com.babyneeds.LegacyDataFiles;
import com.babyneeds.ModCommands;
import com.babyneeds.Motherhood;
import com.babyneeds.PastureRegrowth;
import com.babyneeds.WallowEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.listener.Priority;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Hands Forge's game events to the mod's common code. */
@Mod.EventBusSubscriber(modid = BabyNeeds.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeEvents {

    @SubscribeEvent
    static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        AnimalEvents.onEntityJoinLevel(event.getLevel(), event.getEntity());
    }

    @SubscribeEvent
    static boolean onBabySpawn(BabyEntitySpawnEvent event) {
        return AnimalEvents.onBabySpawn(event.getParentA(), event.getParentB(), event.getChild());
    }

    @SubscribeEvent
    static void onStartTracking(PlayerEvent.StartTracking event) {
        AnimalEvents.onStartTracking(event.getEntity(), event.getTarget());
    }

    @SubscribeEvent
    static void onLivingTick(LivingEvent.LivingTickEvent event) {
        AnimalEvents.onLivingTick(event.getEntity());
    }

    @SubscribeEvent(priority = Priority.HIGHEST)
    static void onLivingDrops(LivingDropsEvent event) {
        AnimalEvents.onLivingDrops(event.getEntity(), event.getSource(), event.getDrops());
    }

    @SubscribeEvent
    static boolean onEntityInteract(PlayerInteractEvent.EntityInteractSpecific event) {
        AnimalEvents.Interaction interaction =
                new AnimalEvents.Interaction(event.getEntity(), event.getTarget(), event.getItemStack());
        AnimalEvents.onEntityInteract(interaction);
        if (!interaction.isCanceled()) return false;
        event.setCancellationResult(InteractionResult.SUCCESS);
        return true;
    }

    @SubscribeEvent
    static boolean onLivingAttack(LivingAttackEvent event) {
        if (AnimalEvents.onCactus(event.getEntity(), event.getSource())) return true;
        Motherhood.onDefenderAttacks(event.getEntity(), event.getSource());
        return false;
    }

    @SubscribeEvent
    static void onLivingDeath(LivingDeathEvent event) {
        AnimalEvents.onPreyKilled(event.getEntity(), event.getSource());
    }

    @SubscribeEvent
    static void onLivingHurt(LivingHurtEvent event) {
        Motherhood.onLivingHurt(event.getEntity(), event.getSource());
        Motherhood.onHerdAlarm(event.getEntity(), event.getSource());
    }

    @SubscribeEvent
    static void onRegisterCommands(RegisterCommandsEvent event) {
        ModCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    static void onLevelTick(TickEvent.LevelTickEvent.Post event) {
        if (event.level() instanceof ServerLevel level) {
            PastureRegrowth.onLevelTick(level);
        }
    }

    @SubscribeEvent
    static void onServerTick(TickEvent.ServerTickEvent.Post event) {
        WallowEvents.onServerTick(event.server());
    }

    @SubscribeEvent
    static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        WallowEvents.onBlockChanged(event.getLevel(), event.getPos());
    }

    @SubscribeEvent
    static void onBlockBroken(BlockEvent.BreakEvent event) {
        WallowEvents.onBlockChanged(event.getLevel(), event.getPos());
    }

    @SubscribeEvent
    static void onLevelLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level) LegacyDataFiles.onLevelLoad(level);
    }
}
