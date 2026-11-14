package com.babyneeds;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;

/**
 * Switches a vanilla goal off while a mother is defending her baby. It exists for the panic goal:
 * vanilla makes any farm animal that gets hit bolt, so hitting a mother who was charging you turned
 * her straight round and ended the fight. A mother defending her calf does not run from the fight
 * she chose; once her anger runs out, being hit makes her bolt again as usual.
 */
public class UnlessDefendingGoal extends Goal {

    private final Animal animal;
    private final Goal inner;

    public UnlessDefendingGoal(Animal animal, Goal inner) {
        this.animal = animal;
        this.inner = inner;
        setFlags(inner.getFlags());
    }

    private boolean defending() {
        return AnimalState.defendTicks(animal) > 0;
    }

    @Override
    public boolean canUse() {
        return !defending() && inner.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return !defending() && inner.canContinueToUse();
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
