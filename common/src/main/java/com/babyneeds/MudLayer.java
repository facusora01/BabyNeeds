package com.babyneeds;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;

/**
 * The mud a pig picks up from rolling in a wallow: splotches of wet silt drawn over the animal's
 * own model, with an opacity that is how filthy it is, so a pig fresh out of the mud is caked and
 * one that has been dry for a while is barely marked.
 *
 * It fades as the pig dries off and washes away in clean water, so the coating is a live readout of
 * what the animal has been doing rather than a permanent skin swap.
 *
 * Each vanilla pig texture (one per variant since 1.21.5, which piglets share) has its own overlay,
 * laid out on that texture's UV by {@code tools/mud/mud.js}, so mud gathers on the legs, the belly
 * and the snout. A pig from another mod, with no overlay, gets a plain brown wash instead.
 */
public class MudLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {

    private static final String VANILLA_PIGS = "textures/entity/pig/";

    /** Wet silt for the fallback wash: dark, desaturated brown. */
    private static final int RED = 87;
    private static final int GREEN = 66;
    private static final int BLUE = 38;
    /** The fallback wash is never fully opaque - some of the animal underneath should show through. */
    private static final float WASH_MAX_ALPHA = 0.85f;

    /** Vanilla pig texture to its mud overlay, or to null when there is none. */
    private static final Map<ResourceLocation, ResourceLocation> OVERLAYS = new ConcurrentHashMap<>();

    /** The renderer this layer sits on, asked each frame for the pig's texture: one per variant. */
    private final LivingEntityRenderer<?, S, M> renderer;

    public MudLayer(LivingEntityRenderer<?, S, M> renderer) {
        super(renderer);
        this.renderer = renderer;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int packedLight, S state,
                       float yRot, float xRot) {
        Entity entity = PosedState.entityOf(state);
        if (state.isInvisible || entity == null) return;

        ClientStageCache.Entry entry = ClientStageCache.peek(entity.getId());
        if (entry == null) return;

        float muddiness = entry.muddiness();
        if (muddiness <= 0.02f) return;

        ResourceLocation skin = renderer.getTextureLocation(state);
        ResourceLocation overlay = OVERLAYS.computeIfAbsent(skin, MudLayer::overlayFor);
        int color = overlay != null
                ? ARGB.color(Math.round(muddiness * 255.0f), 255, 255, 255)
                : ARGB.color(Math.round(muddiness * WASH_MAX_ALPHA * 255.0f), RED, GREEN, BLUE);
        // Since 1.21.10 the short submitModel takes the outline colour, not a tint: the mud needs
        // the long form. order(1) draws it after the body, as vanilla's slime outer layer does.
        collector.order(1).submitModel(getParentModel(), state, pose,
                RenderType.entityTranslucent(overlay != null ? overlay : skin),
                packedLight, OverlayTexture.NO_OVERLAY, color, null, 0, null);
    }

    /** {@code minecraft:textures/entity/pig/warm_pig.png} -> {@code babyneeds:textures/entity/pig_mud/warm_pig.png}. */
    private static ResourceLocation overlayFor(ResourceLocation skin) {
        if (!skin.getNamespace().equals("minecraft") || !skin.getPath().startsWith(VANILLA_PIGS)) return null;
        return ResourceLocation.fromNamespaceAndPath(BabyNeeds.MODID,
                "textures/entity/pig_mud/" + skin.getPath().substring(VANILLA_PIGS.length()));
    }
}
