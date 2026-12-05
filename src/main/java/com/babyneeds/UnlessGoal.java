package com.babyneeds;

import java.util.function.Predicate;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;

/**
 * Switches a vanilla goal off while a condition holds. Two uses: panic is off while a mother is
 * defending her baby (hitting a mother who was charging you used to turn her round and end the
 * fight she chose), and temptation is off while an animal is afraid (a cow hit five seconds ago
 * came straight back for the wheat in the hand that hit it).
 */
public class UnlessGoal extends Goal {

    private final Animal animal;
    private final Goal inner;
    private final Predicate<Animal> blocked;

    public UnlessGoal(Animal animal, Goal inner, Predicate<Animal> blocked) {
        this.animal = animal;
        this.inner = inner;
        this.blocked = blocked;
        setFlags(inner.getFlags());
    }

    private boolean blocked() {
        return blocked.test(animal);
    }

    @Override
    public boolean canUse() {
        return !blocked() && inner.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return !blocked() && inner.canContinueToUse();
    }

    @Override
    public boolean isInterruptable() {
        return inner.isInterruptable();
    }

    @Override
    public void start() {
        inner.start();
    }

    @Override
    public void stop() {
        inner.stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return inner.requiresUpdateEveryTick();
    }

    @Override
    public void tick() {
        inner.tick();
    }
}
