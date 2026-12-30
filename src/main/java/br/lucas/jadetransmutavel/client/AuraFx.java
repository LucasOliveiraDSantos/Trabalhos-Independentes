package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;

/**
 * Aura estilo Dragon Ball (conceito recriado): contorno de pequenos cilindros
 * de chama condensados ao redor do corpo E da arma segurada, para todas as
 * formas do Coração Transmutável. Cada cilindrozinho é uma "coxinha" de fogo:
 * base larga ebulindo, ponta fina pra cima tremulando em alturas diferentes,
 * textura grayscale tingida no vértice com UV rolando (energySwirl).
 * Leve: ~70 quads por frame, sem partículas.
 */
@EventBusSubscriber(modid = JadeTransmutavel.MODID, value = Dist.CLIENT)
public final class AuraFx {
    private static final ResourceLocation FLAME = ResourceLocation.fromNamespaceAndPath(
            JadeTransmutavel.MODID, "textures/entity/aura_flame.png");
    // textura opaca quase branca: casca do losango visível mas translúcida
    // (a de chama é quase toda transparente e deixava a aura oca/invisível)
    private static final ResourceLocation SOLID = ResourceLocation.withDefaultNamespace(
            "textures/block/white_concrete.png");
    private static boolean renderingWeaponAura = false;
    private static final int FULL_BRIGHT = 15728880;

    private AuraFx() {}

    @EventBusSubscriber(modid = JadeTransmutavel.MODID, value = Dist.CLIENT,
            bus = EventBusSubscriber.Bus.MOD)
    public static final class Renderers {
        private Renderers() {}

        @SubscribeEvent
        public static void register(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(JadeTransmutavel.THROWN_WEAPON.get(),
                    ThrownWeaponRenderer::new);
            event.registerEntityRenderer(JadeTransmutavel.LIGHT_BOLT_ENTITY.get(),
                    LightBoltRenderer::new);
        }
    }

    /** Cor ÚNICA da aura por enquanto: ROXA (pedido do Luc; depois RGB). */
    private static int[] colorFor(String form) {
        return new int[]{195, 80, 255}; // roxo vivo/nítido
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Post event) {
      try {
        Player player = event.getEntity();
        if (player.isSpectator() || player.isInvisible()) return;
        var held = player.getMainHandItem();
        if (!(held.getItem() instanceof TransmutableItem)) return;
        String form = TransmutableItem.getForm(held);
        int[] c = colorFor(form);
        int[] light = {Math.min(255, c[0] + 80), Math.min(255, c[1] + 80), Math.min(255, c[2] + 60)};

        float t = player.tickCount + event.getPartialTick();
        PoseStack pose = event.getPoseStack();
        var buffer = event.getMultiBufferSource();
        // CRASH FIX: getBuffer de outro RenderType finaliza (flush) o batch
        // anterior; segurar dois VertexConsumers e alternar entre eles gera
        // "Not building!". Cada camada pega um consumer NOVO, em sequência,
        // e nunca reutiliza um consumer depois de outro getBuffer.
        // CONTORNO de verdade: o próprio modelo do jogador, na pose atual,
        // escalado um pouco maior e translúcido roxo. Personagem visível
        // dentro, só a borda roxa ao redor da silhueta (braços inclusos).
        float pulse = 1.0F + 0.24F * (float) Math.sin(t * 0.28F) + 0.10F * (float) Math.sin(t * 0.61F + 1.3F); // lento + exagerado
        // entityTranslucentCull: cull de backface. Os prismas têm winding
        // para DENTRO (inverted hull): as faces da frente são culled e só
        // a parede de trás desenha — atrás do jogador ela perde no depth
        // test, então o meio fica OCO (rosto/skin visíveis) e só sobra o
        // contorno roxo ao redor da silhueta.
        silhouette(event, player, buffer.getBuffer(
                RenderType.entityTranslucentCull(SOLID)), pulse, c, 190, t);
        silhouette(event, player, buffer.getBuffer(
                RenderType.entityTranslucentCull(SOLID)),
                pulse * 0.55F, light, 125, t);
        // topo dispersando para cima: línguas acima de cabeça/ombros
        topDispersion(event, player, buffer.getBuffer(
                RenderType.entityTranslucentEmissive(FLAME)), c, t);
        // aura da ARMA: desenhada no ItemRendererMixin, a partir do modelo
        // real na mão (escalado + tingido) — cola em 1ª e 3ª pessoa.
        // campo de força do escudo: bolha roxa translúcida ao redor,
        // enquanto segura botão direito na forma shield
        // campo de força do escudo DESATIVADO a pedido do Luc (por enquanto)
        // onda expansiva no chão
        groundWave(pose, buffer.getBuffer(RenderType.entityTranslucentEmissive(FLAME)), t, c);
      } catch (Throwable ignored) {
        // aura nunca pode crashar o jogo
      }
    }


