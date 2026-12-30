package br.lucas.jadetransmutavel.mixin;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import br.lucas.jadetransmutavel.client.anim.MovementFx;

/** Aplica nossas poses DEPOIS do setupAnim vanilla (senão ele sobrescreve). */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",
            at = @At("TAIL"))
    private void jadePose(LivingEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch,
                          CallbackInfo ci) {
        if (entity instanceof Player player) {
            MovementFx.applyPose((PlayerModel<?>) (Object) this, player, ageInTicks);
        }
    }
}
