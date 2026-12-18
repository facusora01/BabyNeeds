package com.babyneeds.fabric;

import net.minecraft.nbt.CompoundTag;

/** What the entity mixin adds to every entity: a tag that is saved with it. */
public interface DataHolder {
    CompoundTag babyneeds$data();
}
