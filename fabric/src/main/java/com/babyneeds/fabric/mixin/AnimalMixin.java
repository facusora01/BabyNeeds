package com.babyneeds.fabric.mixin;

import com.babyneeds.AnimalEvents;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Forge's BabyEntitySpawnEvent: the mod sees every bred baby before it enters the world. */
@Mixin(Animal.class)
public abstract class AnimalMixin {

    @WrapOperation(method = "spawnChildFromBreeding",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/Animal;getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/AgeableMob;"))
    private AgeableMob babyneeds$onBirth(Animal self, ServerLevel level, AgeableMob partner,
                                         Operation<AgeableMob> original) {
        AgeableMob child = original.call(self, level, partner);
        Animal mate = (Animal) partner;
        if (AnimalEvents.onBabySpawn(self, mate, child)) {
            // What Forge does with a cancelled birth: both parents back on cooldown, out of love.
            self.setAge(6000);
            mate.setAge(6000);
            self.resetLove();
            mate.resetLove();
            return null;
        }
        return child;
    }
}
