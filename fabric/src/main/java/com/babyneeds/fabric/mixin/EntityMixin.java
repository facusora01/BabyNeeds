package com.babyneeds.fabric.mixin;

import com.babyneeds.fabric.DataHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives every entity the saved tag Forge and NeoForge have built in. It is written under Forge's
 * key, {@code ForgeData}, so a world moves between Fabric and Forge without losing a calf, and a
 * world from NeoForge ({@code NeoForgeData}) is read as well.
 */
@Mixin(Entity.class)
public abstract class EntityMixin implements DataHolder {
    @Unique
    private static final String KEY = "ForgeData";
    @Unique
    private CompoundTag babyneeds$data;

    @Override
    public CompoundTag babyneeds$data() {
        if (babyneeds$data == null) babyneeds$data = new CompoundTag();
        return babyneeds$data;
    }

    @Inject(method = "saveWithoutId", at = @At("HEAD"))
    private void babyneeds$save(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        if (babyneeds$data != null && !babyneeds$data.isEmpty()) {
            tag.put(KEY, babyneeds$data.copy());
        }
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void babyneeds$load(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains(KEY, Tag.TAG_COMPOUND)) {
            babyneeds$data = tag.getCompound(KEY).copy();
        } else if (tag.contains("NeoForgeData", Tag.TAG_COMPOUND)) {
            babyneeds$data = tag.getCompound("NeoForgeData").copy();
        }
    }
}
