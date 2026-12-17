package com.babyneeds.forge;

import com.babyneeds.BabyNeeds;
import com.babyneeds.Config;
import com.babyneeds.ModBlocks;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(BabyNeeds.MODID)
public class BabyNeedsForge {

    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BabyNeeds.MODID);

    public BabyNeedsForge() {
        BusGroup modBus = FMLJavaModLoadingContext.get().getModBusGroup();

        try {
            ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, (ForgeConfigSpec) Config.SPEC);
        } catch (Exception e) {
            BabyNeeds.LOGGER.error("Failed to register config", e);
        }

        ModBlocks.GRAZED_DIRT = BLOCKS.register(ModBlocks.GRAZED_DIRT_ID,
                () -> ModBlocks.createGrazedDirt(BLOCKS.key(ModBlocks.GRAZED_DIRT_ID)));
        BLOCKS.register(modBus);

        FMLCommonSetupEvent.getBus(modBus).addListener(this::onCommonSetup);
        EntityAttributeModificationEvent.getBus(modBus).addListener(this::onAttributeModify);
    }

    private void onAttributeModify(EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            if (!event.has(type, Attributes.ATTACK_DAMAGE)) {
                event.add(type, Attributes.ATTACK_DAMAGE, BabyNeeds.ANIMAL_ATTACK_DAMAGE);
            }
        }
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        ForgeNetwork.register();
        BabyNeeds.LOGGER.info("BabyNeeds setup complete.");
    }
}
