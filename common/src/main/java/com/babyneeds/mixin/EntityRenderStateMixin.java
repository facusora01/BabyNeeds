package com.babyneeds.mixin;


import com.babyneeds.PosedState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public class EntityRenderStateMixin implements PosedState {

    @Unique
    private Entity babyneeds$entity;

    @Override
    public Entity babyneeds$entity() {
        return babyneeds$entity;
    }

    @Override
    public void babyneeds$setEntity(Entity entity) {
        this.babyneeds$entity = entity;
    }
}
