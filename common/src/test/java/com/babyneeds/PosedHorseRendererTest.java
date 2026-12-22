package com.babyneeds;

import net.minecraft.client.renderer.entity.HorseRenderer;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class PosedHorseRendererTest {

    /** Galosphere casts the horse's renderer to vanilla's and crashed the game when it was not one (#120). */
    @Test
    public void isAVanillaHorseRenderer() {
        assertTrue(HorseRenderer.class.isAssignableFrom(PosedHorseRenderer.class));
    }
}
