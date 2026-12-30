package br.lucas.jadetransmutavel.mixin;

import br.lucas.jadetransmutavel.client.AuraFx;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Aura da arma colada no objeto: no HEAD do render do item, a pose é
 * exatamente a da mão (1ª ou 3ª pessoa); desenhamos o modelo escalado e
 * tingido ali, e o item normal renderiza por cima em seguida.
 */
@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @Inject(method = "render(Lnet/minecraft/world/item/ItemStack;"
            + "Lnet/minecraft/world/item/ItemDisplayContext;Z"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;II"
            + "Lnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At("HEAD"))
    private void jadeWeaponAura(ItemStack stack, ItemDisplayContext context, boolean leftHand,
                                PoseStack pose, MultiBufferSource buffer, int light, int overlay,
                                BakedModel model, CallbackInfo ci) {
        AuraFx.weaponModelAura(stack, context, leftHand, pose, buffer, model);
    }
}
