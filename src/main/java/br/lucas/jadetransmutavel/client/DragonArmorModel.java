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
import net.minecraft.world.entity.player.Player;

import java.util.EnumMap;
import java.util.Map;

/**
 * Armadura Dracônica 3D: prata/branco com ouro e vermelho, chifres de dragão,
 * capa vermelha longa animada que se transforma em asas majestosas no voo.
 */
public final class DragonArmorModel extends HumanoidModel<LivingEntity> {
    private static final Map<EquipmentSlot, DragonArmorModel> CACHE = new EnumMap<>(EquipmentSlot.class);

    // regiões de material no atlas 256x256 (blocos 64x32)
    private static final int[] SILVER = {0, 0};
    private static final int[] SHADE = {64, 0};
    private static final int[] GOLD = {128, 0};
    private static final int[] DARK = {192, 0};
    private static final int[] RED = {0, 32};
    private static final int[] CAPE = {64, 32};
    private static final int[] FEATHER = {128, 32};
    private static final int[] GEM = {192, 32};
    private static final int[] BLACK = {0, 64};
    private static final int[] FEATHER_DARK = {64, 64};

    private final ModelPart chestAnim;
    private final ModelPart capeSeam;
    private final ModelPart capeR;
    private final ModelPart capeL;
    private final ModelPart wingR;
    private final ModelPart wingL;
    private final ModelPart pauldronR;
    private final ModelPart pauldronL;
    private float wingProgress;
    private float lastAge = -1;

    private DragonArmorModel(ModelPart root) {
        super(root);
        chestAnim = body.hasChild("chest_anim") ? body.getChild("chest_anim") : null;
        capeSeam = body.hasChild("cape_seam") ? body.getChild("cape_seam") : null;
        capeR = body.hasChild("cape_r") ? body.getChild("cape_r") : null;
        capeL = body.hasChild("cape_l") ? body.getChild("cape_l") : null;
        wingR = body.hasChild("wing_r") ? body.getChild("wing_r") : null;
        wingL = body.hasChild("wing_l") ? body.getChild("wing_l") : null;
        pauldronR = rightArm.hasChild("pauldron") ? rightArm.getChild("pauldron") : null;
        pauldronL = leftArm.hasChild("pauldron") ? leftArm.getChild("pauldron") : null;
    }

    public static DragonArmorModel forSlot(EquipmentSlot slot) {
        return CACHE.computeIfAbsent(slot,
                s -> new DragonArmorModel(createLayer(s).bakeRoot()));
    }

