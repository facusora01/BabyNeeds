package com.babyneeds;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * Legs folded under an animal lying on its chest: the front pair tucked back under the chest, the
 * hind pair brought forward under the belly and a little out to the side, the way a cow lies. Each
 * vanilla leg is one straight block, so "folded" means turned flat under the body.
 *
 * Before this the legs stayed straight and the whole animal sank by their length, which read as an
 * animal half buried in the ground - and on glass or a slab the legs showed straight through it.
 *
 * Folded flat, a cow's or a sheep's leg is four units thick, which is what the body now rests on;
 * see {@link Species#beddedDepth()} for how far each kind sinks to put the folded legs on the floor.
 */
final class LegFold {

    /** Front legs point straight back, under the chest. */
    private static final float FRONT = Mth.HALF_PI;
    /** Hind legs point straight forward, under the belly. */
    private static final float HIND = -Mth.HALF_PI;
    /** And out to the side, so they do not lie in the same place as the front pair. */
    private static final float HIND_SPLAY = 0.35f;

    private LegFold() {
    }

    /** How far into lying down this animal is, 0 standing to 1 down. */
    static float progress(Entity entity) {
        ClientStageCache.Entry entry = ClientStageCache.peek(entity.getId());
        return entry == null ? 0.0f : entry.bedProgress();
    }

    /**
     * Blends the legs from whatever the walk left them at into the fold. The models are shared by
     * every animal of the kind and vanilla never sets a leg's yRot, so it is written every frame,
     * standing or not, or one lying cow would leave the next standing one splay-legged.
     */
    static void apply(ModelPart rightFront, ModelPart leftFront, ModelPart rightHind, ModelPart leftHind,
                      float bed) {
        rightHind.yRot = HIND_SPLAY * bed;
        leftHind.yRot = -HIND_SPLAY * bed;
        if (bed <= 0.0f) return;
        rightFront.xRot = Mth.lerp(bed, rightFront.xRot, FRONT);
        leftFront.xRot = Mth.lerp(bed, leftFront.xRot, FRONT);
        rightHind.xRot = Mth.lerp(bed, rightHind.xRot, HIND);
        leftHind.xRot = Mth.lerp(bed, leftHind.xRot, HIND);
    }
}