    /** Bolhas roxas evaporando: sobem ao redor do corpo e da arma. Leve. */
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        try {
            var mc = net.minecraft.client.Minecraft.getInstance();
            var player = mc.player;
            if (player == null || mc.level == null || player.isSpectator()) return;
            var held = player.getMainHandItem();
            if (!(held.getItem() instanceof TransmutableItem)) return;
            var rnd = player.getRandom();
            var dust = new DustParticleOptions(new Vector3f(0.78F, 0.32F, 1.0F), 1.35F);
            var dustLight = new DustParticleOptions(new Vector3f(0.90F, 0.60F, 1.0F), 0.9F);
            for (int i = 0; i < 6; i++) {
                double a = rnd.nextDouble() * Math.PI * 2.0D;
                double r = 0.27D + rnd.nextDouble() * 0.17D;
                mc.level.addParticle(i == 0 ? dustLight : dust,
                        player.getX() + Math.cos(a) * r,
                        player.getY() + rnd.nextDouble() * 1.7D,
                        player.getZ() + Math.sin(a) * r,
                        Math.cos(a) * 0.008D, 0.024D + rnd.nextDouble() * 0.028D,
                        Math.sin(a) * 0.012D);
            }
            // bolhas na arma (lado da mão direita, subindo pela lâmina/cabo)
            double yaw = Math.toRadians(player.yBodyRot);
            double hx = player.getX() - Math.cos(yaw) * 0.42D;
            double hz = player.getZ() - Math.sin(yaw) * 0.42D;
            mc.level.addParticle(dustLight,
                    hx + (rnd.nextDouble() - 0.5D) * 0.22D,
                    player.getY() + 0.75D + rnd.nextDouble() * 1.35D,
                    hz + (rnd.nextDouble() - 0.5D) * 0.22D,
                    0.0D, 0.030D + rnd.nextDouble() * 0.026D, 0.0D);
        } catch (Throwable ignored) {
        }
    }

    /**
     * CONTORNO LOSANGO seguindo a silhueta: para cada parte do corpo
     * (cabeça, tronco, braços, pernas, na pose atual do modelo), um prisma
     * de seção transversal em LOSANGO (pontas nas laterais, frente e
     * costas) um pouco maior que a parte. Personagem visível dentro, só a
     * borda roxa pontuda ao redor — nem caixa redonda, nem losango solto
     * por cima do corpo.
     */
    private static void silhouette(RenderPlayerEvent.Post event, Player player,
                                   VertexConsumer out, float marginScale, int[] c, int alpha, float t) {
        PoseStack pose = event.getPoseStack();
        var model = event.getRenderer().getModel();
        float m = 0.047F * marginScale; // menor e condensada ao corpo
        pose.pushPose();
        try {
            float bodyRot = net.minecraft.util.Mth.rotLerp(event.getPartialTick(),
                    player.yBodyRotO, player.yBodyRot);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F - bodyRot));
            if (player.isFallFlying() || player.isSwimming()) {
                pose.mulPose(Axis.XP.rotationDegrees(-player.getXRot()));
            }
            pose.scale(-1.0F, -1.0F, 1.0F);
            pose.translate(0.0D, -1.501D, 0.0D);
            float px = 1.0F / 16.0F;
            // {parte, cx, y0, y1, meiaLargura, meiaProfundidade} em pixels do modelo
            diamondPart(pose, out, model.head,     0, -8.5F, 0,    4.5F, 4.5F, px, m, c, alpha, t);
            diamondPart(pose, out, model.body,     0, -0.5F, 12,   4.5F, 2.5F, px, m, c, alpha, t);
            diamondPart(pose, out, model.rightArm, -1, -2.5F, 10,  2.5F, 2.5F, px, m, c, alpha, t);
            diamondPart(pose, out, model.leftArm,   1, -2.5F, 10,  2.5F, 2.5F, px, m, c, alpha, t);
            diamondPart(pose, out, model.rightLeg,  0, -0.5F, 12.5F, 2.5F, 2.5F, px, m, c, alpha, t);
            diamondPart(pose, out, model.leftLeg,   0, -0.5F, 12.5F, 2.5F, 2.5F, px, m, c, alpha, t);
        } finally {
            pose.popPose();
        }
    }

    /**
     * Topo orgânico: línguas de aura dispersando para CIMA acima da
     * cabeça/cabelo e dos ombros, alturas tremulando e alpha desvanecendo
     * na ponta — sem topo reto. No espaço do modelo (escala -1,-1,1),
     * "para cima" visual é -Y.
     */
    private static void topDispersion(RenderPlayerEvent.Post event, Player player,
                                      VertexConsumer out, int[] c, float t) {
        PoseStack pose = event.getPoseStack();
        var model = event.getRenderer().getModel();
        pose.pushPose();
        try {
            float bodyRot = net.minecraft.util.Mth.rotLerp(event.getPartialTick(),
                    player.yBodyRotO, player.yBodyRot);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F - bodyRot));
            if (player.isFallFlying() || player.isSwimming()) {
                pose.mulPose(Axis.XP.rotationDegrees(-player.getXRot()));
            }
            pose.scale(-1.0F, -1.0F, 1.0F);
            pose.translate(0.0D, -1.501D, 0.0D);
            float px = 1.0F / 16.0F;
            // cabeça/cabelo: 9 línguas ao redor do topo (y=-8.5px)
            spikes(pose, out, model.head, 0, -8.0F, 4.0F, 4.0F, 14, 8.5F, px, c, t, 0.0F);
            // ombros: línguas nas pontas do tronco (y=-0.5px)
            spikes(pose, out, model.body, -4.6F, -0.5F, 1.5F, 2.0F, 7, 6.0F, px, c, t, 2.1F);
            spikes(pose, out, model.body, 4.6F, -0.5F, 1.5F, 2.0F, 7, 6.0F, px, c, t, 4.2F);
            // topo dos braços
            spikes(pose, out, model.rightArm, -1, -2.2F, 2.0F, 2.0F, 6, 5.5F, px, c, t, 1.3F);
            spikes(pose, out, model.leftArm, 1, -2.2F, 2.0F, 2.0F, 6, 5.5F, px, c, t, 3.4F);
        } finally {
            pose.popPose();
        }
    }

    /** Línguas losango afunilando para cima a partir de um anel base. */
    private static void spikes(PoseStack pose, VertexConsumer out,
                               net.minecraft.client.model.geom.ModelPart part,
                               float cxPx, float baseYPx, float rxPx, float rzPx,
                               int count, float maxHPx, float px, int[] c, float t, float seed) {
        if (!part.visible) return;
        pose.pushPose();
        try {
            part.translateAndRotate(pose);
            PoseStack.Pose last = pose.last();
            for (int i = 0; i < count; i++) {
                double a = i * Math.PI * 2.0D / count + seed;
                float bx = (cxPx + (float) Math.cos(a) * rxPx) * px;
                float bz = (float) Math.sin(a) * rzPx * px;
                float by = baseYPx * px;
                float h = maxHPx * px * (0.62F + 0.62F
                        * (float) Math.sin(t * 0.78F + i * 2.4F + seed * 3.0F));
                float sway = 0.65F * px * (float) Math.sin(t * 1.05F + i * 1.9F);
                float w = 1.15F * px;
                int alpha = 165;
                // pirâmide losango: base quadrada -> ponta acima, alpha 0
                float[][] base = {{bx + w, bz}, {bx, bz + w}, {bx - w, bz}, {bx, bz - w}};
                for (int j = 0; j < 4; j++) {
                    int k = (j + 1) % 4;
                    vertex(out, last, base[j][0], by, base[j][1], 0, 1, c, alpha);
                    vertex(out, last, base[k][0], by, base[k][1], 1, 1, c, alpha);
                    vertex(out, last, bx + sway, by - h, bz, 0.5F, 0, c, 0);
                    vertex(out, last, bx + sway, by - h, bz, 0.5F, 0, c, 0);
                }
            }
        } finally {
            pose.popPose();
        }
    }

    /** Prisma losango ao redor de uma parte, seguindo a pose dela. */
    private static void diamondPart(PoseStack pose, VertexConsumer out,
                                    net.minecraft.client.model.geom.ModelPart part,
                                    float cxPx, float y0Px, float y1Px,
                                    float halfWPx, float halfDPx,
                                    float px, float margin, int[] c, int alpha, float t) {
        if (!part.visible) return;
        pose.pushPose();
        try {
            part.translateAndRotate(pose);
            float cx = cxPx * px, y0 = y0Px * px - margin, y1 = y1Px * px + margin;
            PoseStack.Pose last = pose.last();
            // ORGÂNICO/EBULINDO: prisma fatiado em segmentos; a margem de
            // cada anel ondula com onda SUBINDO pelo corpo (coxinha viva),
            // sem fechar o meio (mesmo winding backface-only aprovado).
            int segs = 11;
            float[][] rings = new float[segs + 1][];
            float[] ys = new float[segs + 1];
            for (int k = 0; k <= segs; k++) {
                float f = k / (float) segs;
                ys[k] = y0 + (y1 - y0) * f;
                // f=0 é o topo da parte, f=1 a base: sinal + faz a crista
                // viajar para f menor, ou seja, SUBINDO pelo corpo
                double wave = Math.sin(t * 0.52F + f * 6.5F + cxPx * 2.1F)
                        + 0.70 * Math.sin(t * 0.97F + f * 11.0F)
                        + 0.35 * Math.sin(t * 1.61F + f * 17.0F);
                float bulge = 1.0F + 0.78F * (float) wave
                        + 0.38F * (float) Math.sin(f * Math.PI); // barriga coxinha exagerada
                float rx = halfWPx * px + margin * 1.6F * bulge;
                float rz = halfDPx * px + margin * 1.6F * bulge;
                rings[k] = new float[]{cx + rx, rz, cx - rx, -rz};
            }
            float[][] ring = {{rings[segs][0], 0}, {cx, rings[segs][1]},
                    {rings[segs][2], 0}, {cx, rings[segs][3]}};
            for (int k = 0; k < segs; k++) {
                for (int i = 0; i < 4; i++) {
                    int j = (i + 1) % 4;
                    float[] a = rings[k], b = rings[k + 1];
                    float ax = i == 0 ? a[0] : i == 2 ? a[2] : cx;
                    float az = i == 1 ? a[1] : i == 3 ? a[3] : 0;
                    float bx = j == 0 ? a[0] : j == 2 ? a[2] : cx;
                    float bz = j == 1 ? a[1] : j == 3 ? a[3] : 0;
                    float cx2 = j == 0 ? b[0] : j == 2 ? b[2] : cx;
                    float cz2 = j == 1 ? b[1] : j == 3 ? b[3] : 0;
                    float dx = i == 0 ? b[0] : i == 2 ? b[2] : cx;
                    float dz = i == 1 ? b[1] : i == 3 ? b[3] : 0;
                    vertex(out, last, ax, ys[k], az, i * 0.5F, k / (float) segs, c, alpha);
                    vertex(out, last, bx, ys[k], bz, (i + 1) * 0.5F, k / (float) segs, c, alpha);
                    vertex(out, last, cx2, ys[k + 1], cz2, (i + 1) * 0.5F, (k + 1) / (float) segs, c, alpha);
                    vertex(out, last, dx, ys[k + 1], dz, i * 0.5F, (k + 1) / (float) segs, c, alpha);
                }
            }
            // tampas em losango: winding sempre para dentro (backface-only)
            for (int i = 0; i < 4; i++) { // topo: normal -Y (para dentro)
                vertex(out, last, ring[i][0], y1, ring[i][1], 0.5F + ring[i][0], 0.5F + ring[i][1], c, alpha);
            }
            for (int i = 3; i >= 0; i--) { // base: ordem reversa, normal +Y
                vertex(out, last, ring[i][0], y0, ring[i][1], 0.5F + ring[i][0], 0.5F + ring[i][1], c, alpha);
            }
        } finally {
            pose.popPose();
        }
    }

    /**
     * Aura da arma a partir do MODELO REAL na mão: chamado pelo mixin no
     * ItemRenderer.render, com a mesma pose que o item vai usar. Aplica o
     * display transform do modelo, escala ~15% ao redor do centro e redesenha
     * os quads tingidos na cor da forma, translúcidos. Cola no objeto em
     * qualquer ângulo, 1ª e 3ª pessoa — sem segmento solto ao lado.
     */
    public static void weaponModelAura(net.minecraft.world.item.ItemStack stack,
                                       net.minecraft.world.item.ItemDisplayContext context,
                                       boolean leftHand, PoseStack pose,
                                       net.minecraft.client.renderer.MultiBufferSource buffer,
                                       net.minecraft.client.resources.model.BakedModel model) {
        if (renderingWeaponAura) return;
        if (!(stack.getItem() instanceof TransmutableItem)) return;
        if (!context.firstPerson()
                && context != net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                && context != net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_LEFT_HAND) return;
        String form = TransmutableItem.getForm(stack);
        int[] c = colorFor(form);
        int[] light = {Math.min(255, c[0] + 90), Math.min(255, c[1] + 90), Math.min(255, c[2] + 70)};
        renderingWeaponAura = true;
        try {
            float t = System.currentTimeMillis() / 50.0F;
            // lança/tridente: finas e longas — a casca 1.13 com textura de
            // chama (quase transparente) sumia; escala maior, alpha forte,
            // textura SÓLIDA e camada extra. Demais formas intocadas.
            boolean longThin = form.equals("spear") || form.equals("trident");
            float pulse = (longThin ? 1.16F : 1.09F)
                    + 0.075F * (float) Math.sin(t * 0.52F)
                    + 0.042F * (float) Math.sin(t * 1.08F + 1.7F); // ebulindo lento/exagerado
            // centro REAL do modelo (bounds dos quads): escalar ao redor
            // dele, senão arma longa desloca e a aura descola do objeto
            float[] center = modelCenter(model);
            // TRANSFORMAÇÃO moldando: membrana cresce sobre a forma NOVA,
            // de bolha pequena até cobrir e assentar (não blob parado)
            var mc = net.minecraft.client.Minecraft.getInstance();
            float tp = mc.level == null ? 1.0F
                    : TransmutableItem.transformProgress(stack, mc.level);
            if (tp < 1.0F) {
                float ease = 1.0F - (1.0F - tp) * (1.0F - tp) * (1.0F - tp);
                float wob = 1.0F + 0.16F * (float) Math.sin(tp * 22.0F) * (1.0F - tp);
                float grow = (0.22F + 1.05F * ease) * wob;
                int[] memb = {205, 70, 235};
                drawModelShell(context, leftHand, pose, buffer, model, center,
                        grow, memb, (int) (235 * (1.0F - tp * 0.35F)));
                drawModelShell(context, leftHand, pose, buffer, model, center,
                        grow * 0.72F, light, 190);
                return;
            }
            drawModelShell(context, leftHand, pose, buffer, model, center, pulse, c,
                    longThin ? 195 : 155);
            drawModelShell(context, leftHand, pose, buffer, model, center,
                    1.0F + (pulse - 1.0F) * 0.55F, light, longThin ? 140 : 105);
            if (form.equals("bow")) bowChargeOrb(context, leftHand, pose, buffer, model, t);
        } catch (Throwable ignored) {
            // aura nunca pode crashar o jogo
        } finally {
            renderingWeaponAura = false;
        }
    }

    /** Centro dos bounds reais dos quads do modelo (coords baked). */
    private static float[] modelCenter(net.minecraft.client.resources.model.BakedModel model) {
        float[] min = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
        float[] max = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        var random = net.minecraft.util.RandomSource.create(42L);
        java.util.List<java.util.List<net.minecraft.client.renderer.block.model.BakedQuad>> all =
                new java.util.ArrayList<>();
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            all.add(model.getQuads(null, dir, random));
        }
        all.add(model.getQuads(null, null, random));
        for (var quads : all) {
            for (var quad : quads) {
                int[] v = quad.getVertices();
                int stride = v.length / 4;
                for (int i = 0; i < 4; i++) {
                    for (int a = 0; a < 3; a++) {
                        float val = Float.intBitsToFloat(v[i * stride + a]);
                        min[a] = Math.min(min[a], val);
                        max[a] = Math.max(max[a], val);
                    }
                }
            }
        }
        if (min[0] == Float.MAX_VALUE) return new float[]{0.5F, 0.5F, 0.5F};
        return new float[]{(min[0] + max[0]) / 2, (min[1] + max[1]) / 2, (min[2] + max[2]) / 2};
    }

    private static void drawModelShell(net.minecraft.world.item.ItemDisplayContext context,
                                       boolean leftHand, PoseStack pose,
                                       net.minecraft.client.renderer.MultiBufferSource buffer,
                                       net.minecraft.client.resources.model.BakedModel model,
                                       float[] center, float scale, int[] c, int alpha) {
        // consumer NOVO por camada, usado só aqui (nunca após outro getBuffer)
        // CULL + winding invertido (inverted hull): só a parede de trás da
        // casca desenha; a arma por cima oculta o meio no depth test e a
        // textura dela aparece — aura só contornando.
        VertexConsumer out = buffer.getBuffer(RenderType.entityTranslucentCull(SOLID));
        pose.pushPose();
        try {
            model.getTransforms().getTransform(context).apply(leftHand, pose);
            // vanilla ItemRenderer faz translate(-0.5,-0.5,-0.5) após o
            // display; sem isso a casca ficava deslocada ao lado da arma.
            // Escala ao redor do centro real: T(center-0.5) * S * T(-center)
            pose.translate(center[0] - 0.5D, center[1] - 0.5D, center[2] - 0.5D);
            pose.scale(scale, scale, scale);
            pose.translate(-center[0], -center[1], -center[2]);
            PoseStack.Pose last = pose.last();
            var random = net.minecraft.util.RandomSource.create(42L);
            for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
                drawQuads(out, last, model.getQuads(null, dir, random), c, alpha);
            }
            drawQuads(out, last, model.getQuads(null, null, random), c, alpha);
        } finally {
            pose.popPose();
        }
    }

    private static void drawQuads(VertexConsumer out, PoseStack.Pose last,
                                  java.util.List<net.minecraft.client.renderer.block.model.BakedQuad> quads,
                                  int[] c, int alpha) {
        for (var quad : quads) {
            int[] v = quad.getVertices();
            int stride = v.length / 4;
            for (int i = 3; i >= 0; i--) { // winding invertido: backface-only
                float x = Float.intBitsToFloat(v[i * stride]);
                float y = Float.intBitsToFloat(v[i * stride + 1]);
                float z = Float.intBitsToFloat(v[i * stride + 2]);
                vertex(out, last, x, y, z, (x + z) * 1.5F, y * 1.5F, c, alpha);
            }
        }
    }

    /**
     * Energia carregando no arco: orbe losango amarelo PREENCHIDO crescendo
     * no centro do arco enquanto segura botão direito (disparo já perfeito,
     * não mexer). Só jogador local (é quem está carregando na tela).
     */
    private static void bowChargeOrb(net.minecraft.world.item.ItemDisplayContext context,
                                     boolean leftHand, PoseStack pose,
                                     net.minecraft.client.renderer.MultiBufferSource buffer,
                                     net.minecraft.client.resources.model.BakedModel model,
                                     float t) {
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player == null || !player.isUsingItem()) return;
        if (!(player.getUseItem().getItem() instanceof TransmutableItem)
                || !TransmutableItem.getForm(player.getUseItem()).equals("bow")) return;
        float charge = Math.min(1.0F, player.getTicksUsingItem() / 22.0F);
        float r = 0.05F + charge * 0.19F;
        r *= 1.0F + 0.10F * (float) Math.sin(t * 1.6F);
        // camada externa translúcida (chama) + núcleo sólido amarelo
        octahedron(context, leftHand, pose, buffer, model, r * 1.55F,
                new int[]{255, 170, 30}, 110, FLAME, t);
        octahedron(context, leftHand, pose, buffer, model, r,
                new int[]{255, 214, 60}, 255, SOLID, t);
        octahedron(context, leftHand, pose, buffer, model, r * 0.55F,
                new int[]{255, 250, 220}, 255, SOLID, -t);
    }

    /** Losango 3D (octaedro) no centro do modelo do arco. */
    private static void octahedron(net.minecraft.world.item.ItemDisplayContext context,
                                   boolean leftHand, PoseStack pose,
                                   net.minecraft.client.renderer.MultiBufferSource buffer,
                                   net.minecraft.client.resources.model.BakedModel model,
                                   float r, int[] c, int alpha, ResourceLocation tex, float t) {
        VertexConsumer out = buffer.getBuffer(
                RenderType.energySwirl(tex, t * 0.01F, -t * 0.06F));
        pose.pushPose();
        try {
            model.getTransforms().getTransform(context).apply(leftHand, pose);
            pose.translate(0.5D, 0.5D, 0.5D);
            pose.mulPose(Axis.YP.rotationDegrees(t * 9.0F));
            PoseStack.Pose last = pose.last();
            float[][] eq = {{r, 0, 0}, {0, 0, r}, {-r, 0, 0}, {0, 0, -r}};
            for (int i = 0; i < 4; i++) {
                int j = (i + 1) % 4;
                // face de cima
                vertex(out, last, eq[i][0], 0, eq[i][2], 0, 1, c, alpha);
                vertex(out, last, eq[j][0], 0, eq[j][2], 1, 1, c, alpha);
                vertex(out, last, 0, r * 1.7F, 0, 0.5F, 0, c, alpha);
                vertex(out, last, 0, r * 1.7F, 0, 0.5F, 0, c, alpha);
                // face de baixo
                vertex(out, last, eq[j][0], 0, eq[j][2], 1, 1, c, alpha);
                vertex(out, last, eq[i][0], 0, eq[i][2], 0, 1, c, alpha);
                vertex(out, last, 0, -r * 1.7F, 0, 0.5F, 0, c, alpha);
                vertex(out, last, 0, -r * 1.7F, 0, 0.5F, 0, c, alpha);
            }
        } finally {
            pose.popPose();
        }
    }

    /** Bolha esférica translúcida roxa pulsante ao redor do jogador. */
    private static void forceField(PoseStack pose, VertexConsumer out, float t) {
        int[] gold = {195, 80, 255};
        int[] pale = {205, 140, 255};
        float pulse = 1.0F + 0.035F * (float) Math.sin(t * 0.45F);
        float radius = 1.61F * pulse; // +40%
        float cy = 1.05F;
        int lat = 10, lon = 18;
        PoseStack.Pose last = pose.last();
        for (int i = 0; i < lat; i++) {
            double p0 = -Math.PI / 2 + Math.PI * i / lat;
            double p1 = -Math.PI / 2 + Math.PI * (i + 1) / lat;
            for (int j = 0; j < lon; j++) {
                double a0 = j * Math.PI * 2.0D / lon + t * 0.02F;
                double a1 = (j + 1) * Math.PI * 2.0D / lon + t * 0.02F;
                int alpha = (i + j) % 2 == 0 ? 70 : 42;
                int[] c = (i + j) % 2 == 0 ? gold : pale;
                float u0 = j / (float) lon * 4.0F, u1 = (j + 1) / (float) lon * 4.0F;
                float v0 = i / (float) lat, v1 = (i + 1) / (float) lat;
                vertex(out, last, sph(radius, cy, p0, a0, 0), sph(radius, cy, p0, a0, 1), sph(radius, cy, p0, a0, 2), u0, v0, c, alpha);
                vertex(out, last, sph(radius, cy, p0, a1, 0), sph(radius, cy, p0, a1, 1), sph(radius, cy, p0, a1, 2), u1, v0, c, alpha);
                vertex(out, last, sph(radius, cy, p1, a1, 0), sph(radius, cy, p1, a1, 1), sph(radius, cy, p1, a1, 2), u1, v1, c, alpha);
                vertex(out, last, sph(radius, cy, p1, a0, 0), sph(radius, cy, p1, a0, 1), sph(radius, cy, p1, a0, 2), u0, v1, c, alpha);
            }
        }
    }

    private static float sph(float radius, float cy, double phi, double theta, int axis) {
        return switch (axis) {
            case 0 -> (float) (Math.cos(phi) * Math.cos(theta) * radius);
            case 1 -> cy + (float) (Math.sin(phi) * radius * 1.12F);
            default -> (float) (Math.cos(phi) * Math.sin(theta) * radius);
        };
    }

    private static void groundWave(PoseStack pose, VertexConsumer out, float t, int[] c) {
        float phase = (t % 42.0F) / 42.0F;
        float radius = 0.38F + phase * 0.62F;
        int alpha = (int) (140.0F * (1.0F - phase));
        if (alpha <= 4) return;
        int segments = 20;
        pose.pushPose();
        pose.translate(0.0D, 0.03D, 0.0D);
        PoseStack.Pose last = pose.last();
        for (int i = 0; i < segments; i++) {
            double a0 = i * Math.PI * 2.0D / segments;
            double a1 = (i + 1) * Math.PI * 2.0D / segments;
            float inner = radius * 0.72F;
            vertex(out, last, (float) Math.cos(a0) * inner, 0, (float) Math.sin(a0) * inner,
                    i / (float) segments, 0.85F, c, alpha);
            vertex(out, last, (float) Math.cos(a1) * inner, 0, (float) Math.sin(a1) * inner,
                    (i + 1) / (float) segments, 0.85F, c, alpha);
            vertex(out, last, (float) Math.cos(a1) * radius, 0, (float) Math.sin(a1) * radius,
                    (i + 1) / (float) segments, 0.55F, c, 0);
            vertex(out, last, (float) Math.cos(a0) * radius, 0, (float) Math.sin(a0) * radius,
                    i / (float) segments, 0.55F, c, 0);
        }
        pose.popPose();
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose,
                               float x, float y, float z, float u, float v,
                               int[] c, int a) {
        out.addVertex(pose, x, y, z)
                .setColor(c[0], c[1], c[2], a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(FULL_BRIGHT)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
