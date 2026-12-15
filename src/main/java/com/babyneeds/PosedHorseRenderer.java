package com.babyneeds;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ChestedHorseModel;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.ChestedHorseRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HorseMarkingLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

/**
 * Vanilla's horse, but one lying on its chest has its legs folded under it: the forelegs bent back
 * under the chest, the hind legs forward under the belly. Vanilla's HorseRenderer is final, so this
 * is a copy of it with the posed model; the armour, drawn by its own model, gets the same pose.
 * Donkeys and mules use {@link Chested}.
 */
public class PosedHorseRenderer extends AbstractHorseRenderer<Horse, HorseModel<Horse>> {

    public PosedHorseRenderer(EntityRendererProvider.Context context) {
        super(context, new Model<>(context.bakeLayer(ModelLayers.HORSE)), 1.1f);
        this.addLayer(new HorseMarkingLayer(this));
        this.addLayer(new ArmorLayer(this, new Model<>(context.bakeLayer(ModelLayers.HORSE_ARMOR))));
    }

    @Override
    public ResourceLocation getTextureLocation(Horse horse) {
        String variant = switch (horse.getVariant()) {
            case WHITE -> "white";
            case CREAMY -> "creamy";
            case CHESTNUT -> "chestnut";
            case BROWN -> "brown";
            case BLACK -> "black";
            case GRAY -> "gray";
            case DARK_BROWN -> "darkbrown";
        };
        return new ResourceLocation("textures/entity/horse/horse_" + variant + ".png");
    }

    /** The donkey and the mule: vanilla's renderer, with the posed model. */
    public static class Chested<T extends AbstractChestedHorse> extends ChestedHorseRenderer<T> {

        public Chested(EntityRendererProvider.Context context, float scale, ModelLayerLocation layer) {
            super(context, scale, layer);
            this.model = new ChestedModel<>(context.bakeLayer(layer));
        }
    }

    static class Model<T extends AbstractHorse> extends HorseModel<T> {
        private final Legs legs;

        Model(ModelPart root) {
            super(root);
            this.legs = new Legs(root);
        }

        @Override
        public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                              float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            legs.fold(LegFold.bed(entity));
        }
    }

    static class ChestedModel<T extends AbstractChestedHorse> extends ChestedHorseModel<T> {
        private final Legs legs;

        ChestedModel(ModelPart root) {
            super(root);
            this.legs = new Legs(root);
        }

        @Override
        public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                              float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            legs.fold(LegFold.bed(entity));
        }
    }

    /**
     * The eight legs of the horse model: a foal is drawn with its own, the same boxes stretched to
     * twice the length, so they fold to a quarter instead of a half. Vanilla moves the forelegs'
     * pivots every frame (they swing up when the horse rears) and copies all four onto the foal's,
     * but never moves the hind ones.
     */
    private static final class Legs {
        private final ModelPart[] front;
        private final ModelPart[] hind;
        private final ModelPart[] babyFront;
        private final ModelPart[] babyHind;

        Legs(ModelPart root) {
            front = new ModelPart[]{root.getChild("right_front_leg"), root.getChild("left_front_leg")};
            hind = new ModelPart[]{root.getChild("right_hind_leg"), root.getChild("left_hind_leg")};
            babyFront = new ModelPart[]{root.getChild("right_front_baby_leg"), root.getChild("left_front_baby_leg")};
            babyHind = new ModelPart[]{root.getChild("right_hind_baby_leg"), root.getChild("left_hind_baby_leg")};
        }

        void fold(float bed) {
            for (int i = 0; i < 2; i++) {
                foldFront(front[i], bed, 0.5f);
                foldFront(babyFront[i], bed, 0.25f);
                foldHind(hind[i], bed, 0.5f);
                foldHind(babyHind[i], bed, 0.25f);
            }
        }

        private static void foldFront(ModelPart leg, float bed, float length) {
            LegFold.tuck(leg, bed, 90.0f, leg.y, leg.z, 15.1f, -10.0f, length);
        }

        private static void foldHind(ModelPart leg, float bed, float length) {
            LegFold.tuck(leg, bed, -90.0f, leg.getInitialPose().y, leg.getInitialPose().z, 14.0f, 7.0f, length);
        }
    }

    /** Vanilla's HorseArmorLayer, unchanged but for the model it draws. */
    private static class ArmorLayer extends RenderLayer<Horse, HorseModel<Horse>> {
        private final Model<Horse> model;

        ArmorLayer(RenderLayerParent<Horse, HorseModel<Horse>> parent, Model<Horse> model) {
            super(parent);
            this.model = model;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Horse horse, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw,
                           float headPitch) {
            ItemStack stack = horse.getBodyArmorItem();
            if (!(stack.getItem() instanceof AnimalArmorItem armor)
                    || armor.getBodyType() != AnimalArmorItem.BodyType.EQUESTRIAN) return;
            getParentModel().copyPropertiesTo(model);
            model.prepareMobModel(horse, limbSwing, limbSwingAmount, partialTick);
            model.setupAnim(horse, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float r = 1.0f, g = 1.0f, b = 1.0f;
            if (stack.is(ItemTags.DYEABLE)) {
                int color = DyedItemColor.getOrDefault(stack, -6265536);
                r = FastColor.ARGB32.red(color) / 255.0f;
                g = FastColor.ARGB32.green(color) / 255.0f;
                b = FastColor.ARGB32.blue(color) / 255.0f;
            }
            VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(armor.getTexture()));
            model.renderToBuffer(pose, buffer, light, OverlayTexture.NO_OVERLAY, r, g, b, 1.0f);
        }
    }
}
