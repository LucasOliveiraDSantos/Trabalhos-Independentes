package br.lucas.jadetransmutavel.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class MembraneRenderer implements GeoAnimatable, GeoRenderer<MembraneRenderer> {
   public static final MembraneRenderer INSTANCE = new MembraneRenderer();
   private static final RawAnimation TRANSFORM = RawAnimation.begin().thenPlay("animation.jadetransmutavel.transform");
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private final GeoModel<MembraneRenderer> model = new GeoModel<MembraneRenderer>() {
      public ResourceLocation getModelResource(MembraneRenderer var1) {
         return ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "geo/membrane.geo.json");
      }

      public ResourceLocation getTextureResource(MembraneRenderer var1) {
         return ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "textures/entity/membrane.png");
      }

      public ResourceLocation getAnimationResource(MembraneRenderer var1) {
         return ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "animations/membrane.animation.json");
      }
   };
   private long instanceId;
   private double tick;

   private MembraneRenderer() {
   }

   public void restart(double var1) {
      this.instanceId = System.currentTimeMillis();
      this.tick = var1;
   }

   public void render(PoseStack var1, MultiBufferSource var2, float var3, int var4) {
      RenderType var5 = RenderType.entityTranslucent(this.getTextureLocation(this));
      VertexConsumer var6 = var2.getBuffer(var5);
      var1.pushPose();
      var1.scale(0.0625F, 0.0625F, 0.0625F);
      this.defaultRender(var1, this, var2, var5, var6, 0.0F, var3, var4);
      var1.popPose();
   }

   public void registerControllers(ControllerRegistrar var1) {
      var1.add(new AnimationController(this, "transform", 0, var0 -> var0.setAndContinue(TRANSFORM)));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public double getTick(Object var1) {
      return this.tick;
   }

   public GeoModel<MembraneRenderer> getGeoModel() {
      return this.model;
   }

   public MembraneRenderer getAnimatable() {
      return this;
   }

   public long getInstanceId(MembraneRenderer var1) {
      return this.instanceId;
   }

   public void fireCompileRenderLayersEvent() {
   }

   public boolean firePreRenderEvent(PoseStack var1, BakedGeoModel var2, MultiBufferSource var3, float var4, int var5) {
      return false;
   }

   public void firePostRenderEvent(PoseStack var1, BakedGeoModel var2, MultiBufferSource var3, float var4, int var5) {
   }

   public void updateAnimatedTextureFrame(MembraneRenderer var1) {
   }
}
