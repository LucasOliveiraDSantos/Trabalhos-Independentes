package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

@EventBusSubscriber(modid = JadeTransmutavel.MODID, value = Dist.CLIENT)
public final class JadeArmorVisuals {
    private static final ResourceLocation DRAGON_WINGS =
            ResourceLocation.fromNamespaceAndPath(JadeTransmutavel.MODID, "textures/entity/dragon_wings.png");
    private static final ResourceLocation HOVERBOARD =
            ResourceLocation.fromNamespaceAndPath(JadeTransmutavel.MODID, "textures/entity/hoverboard.png");

    private JadeArmorVisuals() {}

    @SubscribeEvent
    public static void renderPlayer(RenderPlayerEvent.Post event) {
        Player player = event.getEntity();
        boolean dragon = player.getItemBySlot(EquipmentSlot.HEAD).is(JadeTransmutavel.DRAGON_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(JadeTransmutavel.DRAGON_CHEST.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(JadeTransmutavel.DRAGON_LEGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(JadeTransmutavel.DRAGON_BOOTS.get());
        boolean board = player.getItemBySlot(EquipmentSlot.HEAD).is(JadeTransmutavel.BOARD_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(JadeTransmutavel.BOARD_CHEST.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(JadeTransmutavel.BOARD_LEGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(JadeTransmutavel.BOARD_BOOTS.get());
        if (!dragon && !board) return;

        PoseStack pose = event.getPoseStack();
        if (dragon) renderWings(event, player);
        if (board) renderBoard(event, player);
    }

    private static void renderWings(RenderPlayerEvent event, Player player) {
        float t = player.tickCount + event.getPartialTick();
        float flap = (float) Math.sin(t * 0.32F) * 17.0F;
        PoseStack pose = event.getPoseStack();
        VertexConsumer vertices = event.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(DRAGON_WINGS));

        for (int side : new int[]{-1, 1}) {
            pose.pushPose();
            pose.translate(side * 0.12D, 1.23D, 0.17D);
            pose.mulPose(Axis.YP.rotationDegrees(side * 12.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(side * (27.0F + flap)));
            pose.scale(0.0625F, 0.0625F, 0.0625F);

            float[][] points = {
                    {0, 0, 0}, {side * 3, 2, 0}, {side * 7, 7, 0},
                    {side * 12, 11, 0}, {side * 17, 12, 0},
                    {side * 15, 8, 0}, {side * 11, 4, 0},
                    {side * 7, 1, 0}, {side * 3, -2, 0}
            };
            float[][] uv = {
                    {0.50F, 0.88F}, {0.42F, 0.73F}, {0.29F, 0.59F},
                    {0.12F, 0.42F}, {0.02F, 0.16F},
                    {0.19F, 0.22F}, {0.31F, 0.37F},
                    {0.41F, 0.57F}, {0.48F, 0.77F}
            };
            for (int i = 1; i < points.length - 1; i++) {
                vertex(vertices, pose.last(), points[0], uv[0], event.getPackedLight());
                vertex(vertices, pose.last(), points[i], uv[i], event.getPackedLight());
                vertex(vertices, pose.last(), points[i + 1], uv[i + 1], event.getPackedLight());
            }
            pose.popPose();
        }
    }

    private static void renderBoard(RenderPlayerEvent event, Player player) {
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(0.0D, 0.035D, 0.01D);
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        pose.scale(0.043F, 0.043F, 0.043F);
        VertexConsumer vertices = event.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(HOVERBOARD));
        int light = event.getPackedLight();

        float[][] top = {
                {-12, 0, -5}, {12, 0, -5}, {10, 0, 5}, {-10, 0, 5}
        };
        float[][] topUv = {{0,0},{1,0},{1,1},{0,1}};
        quad(vertices, pose.last(), top, topUv, light, 0, 1, 0);

        float[][] leftSide = {{-12,0,-5},{-10,0,5},{-10,-1,5},{-12,-1,-5}};
        float[][] sideUv = {{0,0},{1,0},{1,0.12F},{0,0.12F}};
        quad(vertices, pose.last(), leftSide, sideUv, light, -1, 0, 0);
        float[][] rightSide = {{12,0,-5},{10,0,5},{10,-1,5},{12,-1,-5}};
        quad(vertices, pose.last(), rightSide, sideUv, light, 1, 0, 0);
        float[][] frontSide = {{-10,0,5},{10,0,5},{10,-1,5},{-10,-1,5}};
        quad(vertices, pose.last(), frontSide, sideUv, light, 0, 0, 1);
        pose.popPose();
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose,
                               float[] point, float[] uv, int light) {
        out.addVertex(pose, point[0], point[1], point[2])
                .setColor(255, 255, 255, 255)
                .setUv(uv[0], uv[1])
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0.0F, 0.0F, 1.0F);
    }

    private static void quad(VertexConsumer out, PoseStack.Pose pose,
                             float[][] points, float[][] uv, int light,
                             float nx, float ny, float nz) {
        int[] order = {0, 1, 2, 0, 2, 3};
        for (int index : order) {
            out.addVertex(pose, points[index][0], points[index][1], points[index][2])
                    .setColor(255, 255, 255, 255)
                    .setUv(uv[index][0], uv[index][1])
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light)
                    .setNormal(pose, nx, ny, nz);
        }
    }
}
