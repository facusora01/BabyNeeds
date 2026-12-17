package com.babyneeds.fabric.mixin;

import com.babyneeds.fabric.DataHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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
    private void babyneeds$save(ValueOutput output, CallbackInfo ci) {
        if (babyneeds$data != null && !babyneeds$data.isEmpty()) {
            output.store(KEY, CompoundTag.CODEC, babyneeds$data.copy());
        }
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void babyneeds$load(ValueInput input, CallbackInfo ci) {
        input.read(KEY, CompoundTag.CODEC).or(() -> input.read("NeoForgeData", CompoundTag.CODEC))
                .ifPresent(data -> babyneeds$data = data.copy());
    }
}
