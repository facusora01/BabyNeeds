package com.babyneeds;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** Vanilla's cow renderer with the model swapped for one that can paw. See {@link PosedPigRenderer}. */
public class PosedCowRenderer extends CowRenderer {

    public PosedCowRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new PosedCowModel<>(context.bakeLayer(ModelLayers.COW));
    }
}
