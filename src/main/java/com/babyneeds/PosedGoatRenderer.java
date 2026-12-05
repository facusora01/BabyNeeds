package com.babyneeds;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.GoatRenderer;

/** Vanilla's goat renderer with the model swapped for one that folds its legs. */
public class PosedGoatRenderer extends GoatRenderer {

    public PosedGoatRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new PosedGoatModel(context.bakeLayer(ModelLayers.GOAT));
    }
}
