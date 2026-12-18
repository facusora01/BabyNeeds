package com.babyneeds.neoforge;

import com.babyneeds.BabyNeeds;
import com.babyneeds.Config;
import com.babyneeds.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(BabyNeeds.MODID)
public class BabyNeedsNeoForge {

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(BabyNeeds.MODID);

    public BabyNeedsNeoForge(IEventBus modEventBus, ModContainer container) {
        // Same file name as on Forge (babyneeds-common.toml), so a pack moving over keeps its settings.
        // 26.3 renamed COMMON to LOCAL, whose default name would be babyneeds-local.toml.
        container.registerConfig(ModConfig.Type.LOCAL, (ModConfigSpec) Config.SPEC, BabyNeeds.MODID + "-common.toml");

        ModBlocks.GRAZED_DIRT = BLOCKS.register(ModBlocks.GRAZED_DIRT_ID,
                id -> ModBlocks.createGrazedDirt(ResourceKey.create(Registries.BLOCK, id)));
        BLOCKS.register(modEventBus);

        modEventBus.addListener(this::onAttributeModify);
        modEventBus.addListener(NeoForgeNetwork::register);
    }

    private void onAttributeModify(EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            if (!event.has(type, Attributes.ATTACK_DAMAGE)) {
                event.add(type, Attributes.ATTACK_DAMAGE, BabyNeeds.ANIMAL_ATTACK_DAMAGE);
            }
        }
    }
}
