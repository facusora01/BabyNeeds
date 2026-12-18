package com.babyneeds;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MushroomCowRenderer;

/**
 * The mooshroom's renderer with the pawing model. Its mushroom layer asks the renderer for the model
 * each frame, so the mushrooms stay on the head of the new one.
 */
public class PosedMooshroomRenderer extends MushroomCowRenderer {

    public PosedMooshroomRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new PosedCowModel<>(context.bakeLayer(ModelLayers.MOOSHROOM));
    }
}
