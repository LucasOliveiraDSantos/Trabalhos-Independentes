package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Membrana de transformação animada por keyframes do GeckoLib:
 * anéis e tentáculos que envolvem o jogador durante a troca de armadura.
 */
public final class MembraneRenderer implements GeoAnimatable, GeoRenderer<MembraneRenderer> {
    public static final MembraneRenderer INSTANCE = new MembraneRenderer();
    private static final RawAnimation TRANSFORM =
            RawAnimation.begin().thenPlay("animation.jadetransmutavel.transform");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final GeoModel<MembraneRenderer> model = new GeoModel<>() {
        @Override
        public ResourceLocation getModelResource(MembraneRenderer animatable) {
            return ResourceLocation.fromNamespaceAndPath(
                    JadeTransmutavel.MODID, "geo/membrane.geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(MembraneRenderer animatable) {
            return ResourceLocation.fromNamespaceAndPath(
                    JadeTransmutavel.MODID, "textures/entity/membrane.png");
        }

        @Override
        public ResourceLocation getAnimationResource(MembraneRenderer animatable) {
            return ResourceLocation.fromNamespaceAndPath(
                    JadeTransmutavel.MODID, "animations/membrane.animation.json");
        }
    };
    private long instanceId;
    private double tick;

    private MembraneRenderer() {}

    public void restart(double currentTick) {
        instanceId = System.currentTimeMillis();
        tick = currentTick;
    }

    public void render(PoseStack pose, MultiBufferSource buffer, float partialTick, int light) {
        RenderType type = RenderType.entityTranslucent(getTextureLocation(this));
        VertexConsumer vertices = buffer.getBuffer(type);
        pose.pushPose();
        pose.scale(0.0625F, 0.0625F, 0.0625F);
        defaultRender(pose, this, buffer, type, vertices, 0.0F, partialTick, light);
        pose.popPose();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "transform", 0,
                state -> state.setAndContinue(TRANSFORM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object object) {
        return tick;
    }

    @Override
    public GeoModel<MembraneRenderer> getGeoModel() {
        return model;
    }

    @Override
    public MembraneRenderer getAnimatable() {
        return this;
    }

    @Override
    public long getInstanceId(MembraneRenderer animatable) {
        return instanceId;
    }

    @Override
    public void fireCompileRenderLayersEvent() {
    }

    @Override
    public boolean firePreRenderEvent(PoseStack pose, BakedGeoModel model,
                                      MultiBufferSource buffer, float partialTick, int light) {
        return false;
    }

    @Override
    public void firePostRenderEvent(PoseStack pose, BakedGeoModel model,
                                    MultiBufferSource buffer, float partialTick, int light) {
    }

    @Override
    public void updateAnimatedTextureFrame(MembraneRenderer animatable) {
    }
}
