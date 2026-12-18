package com.babyneeds.neoforge.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A world played with the Forge build keeps the mod's state under {@code ForgeData}; NeoForge reads
 * only {@code NeoForgeData}. Copied over once on load, so a calf carried across keeps its stage,
 * its mother and its milk. The next save writes it under NeoForge's key.
 */
@Mixin(Entity.class)
public abstract class EntityMixin {
    private static final String ROOT = "BabyNeeds";

    @Inject(method = "load", at = @At("TAIL"))
    private void babyneeds$migrateForgeData(CompoundTag tag, CallbackInfo ci) {
        CompoundTag forge = tag.getCompoundOrEmpty("ForgeData");
        if (forge.getCompound(ROOT).isEmpty()) return;
        CompoundTag data = ((Entity) (Object) this).getPersistentData();
        if (!data.contains(ROOT)) {
            data.put(ROOT, forge.getCompoundOrEmpty(ROOT).copy());
        }
    }
}