    private static LayerDefinition createLayer(EquipmentSlot slot) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offset(0, 0, 0));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(0, 0, 0));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(),
                PartPose.offset(-5, 2, 0));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(),
                PartPose.offset(5, 2, 0));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(),
                PartPose.offset(-1.9F, 12, 0));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(),
                PartPose.offset(1.9F, 12, 0));

        switch (slot) {
            case HEAD -> buildHelmet(head);
            case CHEST -> {
                buildChest(body);
                buildCape(body);
                buildWing(body, -1, "wing_r");
                buildWing(body, 1, "wing_l");
                buildArm(rightArm, -1);
                buildArm(leftArm, 1);
            }
            case LEGS -> {
                buildWaist(body);
                buildLeg(rightLeg, -1, true);
                buildLeg(leftLeg, 1, true);
            }
            case FEET -> {
                buildLeg(rightLeg, -1, false);
                buildLeg(leftLeg, 1, false);
            }
            default -> {
            }
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(LivingEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }

    /**
     * A camada de armadura do jogo NÃO chama setupAnim do modelo customizado,
     * então a animação roda daqui, chamada a cada frame ao montar o modelo.
     */
    public void animate(LivingEntity entity, EquipmentSlot slot) {
        float age = entity.tickCount + (System.currentTimeMillis() % 50) / 50.0F;
        float speed = entity.walkAnimation.speed();
        float walkPos = entity.walkAnimation.position();
        float breath = (float) Math.sin(age * 0.08F);
        if (chestAnim != null) {
            float s = 1.0F + 0.018F * breath;
            chestAnim.xScale = s;
            chestAnim.zScale = s;
            chestAnim.y = -0.06F * breath;
        }
        if (pauldronR != null) {
            pauldronR.y = 0.16F * (float) Math.sin(age * 0.08F + 0.5F);
            pauldronR.zRot = 0.03F * (float) Math.sin(age * 0.06F);
        }
        if (pauldronL != null) {
            pauldronL.y = 0.16F * (float) Math.sin(age * 0.08F + 2.0F);
            pauldronL.zRot = -0.03F * (float) Math.sin(age * 0.06F + 1.0F);
        }

        boolean flying = entity instanceof Player player
                && (player.getAbilities().flying || player.isFallFlying()
                || (!player.onGround() && player.getDeltaMovement().y < -0.55D));
        float dt = lastAge < 0 ? 1.0F : Math.min(4.0F, Math.max(0.0F, age - lastAge));
        lastAge = age;
        float target = flying ? 1.0F : 0.0F;
        wingProgress += Math.signum(target - wingProgress)
                * Math.min(Math.abs(target - wingProgress), dt * 0.05F);
        float p = wingProgress;
        float ease = p * p * (3.0F - 2.0F * p);

        if (capeSeam != null) {
            capeSeam.visible = p < 0.18F;
            float dragS = Math.min(1.0F, speed * 2.2F);
            capeSeam.xRot = 0.06F + dragS * 0.42F
                    + 0.06F * (float) Math.sin(age * 0.11F);
            capeSeam.zRot = 0.05F * (float) Math.sin(age * 0.09F + 0.7F);
            float ss = Math.max(0.04F, 1.0F - p * 5.0F);
            capeSeam.xScale = ss;
        }
        // capa viva estilo Spawn: ondula sozinha, arrasta ao andar, rasga virando asa
        for (ModelPart cape : new ModelPart[]{capeR, capeL}) {
            if (cape == null) continue;
            int side = cape == capeL ? 1 : -1;
            cape.visible = p < 0.94F;
            float drag = Math.min(1.0F, speed * 2.2F);
            cape.xRot = 0.06F + drag * 0.42F
                    + 0.05F * (float) Math.sin(age * 0.09F + side)
                    + 0.04F * (float) Math.sin(walkPos * 0.9F) * drag
                    - ease * 0.9F;
            cape.zRot = side * ease * 1.35F
                    + (0.05F + 0.03F * (float) Math.sin(age * 0.05F + side))
                    * (float) Math.sin(age * 0.09F + side * 2.0F) * (1.0F - ease);
            cape.yRot = side * ease * 0.55F;
            float cs = Math.max(0.04F, 1.0F - ease * 0.94F);
            cape.xScale = cs;
            cape.yScale = Math.max(0.04F, 1.0F - ease * 0.75F);
            cape.zScale = cs;
        }
        float flap = flying
                ? (float) Math.sin(age * 0.42F) * 0.55F
                : (float) Math.sin(age * 0.07F) * 0.04F;
        for (ModelPart wing : new ModelPart[]{wingR, wingL}) {
            if (wing == null) continue;
            int side = wing == wingL ? 1 : -1;
            wing.visible = p > 0.04F;
            float ws = Math.max(0.04F, ease) * 2.30F;
            wing.xScale = ws;
            wing.yScale = ws;
            wing.zScale = ws;
            wing.zRot = side * ((1.0F - ease) * 1.25F - 0.40F * ease - flap);
            // sempre varrida para trás: nunca atravessa o corpo
            wing.yRot = -side * ((1.0F - ease) * 0.55F + ease * 0.12F);
            wing.xRot = -0.20F - ease * 0.22F;
            // onda de batida passando pelas 4 articulações
            ModelPart seg = wing.hasChild("seg0") ? wing.getChild("seg0") : null;
            for (int i = 0; seg != null && i < 6; i++) {
                // lento e pesado perto do corpo, rápido e solto na ponta
                float amp = 0.035F + i * i * 0.028F;
                float wave = flying
                        ? (float) Math.sin(age * 0.34F - i * 0.8F) * amp
                        : (float) Math.sin(age * 0.07F - i * 0.6F) * 0.03F;
                seg.zRot = side * ((1.0F - ease) * (0.55F - i * 0.10F) + ease * 0.02F - wave);
                // base sempre para trás; só a ponta vem à frente no fim da batida
                // varredura sempre para trás, aumentando até a ponta
                float sweep = flying ? 0.16F + i * 0.05F : 0.12F;
                seg.yRot = -side * ((1.0F - ease) * 0.30F + ease * sweep);
                seg.xRot = flying
                        ? 0.03F * (i + 1) * (float) Math.sin(age * 0.34F - i * 0.9F)
                        : 0.0F;
                seg = seg.hasChild("seg" + (i + 1)) ? seg.getChild("seg" + (i + 1)) : null;
            }
        }
        applyTransformScale(entity, slot);
    }

    private void applyTransformScale(LivingEntity entity, EquipmentSlot slot) {
        if (entity instanceof Player player) {
            float s = TransformFx.slotScale(player, slot);
            head.xScale = head.yScale = head.zScale = s;
            body.xScale = body.yScale = body.zScale = s;
            rightArm.xScale = rightArm.yScale = rightArm.zScale = s;
            leftArm.xScale = leftArm.yScale = leftArm.zScale = s;
            rightLeg.xScale = rightLeg.yScale = rightLeg.zScale = s;
            leftLeg.xScale = leftLeg.yScale = leftLeg.zScale = s;
        }
    }

    // ---------- peças ----------
    private static void buildHelmet(PartDefinition head) {
        box(head, SILVER, -4.6F, -8.6F, -4.6F, 9.2F, 8.8F, 9.2F);
        box(head, SHADE, -4.6F, -8.6F, 3.4F, 9.2F, 8.8F, 1.2F);
        box(head, GOLD, -4.8F, -5.4F, -4.8F, 9.6F, 0.9F, 9.6F);           // faixa dourada
        box(head, DARK, -3.6F, -4.4F, -4.9F, 7.2F, 1.7F, 0.7F);           // visor
        box(head, GEM, -3.2F, -4.0F, -5.15F, 2.4F, 0.8F, 0.4F);           // olhos de rubi
        box(head, GEM, 0.8F, -4.0F, -5.15F, 2.4F, 0.8F, 0.4F);
        boxRot(head, SILVER, 0, -1.2F, -4.7F, 0.3F, 0, 0, -2.6F, 0, -0.5F, 5.2F, 2.6F, 1.0F); // focinho
        box(head, GOLD, -0.5F, -0.4F, -5.5F, 1.0F, 1.8F, 0.6F);           // presa central
        boxRot(head, GEM, 0, -7.6F, -4.9F, 0, 0, 0.785F, -0.9F, -0.9F, -0.35F, 1.8F, 1.8F, 0.7F);
        for (int side : new int[]{-1, 1}) {
            // chifre dourado curvado em segmentos
            boxRot(head, GOLD, side * 3.9F, -8.2F, -0.6F, -0.35F, 0, side * 0.55F,
                    -0.8F, -5.0F, -0.8F, 1.6F, 5.2F, 1.6F);
            boxRot(head, GOLD, side * 6.2F, -12.4F, -2.0F, -0.55F, 0, side * 0.30F,
                    -0.55F, -4.6F, -0.55F, 1.1F, 4.8F, 1.1F);
            boxRot(head, RED, side * 7.3F, -16.6F, -3.6F, -0.7F, 0, side * 0.18F,
                    -0.32F, -3.2F, -0.32F, 0.64F, 3.4F, 0.64F);
            // chifre menor interno + barbatana vermelha lateral
            boxRot(head, GOLD, side * 1.7F, -8.6F, 0.6F, -0.25F, 0, side * 0.22F,
                    -0.5F, -3.8F, -0.5F, 1.0F, 4.0F, 1.0F);
            boxRot(head, RED, side * 4.9F, -4.6F, 1.2F, 0.2F, side * 0.5F, side * 0.85F,
                    -0.35F, -4.4F, -1.6F, 0.7F, 4.6F, 3.2F);
            boxRot(head, GOLD, side * 4.4F, -1.6F, -3.4F, 0.5F, 0, side * 0.4F,
                    -0.4F, 0, -0.4F, 0.8F, 2.8F, 0.8F);                    // presa lateral
        }
        // crista vermelha no topo
        for (int i = 0; i < 4; i++) {
            boxRot(head, RED, 0, -8.8F, -3.4F + i * 2.2F, -0.35F - i * 0.12F, 0, 0,
                    -0.35F, -2.6F + i * 0.25F, -0.7F, 0.7F, 2.8F - i * 0.25F, 1.4F);
        }
    }

    private static void buildChest(PartDefinition body) {
        PartDefinition chest = part(body, "chest_anim");
        box(chest, DARK, -4.4F, 0, -2.4F, 8.8F, 12.2F, 4.8F);
        box(chest, SILVER, -4.9F, -0.4F, -3.2F, 9.8F, 7.6F, 6.4F);        // couraça
        box(chest, SHADE, -4.9F, 5.2F, -3.3F, 9.8F, 1.2F, 6.6F);
        // placas de escama em V com filete dourado
        for (int i = 0; i < 3; i++) {
            float y = 0.8F + i * 1.9F;
            float w = 8.6F - i * 1.5F;
            boxRot(chest, i % 2 == 0 ? SILVER : SHADE, 0, y, -3.55F, 0.16F, 0, 0,
                    -w / 2, -0.8F, -0.4F, w, 1.7F, 0.8F);
            box(chest, GOLD, -w / 2, y + 0.75F, -3.95F, w, 0.4F, 0.45F);
        }
        boxRot(chest, GEM, 0, 2.6F, -4.1F, 0, 0, 0.785F, -1.25F, -1.25F, -0.4F, 2.5F, 2.5F, 0.8F);
        box(chest, GOLD, -5.1F, -1.0F, -3.4F, 10.2F, 1.0F, 6.8F);         // gola
        box(chest, RED, -2.2F, 7.4F, -3.0F, 4.4F, 4.6F, 0.7F);            // faixa vermelha
        box(chest, GOLD, -5.0F, 11.4F, -3.3F, 10.0F, 1.3F, 6.6F);         // cinto
        boxRot(chest, GEM, 0, 12.05F, -3.6F, 0, 0, 0.785F, -0.8F, -0.8F, -0.3F, 1.6F, 1.6F, 0.6F);
        box(chest, SILVER, -4.6F, 0.2F, 2.6F, 9.2F, 7.0F, 1.0F);          // costas
        box(chest, GOLD, -0.6F, 0.4F, 3.6F, 1.2F, 8.6F, 0.7F);            // espinha dourada
        for (int i = 0; i < 4; i++) {
            boxRot(chest, GOLD, 0, 1.2F + i * 2.1F, 4.0F, 0.7F, 0, 0,
                    -0.35F, -1.5F, -0.35F, 0.7F, 1.7F, 0.7F);             // espinhos dorsais
        }
    }

    private static void buildCape(PartDefinition body) {
        buildCapeHalf(body, -1, "cape_r");
        buildCapeHalf(body, 1, "cape_l");
        PartDefinition seam = body.addOrReplaceChild("cape_seam", CubeListBuilder.create(),
                PartPose.offset(0, 0.4F, 3.4F));
        box(seam, CAPE, -1.6F, 0, 0.55F, 3.2F, 31.0F, 0.9F);
        box(seam, RED, -0.45F, 0, 1.35F, 0.9F, 31.0F, 0.35F);
        boxRot(seam, CAPE, 0, 31.2F, 1.9F, 0.12F, 0, 0.785F,
                -1.5F, -1.5F, -0.4F, 3.0F, 3.0F, 0.8F);
    }

    private static void buildCapeHalf(PartDefinition body, int side, String name) {
        PartDefinition cape = body.addOrReplaceChild(name, CubeListBuilder.create(),
                PartPose.offset(0, 0.4F, 3.4F));
        float[][] panels = {
                {0, 9.5F}, {9.0F, 8.5F}, {17.0F, 7.5F}, {24.0F, 7.0F}};
        for (int i = 0; i < panels.length; i++) {
            float y = panels[i][0];
            float h = panels[i][1];
            float w = 8.4F + i * 0.55F;
            float x = side < 0 ? -w : 0;
            float z = i * 0.45F;
            box(cape, CAPE, x, y, z, w, h, 1.15F);
            box(cape, RED, x, y, z - 0.35F, w, 0.9F, 0.45F);
            box(cape, FEATHER_DARK, x + (side < 0 ? 0 : w - 0.8F), y, z + 0.2F, 0.8F, h, 0.8F);
        }
        for (int i = 0; i < 4; i++) {
            float x = side * (1.0F + i * 2.6F);
            boxRot(cape, CAPE, x, 30.8F, 1.9F, 0.12F, 0, 0.785F,
                    -1.15F, -1.15F, -0.28F, 2.3F, 2.3F, 0.56F);
            box(cape, FEATHER_DARK, x - 0.35F, 31.8F, 1.75F, 0.7F, 1.4F, 0.4F);
        }
        float fx = side < 0 ? -8.6F : 0;
        box(cape, GOLD, fx, -0.6F, -0.5F, 8.6F, 1.3F, 1.6F);
        boxRot(cape, GEM, side * 2.4F, 6.0F, 0.75F, 0, 0, 0.785F,
                -0.8F, -0.8F, -0.25F, 1.6F, 1.6F, 0.5F);
    }

    private static void buildWing(PartDefinition body, int side, String name) {
        PartDefinition wing = body.addOrReplaceChild(name, CubeListBuilder.create(),
                PartPose.offset(side * 2.4F, 0.6F, 3.6F));
        // conexão pequena e elegante com as costas
        box(wing, DARK, -1.1F, -1.6F, -1.0F, 2.2F, 3.4F, 1.8F);
        boxRot(wing, RED, 0, -0.4F, 0.9F, 0, 0, 0.785F,
                -0.65F, -0.65F, -0.25F, 1.3F, 1.3F, 0.5F);
        PartDefinition parent = wing;
        float[] segLen = {6.5F, 6.5F, 6.0F, 5.5F, 5.0F, 4.5F};
        float[] featherLen = {12.0F, 15.0F, 18.0F, 20.0F, 19.0F, 16.0F};
        for (int seg = 0; seg < 6; seg++) {
            PartDefinition part = parent.addOrReplaceChild("seg" + seg,
                    CubeListBuilder.create(),
                    seg == 0 ? PartPose.ZERO
                            : PartPose.offset(side * segLen[seg - 1], -1.1F, -0.5F));
            // osso fino escuro do segmento
            boxRot(part, DARK, 0, 0, 0, -0.08F, 0, side * 1.42F,
                    -0.42F, -segLen[seg], -0.42F, 0.84F, segLen[seg] + 0.4F, 0.84F);
            // junta pequena
            box(part, SHADE, -0.65F, -0.65F, -0.6F, 1.3F, 1.3F, 1.2F);
            // penas reconhecíveis: base larga, ponta afunilada, em 3 camadas
            for (int row = 0; row < 3; row++) {
                int count = 5 - row;
                for (int i = 0; i < count; i++) {
                    float fx = side * (0.8F + i * (segLen[seg] / count));
                    float len = featherLen[seg] - row * 4.0F - i * 0.4F;
                    if (seg == 5) len *= 1.0F - i * 0.15F;
                    int[] mat = row == 0 ? FEATHER : row == 1 ? RED : FEATHER_DARK;
                    float rz = side * (0.20F + i * 0.06F + seg * 0.03F);
                    float z = 0.65F - row * 0.6F;
                    // base da pena
                    boxRot(part, mat, fx, -0.4F + row * 1.7F, z,
                            0.10F, side * (0.05F + i * 0.04F), rz,
                            -1.25F, -0.3F, -0.28F, 2.5F, len * 0.62F, 0.56F);
                    // ponta afunilada da pena
                    boxRot(part, row == 2 ? FEATHER_DARK : FEATHER,
                            fx + side * len * 0.13F, len * 0.58F + row * 1.7F, z,
                            0.10F, side * (0.05F + i * 0.04F), rz,
                            -0.62F, -0.3F, -0.26F, 1.24F, len * 0.46F, 0.52F);
                    // haste central escura
                    boxRot(part, BLACK, fx, -0.2F + row * 1.7F, z - 0.34F,
                            0.10F, side * (0.05F + i * 0.04F), rz,
                            -0.16F, -0.3F, -0.10F, 0.32F, len * 0.92F, 0.2F);
                }
            }
            if (seg == 5) {
                boxRot(part, FEATHER_DARK, side * segLen[seg], -0.8F, -0.4F,
                        0, 0, side * 1.9F, -0.4F, -6.5F, -0.4F, 0.8F, 6.8F, 0.8F);
            }
            parent = part;
        }
    }

    private static void buildArm(PartDefinition arm, int side) {
        float ax = side < 0 ? -3.4F : -0.6F;
        box(arm, DARK, ax - 0.3F, -2.0F, -2.3F, 4.6F, 12.4F, 4.6F);
        PartDefinition pauldron = part(arm, "pauldron");
        float cx = ax + 2.0F;
        // ombreira de escamas em camadas com espinhos dourados
        box(pauldron, SILVER, cx - 4.4F, -4.6F, -4.4F, 8.8F, 3.2F, 8.8F);
        box(pauldron, SHADE, cx - 4.9F, -2.2F, -4.9F, 9.8F, 2.4F, 9.8F);
        box(pauldron, SILVER, cx - 4.2F, 0.0F, -4.2F, 8.4F, 2.0F, 8.4F);
        box(pauldron, GOLD, cx - 4.9F, -2.5F, -4.9F, 9.8F, 0.55F, 9.8F);
        box(pauldron, GOLD, cx - 4.2F, 1.8F, -4.2F, 8.4F, 0.5F, 8.4F);
        for (int i = 0; i < 3; i++) {
            boxRot(pauldron, GOLD, cx + side * (3.6F + i * 0.7F), -4.4F + i * 1.8F,
                    -2.6F + i * 2.6F, 0, 0, side * (0.85F - i * 0.15F),
                    -0.5F, -4.2F, -0.5F, 1.0F, 4.4F, 1.0F);
        }
        boxRot(pauldron, GEM, cx + side * 4.6F, -3.4F, 0, 0, 0, 0.785F,
                -0.8F, -0.8F, -0.3F, 1.6F, 1.6F, 0.6F);
        // antebraço e garra
        box(arm, SILVER, ax - 0.5F, 3.4F, -2.6F, 5.0F, 5.4F, 5.2F);
        box(arm, GOLD, ax - 0.5F, 8.4F, -2.6F, 5.0F, 0.8F, 5.2F);
        box(arm, DARK, ax - 0.2F, 9.2F, -2.3F, 4.4F, 3.0F, 4.6F);
        for (int i = 0; i < 3; i++) {
            boxRot(arm, GOLD, ax + 0.6F + i * 1.5F, 12.0F, -1.8F, 0.45F, 0, 0,
                    -0.35F, 0, -0.35F, 0.7F, 2.2F, 0.7F);
        }
    }

    private static void buildWaist(PartDefinition body) {
        box(body, GOLD, -5.0F, 11.2F, -3.3F, 10.0F, 1.4F, 6.6F);
        for (int side : new int[]{-1, 1}) {
            boxRot(body, SILVER, side * 4.6F, 12.4F, -0.6F, 0.1F, 0, side * 0.22F,
                    -1.9F, 0, -2.4F, 3.8F, 6.4F, 4.8F);                   // tasset
            boxRot(body, GOLD, side * 5.4F, 18.2F, -0.6F, 0.1F, 0, side * 0.22F,
                    -0.45F, 0, -0.45F, 0.9F, 2.6F, 0.9F);
        }
        box(body, RED, -1.7F, 12.4F, -3.5F, 3.4F, 7.6F, 0.6F);            // pano frontal
        box(body, GOLD, -1.7F, 19.4F, -3.6F, 3.4F, 0.6F, 0.7F);
    }

    private static void buildLeg(PartDefinition leg, int side, boolean thigh) {
        if (thigh) {
            box(leg, SILVER, -2.5F, -1.2F, -2.7F, 5.0F, 7.4F, 5.4F);
            box(leg, SHADE, -2.5F, 4.6F, -2.8F, 5.0F, 1.0F, 5.6F);
            boxRot(leg, GOLD, side * 2.7F, 0.6F, 0, 0, 0, side * 0.7F,
                    -0.45F, -3.4F, -0.45F, 0.9F, 3.6F, 0.9F);
            box(leg, RED, -0.5F, 0.4F, -3.0F, 1.0F, 4.6F, 0.5F);
        } else {
            box(leg, SILVER, -2.4F, 5.4F, -2.6F, 4.8F, 6.4F, 5.2F);      // canela
            box(leg, GOLD, -2.4F, 5.4F, -2.7F, 4.8F, 0.8F, 5.4F);
            boxRot(leg, GOLD, 0, 7.2F, -2.9F, 0, 0, 0.785F,
                    -1.0F, -1.0F, -0.3F, 2.0F, 2.0F, 0.6F);               // joelho
            boxRot(leg, GOLD, side * 2.6F, 8.6F, 0.8F, -0.4F, 0, side * 0.55F,
                    -0.4F, -3.0F, -0.4F, 0.8F, 3.2F, 0.8F);               // esporão
            box(leg, DARK, -2.3F, 11.4F, -2.5F, 4.6F, 1.6F, 5.0F);       // bota
            boxRot(leg, DARK, 0, 12.6F, -3.4F, 0.35F, 0, 0,
                    -1.7F, -0.7F, -2.2F, 3.4F, 1.4F, 2.6F);               // bico pontudo
            box(leg, GOLD, -2.3F, 11.0F, -2.6F, 4.6F, 0.55F, 5.2F);
        }
    }

    // ---------- helpers ----------
    private static int counter;

    private static PartDefinition part(PartDefinition parent, String name) {
        return parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
    }

    private static void box(PartDefinition parent, int[] mat,
                            float x, float y, float z, float w, float h, float d) {
        parent.addOrReplaceChild("p" + (counter++),
                CubeListBuilder.create().texOffs(mat[0], mat[1]).addBox(x, y, z, w, h, d),
                PartPose.ZERO);
    }

    private static void boxRot(PartDefinition parent, int[] mat,
                               float px, float py, float pz,
                               float rx, float ry, float rz,
                               float x, float y, float z, float w, float h, float d) {
        parent.addOrReplaceChild("p" + (counter++),
                CubeListBuilder.create().texOffs(mat[0], mat[1]).addBox(x, y, z, w, h, d),
                PartPose.offsetAndRotation(px, py, pz, rx, ry, rz));
    }
}
