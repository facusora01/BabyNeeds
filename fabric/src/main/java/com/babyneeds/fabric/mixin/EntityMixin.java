package com.babyneeds.fabric.mixin;

import com.babyneeds.StageSize;
import com.babyneeds.fabric.DataHolder;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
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

    // Before the animal reads its age back: that refreshes the box, which asks for the stage.
    @Inject(method = "load", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V"))
    private void babyneeds$load(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains(KEY, Tag.TAG_COMPOUND)) {
            babyneeds$data = tag.getCompound(KEY).copy();
        } else if (tag.contains("NeoForgeData", Tag.TAG_COMPOUND)) {
            babyneeds$data = tag.getCompound("NeoForgeData").copy();
        }
    }

    /** Forge's EntityEvent.Size: the hitbox follows the growth stage. */
    @ModifyExpressionValue(method = "refreshDimensions", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getDimensions(Lnet/minecraft/world/entity/Pose;)Lnet/minecraft/world/entity/EntityDimensions;"))
    private EntityDimensions babyneeds$stageSize(EntityDimensions size) {
        float scale = StageSize.scaleOf((Entity) (Object) this);
        return scale == 1.0f ? size : size.scale(scale);
    }
}
