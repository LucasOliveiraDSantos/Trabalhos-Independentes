package br.lucas.jadetransmutavel.mixin;

import br.lucas.jadetransmutavel.client.anim.CinematicFx;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin implements CinematicFx.CameraBridge.Accessor {
   @Shadow
   protected abstract void setPosition(double var1, double var3, double var5);

   @Shadow
   protected abstract void setRotation(float var1, float var2);

   @Override
   public void jadetransmutavel$set(Vec3 var1, float var2, float var3) {
      this.setPosition(var1.x, var1.y, var1.z);
      this.setRotation(var2, var3);
   }

   @Inject(method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V", at = @At("TAIL"))
   private void jadeCinematicCamera(BlockGetter var1, Entity var2, boolean var3, boolean var4, float var5, CallbackInfo var6) {
      CinematicFx.applyCamera((Camera)this, var5);
   }
}
