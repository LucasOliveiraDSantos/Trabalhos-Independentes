package br.lucas.jadetransmutavel.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

import java.util.EnumMap;
import java.util.Map;

/**
 * Armadura de Rosas em 3D de verdade: placas com relevo sobre o modelo humanoide,
 * seguindo a referência (placas brancas, bordas vermelhas, rosas e vinhas,
 * tecido escuro/bordô e núcleo de jade no peito).
 * A textura é um atlas 256x256 (basic_rose_layer_1/2) dividido em regiões de material.
 */
public final class RoseArmorModel extends HumanoidModel<LivingEntity> {
    // Regiões do atlas (u, v), cada uma com 64x32 px.
    private static final int[] WHITE = {0, 0};
    private static final int[] WHITE_SHADE = {64, 0};
    private static final int[] RED = {128, 0};
    private static final int[] DARK = {192, 0};
    private static final int[] BURGUNDY = {0, 32};
    private static final int[] ROSE = {64, 32};
    private static final int[] LEAF = {128, 32};
    private static final int[] JADE = {192, 32};
    private static final int[] BLACK = {0, 64};
    private static final int[] ROSE_DARK = {64, 64};

    private static final Map<EquipmentSlot, RoseArmorModel> CACHE = new EnumMap<>(EquipmentSlot.class);

    private final ModelPart tiara;
    private final ModelPart chestAnim;
    private final ModelPart core;
    private final ModelPart skirt;
    private final ModelPart pauldronR;
    private final ModelPart pauldronL;

    private RoseArmorModel(ModelPart root) {
        super(root);
        tiara = head.hasChild("tiara") ? head.getChild("tiara") : null;
        chestAnim = body.hasChild("chest_anim") ? body.getChild("chest_anim") : null;
        core = chestAnim != null && chestAnim.hasChild("core") ? chestAnim.getChild("core") : null;
        skirt = body.hasChild("skirt") ? body.getChild("skirt") : null;
        pauldronR = rightArm.hasChild("pauldron") ? rightArm.getChild("pauldron") : null;
        pauldronL = leftArm.hasChild("pauldron") ? leftArm.getChild("pauldron") : null;
    }

    /** A camada de armadura não chama setupAnim; animamos ao montar o modelo. */
    public void animate(LivingEntity entity, net.minecraft.world.entity.EquipmentSlot slot) {
        float age = entity.tickCount + (System.currentTimeMillis() % 50) / 50.0F;
        animateInternal(entity.walkAnimation.position(), entity.walkAnimation.speed(), age);
        if (entity instanceof net.minecraft.world.entity.player.Player player) {
            float s = TransformFx.slotScale(player, slot);
            head.xScale = head.yScale = head.zScale = s;
            body.xScale = body.yScale = body.zScale = s;
            rightArm.xScale = rightArm.yScale = rightArm.zScale = s;
            leftArm.xScale = leftArm.yScale = leftArm.zScale = s;
            rightLeg.xScale = rightLeg.yScale = rightLeg.zScale = s;
            leftLeg.xScale = leftLeg.yScale = leftLeg.zScale = s;
        }
    }

    /** Animação própria: respiração, ombreiras flutuando, saia balançando, núcleo pulsando. */
    @Override
    public void setupAnim(LivingEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        animateInternal(limbSwing, limbSwingAmount, ageInTicks);
    }

    private void animateInternal(float limbSwing, float limbSwingAmount, float ageInTicks) {
        float breath = (float) Math.sin(ageInTicks * 0.09F);
        if (chestAnim != null) {
            float s = 1.0F + 0.02F * breath;
            chestAnim.xScale = s;
            chestAnim.zScale = s;
            chestAnim.y = -0.07F * breath;
        }
        if (core != null) {
            float s = 1.0F + 0.14F * (float) Math.sin(ageInTicks * 0.16F);
            core.xScale = s;
            core.yScale = s;
            core.zScale = s;
        }
        if (pauldronR != null) {
            pauldronR.y = 0.20F * (float) Math.sin(ageInTicks * 0.09F + 0.6F);
            pauldronR.zRot = 0.035F * (float) Math.sin(ageInTicks * 0.07F);
        }
        if (pauldronL != null) {
            pauldronL.y = 0.20F * (float) Math.sin(ageInTicks * 0.09F + 2.2F);
            pauldronL.zRot = -0.035F * (float) Math.sin(ageInTicks * 0.07F + 1.0F);
        }
        if (skirt != null) {
            float walk = Math.min(1.0F, limbSwingAmount);
            skirt.xRot = 0.10F * (float) Math.sin(limbSwing * 0.75F) * walk
                    + 0.025F * (float) Math.sin(ageInTicks * 0.07F);
            skirt.zRot = 0.04F * (float) Math.sin(limbSwing * 0.5F) * walk;
        }
        if (tiara != null) {
            tiara.y = 0.09F * (float) Math.sin(ageInTicks * 0.11F + 1.2F);
            tiara.zRot = 0.02F * (float) Math.sin(ageInTicks * 0.08F);
        }
    }

