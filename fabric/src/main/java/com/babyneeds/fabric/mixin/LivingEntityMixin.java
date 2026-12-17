package com.babyneeds.fabric.mixin;

import com.babyneeds.AnimalEvents;
import com.babyneeds.BabyNeeds;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    /** Forge's LivingTickEvent, at the start of every living entity's tick. */
    @Inject(method = "tick", at = @At("HEAD"))
    private void babyneeds$tick(CallbackInfo ci) {
        AnimalEvents.onLivingTick((LivingEntity) (Object) this);
    }

    /** A starved or young carcass drops less: the loot is scaled as the table rolls it. */
    @WrapOperation(method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;ZLnet/minecraft/resources/ResourceKey;Ljava/util/function/Consumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;JLjava/util/function/Consumer;)V"))
    private void babyneeds$scaleLoot(LootTable table, LootParams params, long seed, Consumer<ItemStack> out,
                                     Operation<Void> original, ServerLevel level, DamageSource source,
                                     boolean hitByPlayer, ResourceKey<LootTable> key,
                                     Consumer<ItemStack> drop) {
        original.call(table, params, seed, AnimalEvents.scaleLoot((LivingEntity) (Object) this, source, out));
    }

    /**
     * Every living thing gets an attack damage, so a mother can hurt what she charges. A type that
     * sets its own (a wolf, a polar bear) adds it later and keeps its value.
     */
    @Inject(method = "createLivingAttributes", at = @At("RETURN"))
    private static void babyneeds$attackDamage(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.getReturnValue().add(Attributes.ATTACK_DAMAGE, BabyNeeds.ANIMAL_ATTACK_DAMAGE);
    }
}