    public static RoseArmorModel forSlot(EquipmentSlot slot) {
        return CACHE.computeIfAbsent(slot, s -> new RoseArmorModel(createLayer(s).bakeRoot()));
    }

    private static LayerDefinition createLayer(EquipmentSlot slot) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, 2, 0));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, 2, 0));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12, 0));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12, 0));

        if (slot == EquipmentSlot.HEAD) buildHelmet(head);
        if (slot == EquipmentSlot.CHEST) {
            buildChest(body);
            buildArm(rightArm, true);
            buildArm(leftArm, false);
        }
        if (slot == EquipmentSlot.LEGS) {
            buildLeg(rightLeg, true, false);
            buildLeg(leftLeg, false, false);
            buildSkirt(body);
        }
        if (slot == EquipmentSlot.FEET) {
            buildLeg(rightLeg, true, true);
            buildLeg(leftLeg, false, true);
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    // ---------- helpers ----------
    private static int counter;

    private static PartDefinition part(PartDefinition parent, String name) {
        return parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
    }

    private static void box(PartDefinition parent, int[] tex, float x, float y, float z,
                            float w, float h, float d) {
        parent.addOrReplaceChild("p" + (counter++),
                CubeListBuilder.create().texOffs(tex[0], tex[1]).addBox(x, y, z, w, h, d),
                PartPose.ZERO);
    }

    private static void boxRot(PartDefinition parent, int[] tex, float px, float py, float pz,
                               float rx, float ry, float rz,
                               float x, float y, float z, float w, float h, float d) {
        parent.addOrReplaceChild("p" + (counter++),
                CubeListBuilder.create().texOffs(tex[0], tex[1]).addBox(x, y, z, w, h, d),
                PartPose.offsetAndRotation(px, py, pz, rx, ry, rz));
    }

    private static void rose(PartDefinition parent, float x, float y, float z, float s) {
        box(parent, ROSE, x - s / 2, y - s / 2, z - s / 2, s, s, s);
        box(parent, ROSE_DARK, x - s * 0.32F, y - s * 0.32F, z - s * 0.62F, s * 0.64F, s * 0.64F, s * 0.3F);
    }

    private static void leaf(PartDefinition parent, float x, float y, float z, float rz) {
        boxRot(parent, LEAF, x, y, z, 0, 0, rz, -1.6F, -0.5F, -0.25F, 3.2F, 1.0F, 0.5F);
    }

    private static void spike(PartDefinition parent, int[] tex, float x, float y, float z,
                              float rz, float len) {
        boxRot(parent, tex, x, y, z, 0, 0, rz, -0.55F, -len, -0.55F, 1.1F, len, 1.1F);
        boxRot(parent, tex, x, y, z, 0, 0, rz, -0.3F, -len - 1.6F, -0.3F, 0.6F, 1.8F, 0.6F);
    }

    // ---------- tiara de espinhos preta/vermelha (referência), rosto livre ----------
    private static void buildHelmet(PartDefinition head) {
        PartDefinition tiara = part(head, "tiara");
        // faixa da testa em arco, com ponta central descendo
        box(tiara, BLACK, -4.5F, -7.9F, -4.9F, 9.0F, 1.5F, 1.1F);
        box(tiara, RED, -4.5F, -6.7F, -5.05F, 9.0F, 0.45F, 0.5F);
        boxRot(tiara, BLACK, -4.3F, -7.4F, -2.4F, 0, 0.7F, 0, -0.55F, -0.75F, -2.6F, 1.1F, 1.5F, 5.2F);
        boxRot(tiara, BLACK, 4.3F, -7.4F, -2.4F, 0, -0.7F, 0, -0.55F, -0.75F, -2.6F, 1.1F, 1.5F, 5.2F);
        boxRot(tiara, BLACK, 0, -6.6F, -5.0F, 0.25F, 0, 0, -0.8F, 0, -0.4F, 1.6F, 2.8F, 0.8F);
        boxRot(tiara, RED, 0, -4.2F, -5.35F, 0.25F, 0, 0.785F, -0.55F, -0.55F, -0.3F, 1.1F, 1.1F, 0.6F);
        boxRot(tiara, JADE, 0, -7.15F, -5.25F, 0, 0, 0.785F, -0.8F, -0.8F, -0.35F, 1.6F, 1.6F, 0.7F);
        for (int side : new int[]{-1, 1}) {
            float bx = side * 3.7F;
            // galho principal subindo e abrindo, em segmentos afunilando
            boxRot(tiara, BLACK, bx, -7.6F, -0.6F, -0.18F, 0, side * 0.48F,
                    -0.85F, -5.2F, -0.85F, 1.7F, 5.4F, 1.7F);
            boxRot(tiara, BLACK, bx + side * 2.5F, -12.2F, -1.4F, -0.28F, 0, side * 0.30F,
                    -0.62F, -5.6F, -0.62F, 1.24F, 5.8F, 1.24F);
            boxRot(tiara, RED, bx + side * 4.1F, -17.4F, -2.2F, -0.35F, 0, side * 0.22F,
                    -0.36F, -3.4F, -0.36F, 0.72F, 3.6F, 0.72F);
            // galho interno menor
            boxRot(tiara, BLACK, bx - side * 0.6F, -8.2F, 0.8F, -0.1F, 0, side * 0.16F,
                    -0.55F, -4.6F, -0.55F, 1.1F, 4.8F, 1.1F);
            boxRot(tiara, RED, bx + side * 0.2F, -12.6F, 0.5F, -0.15F, 0, side * 0.10F,
                    -0.3F, -2.6F, -0.3F, 0.6F, 2.8F, 0.6F);
            // espinhos laterais do galho (chifres)
            boxRot(tiara, BLACK, bx + side * 1.6F, -10.4F, -1.0F, 0, 0, side * 1.05F,
                    -0.42F, -3.6F, -0.42F, 0.84F, 3.8F, 0.84F);
            boxRot(tiara, BLACK, bx + side * 3.2F, -14.6F, -1.8F, 0, 0, side * 0.95F,
                    -0.34F, -3.0F, -0.34F, 0.68F, 3.2F, 0.68F);
            boxRot(tiara, BLACK, bx + side * 0.9F, -9.2F, 1.6F, 0.55F, 0, side * 0.65F,
                    -0.4F, -3.2F, -0.4F, 0.8F, 3.4F, 0.8F);
            // filete vermelho ao longo do galho
            boxRot(tiara, RED, bx + side * 0.55F, -7.7F, -1.55F, -0.18F, 0, side * 0.48F,
                    -0.22F, -5.0F, -0.22F, 0.44F, 5.2F, 0.44F);
            // rosas na base da tiara
            rose(tiara, bx + side * 0.9F, -7.9F, -3.6F, 2.7F);
            rose(tiara, bx - side * 1.4F, -8.6F, -4.2F, 2.1F);
            leaf(tiara, bx + side * 1.9F, -6.9F, -3.8F, side * 0.9F);
        }
    }

    // ---------- peitoral: placas brancas, chevrons vermelhos, núcleo de jade ----------
    private static void buildChest(PartDefinition body) {
        PartDefinition chest = part(body, "chest_anim");
        body = chest;
        box(body, DARK, -4.4F, -0.4F, -2.7F, 8.8F, 12.6F, 5.4F);             // tecido escuro
        box(body, WHITE, -4.9F, 0.1F, -3.2F, 9.8F, 7.6F, 6.4F);              // couraça
        box(body, WHITE_SHADE, -4.9F, 7.0F, -3.35F, 9.8F, 1.1F, 6.7F);       // borda inferior
        box(body, RED, -4.9F, -0.5F, -3.35F, 9.8F, 1.2F, 6.7F);              // gola vermelha
        box(body, WHITE_SHADE, -0.7F, 0.6F, -3.75F, 1.4F, 6.6F, 0.7F);       // crista central
        PartDefinition core = body.addOrReplaceChild("core",
                CubeListBuilder.create().texOffs(JADE[0], JADE[1])
                        .addBox(-1.15F, -1.15F, -0.35F, 2.3F, 2.3F, 0.7F),
                PartPose.offsetAndRotation(0, 3.4F, -3.9F, 0, 0, 0.785F)); // núcleo
        boxRot(body, RED, -2.7F, 2.2F, -3.55F, 0, 0, 0.62F, -2.6F, -0.55F, -0.3F, 5.2F, 1.1F, 0.6F);
        boxRot(body, RED, 2.7F, 2.2F, -3.55F, 0, 0, -0.62F, -2.6F, -0.55F, -0.3F, 5.2F, 1.1F, 0.6F);
        boxRot(body, RED, -2.9F, 5.6F, -3.55F, 0, 0, -0.5F, -2.4F, -0.5F, -0.3F, 4.8F, 1.0F, 0.6F);
        boxRot(body, RED, 2.9F, 5.6F, -3.55F, 0, 0, 0.5F, -2.4F, -0.5F, -0.3F, 4.8F, 1.0F, 0.6F);
        // abdômen + tiras cruzadas brancas (referência)
        box(body, DARK, -4.3F, 7.8F, -2.6F, 8.6F, 4.4F, 5.2F);
        boxRot(body, WHITE, 0, 10.0F, -2.95F, 0, 0, 0.72F, -4.6F, -0.65F, -0.3F, 9.2F, 1.3F, 0.6F);
        boxRot(body, WHITE, 0, 10.0F, -3.05F, 0, 0, -0.72F, -4.6F, -0.65F, -0.3F, 9.2F, 1.3F, 0.6F);
        box(body, BURGUNDY, -4.6F, 11.7F, -2.9F, 9.2F, 1.5F, 5.8F);          // cinto bordô
        rose(body, 0, 12.4F, -3.3F, 2.6F);                                    // rosa do cinto
        // costas: placa + rosa + vinhas
        box(body, WHITE_SHADE, -4.2F, 0.6F, 3.1F, 8.4F, 6.8F, 0.9F);
        rose(body, 0, 3.6F, 4.3F, 3.6F);
        leaf(body, -2.6F, 5.6F, 4.2F, 0.9F);
        leaf(body, 2.6F, 5.6F, 4.2F, -0.9F);
        boxRot(body, LEAF, -3.4F, 8.5F, 3.0F, 0, 0, 0.5F, -0.35F, -3.4F, -0.35F, 0.7F, 6.8F, 0.7F);
        boxRot(body, LEAF, 3.4F, 8.5F, 3.0F, 0, 0, -0.5F, -0.35F, -3.4F, -0.35F, 0.7F, 6.8F, 0.7F);
    }

    private static void buildSkirt(PartDefinition body) {
        body = part(body, "skirt");
        // saia de placas + pano bordô (parte da calça na referência)
        boxRot(body, BURGUNDY, 0, 12.6F, -2.9F, -0.13F, 0, 0, -3.1F, 0, -0.45F, 6.2F, 7.6F, 0.9F);
        boxRot(body, BURGUNDY, 0, 12.6F, 2.9F, 0.16F, 0, 0, -3.4F, 0, -0.45F, 6.8F, 8.6F, 0.9F);
        boxRot(body, WHITE, -4.9F, 12.4F, -0.6F, 0, 0, 0.20F, -1.5F, 0, -2.5F, 3.0F, 6.4F, 5.0F);
        boxRot(body, WHITE, 4.9F, 12.4F, -0.6F, 0, 0, -0.20F, -1.5F, 0, -2.5F, 3.0F, 6.4F, 5.0F);
        boxRot(body, RED, -5.6F, 18.2F, -0.6F, 0, 0, 0.20F, -1.5F, 0, -2.5F, 3.0F, 1.0F, 5.0F);
        boxRot(body, RED, 5.6F, 18.2F, -0.6F, 0, 0, -0.20F, -1.5F, 0, -2.5F, 3.0F, 1.0F, 5.0F);
        rose(body, -5.4F, 14.6F, -3.0F, 3.0F);
        rose(body, 5.2F, 15.4F, -2.8F, 2.6F);
        leaf(body, -5.8F, 16.6F, -2.9F, 0.8F);
        leaf(body, 5.6F, 17.2F, -2.7F, -0.8F);
    }

    // ---------- braços: ombreiras enormes em camadas + rosas ----------
    private static void buildArm(PartDefinition arm, boolean right) {
        float s = right ? -1 : 1;
        float ax = right ? -3 : -1; // canto do cubo do braço
        box(arm, DARK, ax - 0.4F, -2.2F, -2.4F, 4.8F, 12.6F, 4.8F);          // manga escura
        PartDefinition pauldron = part(arm, "pauldron");
        // ombreira em camadas
        box(pauldron, WHITE, ax - 2.2F, -4.6F, -4.3F, 8.4F, 4.2F, 8.6F);
        box(pauldron, RED, ax - 2.5F, -1.2F, -4.6F, 9.0F, 1.3F, 9.2F);
        box(pauldron, WHITE_SHADE, ax - 1.8F, 0.1F, -3.9F, 7.6F, 2.6F, 7.8F);
        box(pauldron, RED, ax - 2.0F, 2.5F, -4.1F, 8.0F, 1.0F, 8.2F);
        spike(pauldron, RED, ax + (right ? -1.6F : 5.6F), -4.4F, -1.6F, s * 0.55F, 5.6F);
        spike(pauldron, WHITE, ax + (right ? -1.4F : 5.4F), -4.2F, 2.6F, s * 0.85F, 4.2F);
        // rosas: cacho grande no ombro esquerdo (referência), menor no direito
        if (!right) {
            rose(pauldron, 4.6F, -3.4F, -3.4F, 4.2F);
            rose(pauldron, 6.4F, -1.2F, -2.6F, 3.4F);
            rose(pauldron, 3.4F, -0.6F, -4.4F, 3.0F);
            rose(pauldron, 6.8F, 1.8F, -1.4F, 2.8F);
            rose(pauldron, 5.2F, 3.8F, -2.8F, 2.5F);
            leaf(pauldron, 2.6F, -4.6F, -4.0F, 0.8F);
            leaf(pauldron, 7.4F, -3.0F, -3.4F, -1.0F);
            leaf(pauldron, 4.2F, 2.2F, -4.6F, 0.5F);
            boxRot(pauldron, LEAF, 5.6F, 5.5F, -2.9F, 0, 0, 0.28F, -0.35F, -4.5F, -0.35F, 0.7F, 9.0F, 0.7F);
        } else {
            rose(pauldron, -4.4F, -3.0F, -3.2F, 3.2F);
            rose(pauldron, -5.8F, -0.4F, -2.2F, 2.6F);
            leaf(pauldron, -3.2F, -4.4F, -3.8F, -0.8F);
            boxRot(pauldron, LEAF, -4.6F, 5.0F, -2.8F, 0, 0, -0.25F, -0.35F, -4.0F, -0.35F, 0.7F, 8.0F, 0.7F);
        }
        // antebraço branco + cotovelo + manopla com garras
        box(arm, WHITE, ax - 0.7F, 5.6F, -2.7F, 5.4F, 5.2F, 5.4F);
        box(arm, RED, ax - 0.8F, 5.0F, -2.8F, 5.6F, 1.0F, 5.6F);
        box(arm, BLACK, ax - 0.5F, 10.6F, -2.5F, 5.0F, 2.4F, 5.0F);
        for (int i = 0; i < 3; i++) {
            boxRot(arm, BLACK, ax + 0.4F + i * 1.7F, 13.0F, -1.2F, 0.35F, 0, 0,
                    -0.45F, 0, -0.45F, 0.9F, 2.6F, 0.9F);
        }
        rose(arm, ax + 2, 7.8F, -3.2F, 2.2F);
    }

    // ---------- pernas e botas ----------
    private static void buildLeg(PartDefinition leg, boolean right, boolean bootsOnly) {
        if (!bootsOnly) {
            box(leg, DARK, -2.4F, -0.4F, -2.4F, 4.8F, 12.4F, 4.8F);
            box(leg, WHITE, -2.6F, 0.2F, -3.1F, 5.2F, 5.6F, 1.6F);            // coxa frontal
            box(leg, WHITE_SHADE, -2.6F, 0.2F, 1.7F, 5.2F, 5.6F, 1.4F);       // coxa traseira
            box(leg, RED, -2.7F, 5.6F, -2.9F, 5.4F, 1.6F, 5.8F);             // joelho
            rose(leg, 0, 6.4F, -3.6F, 2.4F);
            boxRot(leg, LEAF, right ? -2.9F : 2.9F, 4.2F, -2.2F, 0, 0, right ? 0.4F : -0.4F,
                    -0.35F, -3.6F, -0.35F, 0.7F, 7.2F, 0.7F);
            leaf(leg, right ? -3.2F : 3.2F, 1.6F, -2.4F, right ? 1.0F : -1.0F);
        }
        // canela + bota pontuda
        box(leg, WHITE, -2.6F, 7.4F, -3.0F, 5.2F, 4.8F, 5.9F);
        box(leg, RED, -2.75F, 11.6F, -3.15F, 5.5F, 1.1F, 6.2F);
        box(leg, BLACK, -2.5F, 12.4F, -3.4F, 5.0F, 1.8F, 7.6F);              // pé
        boxRot(leg, BLACK, 0, 13.4F, -4.4F, 0.18F, 0, 0, -1.7F, -0.7F, -2.6F, 3.4F, 1.4F, 2.8F); // bico
        spike(leg, RED, right ? -2.4F : 2.4F, 8.2F, 2.6F, right ? 0.5F : -0.5F, 3.4F);
        rose(leg, right ? -2.9F : 2.9F, 9.6F, -2.6F, 2.0F);
    }
}
