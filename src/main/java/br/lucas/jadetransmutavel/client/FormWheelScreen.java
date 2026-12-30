package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import br.lucas.jadetransmutavel.network.JadeNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * HUD circular do Coração Transmutável, refeito: claro, legível e do tamanho da tela.
 * Ícones grandes das formas, nome em cada slot e centro com nível/modo.
 */
public final class FormWheelScreen extends Screen {
    private static final ResourceLocation BACKGROUND =
            ResourceLocation.fromNamespaceAndPath(JadeTransmutavel.MODID, "textures/gui/form_wheel.png");
    private static final ResourceLocation ROSE_ANIM =
            ResourceLocation.fromNamespaceAndPath(JadeTransmutavel.MODID, "textures/gui/rose_anim.png");
    private static final String[] TIERS =
            {"moonwood", "stone", "copper", "iron", "gold", "diamond", "netherite"};
    private int hovered = -1;

    public FormWheelScreen() {
        super(Component.translatable("screen.jadetransmutavel.form_wheel"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Sem blur de menu e sem escurecer: o HUD é desenhado nítido sobre o jogo. */
    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

    private float scale() {
        return Math.max(0.62F, Math.min(1.12F, Math.min(width, height) / 470.0F));
    }

    private int radius() {
        return (int) (148 * scale());
    }

    private int slotX(int index) {
        double angle = -Math.PI / 2.0D + Math.PI * 2.0D * index / TransmutableItem.FORMS.length;
        return width / 2 + (int) (radius() * Math.cos(angle));
    }

    private int slotY(int index) {
        double angle = -Math.PI / 2.0D + Math.PI * 2.0D * index / TransmutableItem.FORMS.length;
        return height / 2 + (int) (radius() * Math.sin(angle));
    }

    private int findHovered(double mouseX, double mouseY) {
        int r = (int) (30 * scale());
        for (int i = 0; i < TransmutableItem.FORMS.length; i++) {
            double dx = mouseX - slotX(i);
            double dy = mouseY - slotY(i);
            if (dx * dx + dy * dy <= (double) r * r) return i;
        }
        return -1;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0x2E14081F);
        float s = scale();
        int cx = width / 2;
        int cy = height / 2;
        int wheel = (int) (392 * s);
        graphics.blit(BACKGROUND, cx - wheel / 2, cy - wheel / 2, wheel, wheel,
                0.0F, 0.0F, 512, 512, 512, 512);

        // rosa animada girando atrás do painel central
        int roseSize = (int) (210 * s);
        int roseFrame = (int) ((System.currentTimeMillis() / 140) % 8);
        graphics.pose().pushPose();
        graphics.pose().translate(cx, cy, 0);
        graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(
                (System.currentTimeMillis() % 24000) / 24000.0F * 360.0F));
        graphics.blit(ROSE_ANIM, -roseSize / 2, -roseSize / 2, roseSize, roseSize,
                0.0F, roseFrame * 128.0F, 128, 128, 128, 1024);
        graphics.pose().popPose();

        ItemStack held = Minecraft.getInstance().player == null
                ? ItemStack.EMPTY : Minecraft.getInstance().player.getMainHandItem();
        boolean isHeart = held.getItem() instanceof TransmutableItem;
        int level = isHeart ? TransmutableItem.getLevel(held) : 0;
        String current = isHeart ? TransmutableItem.getForm(held) : "sword";
        hovered = findHovered(mouseX, mouseY);

        int slot = (int) (56 * s);
        int icon = (int) (44 * s);
        for (int i = 0; i < TransmutableItem.FORMS.length; i++) {
            String form = TransmutableItem.FORMS[i];
            int x = slotX(i);
            int y = slotY(i);
            boolean selected = form.equals(current);
            boolean focus = i == hovered;
            int half = slot / 2 + (focus ? 3 : 0);

            int frame = focus ? 0xFFFF4D8D : selected ? 0xFF35E0C8 : 0xFFE8DFF2;
            graphics.fill(x - half, y - half, x + half, y + half, frame);
            graphics.fill(x - half + 3, y - half + 3, x + half - 3, y + half - 3, 0xF22A1233);
            graphics.fill(x - half + 6, y - half + 6, x + half - 6, y + half - 6,
                    focus ? 0xFF4A1B4D : 0xFF38193F);

            ResourceLocation tex = ResourceLocation.fromNamespaceAndPath(JadeTransmutavel.MODID,
                    "textures/item/variants/" + TIERS[level] + "_" + form + "_active.png");
            graphics.blit(tex, x - icon / 2, y - icon / 2, icon, icon,
                    0.0F, 0.0F, 128, 128, 128, 512);

            Component label = Component.translatable("form.jadetransmutavel." + form);
            int labelColor = focus ? 0xFFFFD7E8 : selected ? 0xFF9CF5E4 : 0xFFF3EAFB;
            graphics.drawCenteredString(font, label, x + 1, y + half + 5, 0xFF1A0B22);
            graphics.drawCenteredString(font, label, x, y + half + 4, labelColor);
            if (selected) {
                graphics.fill(x - 3, y - half - 8, x + 3, y - half - 2, 0xFF35E0C8);
            }
        }

        int panelW = (int) (196 * s);
        int panelH = (int) (86 * s);
        graphics.fill(cx - panelW / 2, cy - panelH / 2, cx + panelW / 2, cy + panelH / 2, 0xF7FFF3F8);
        graphics.fill(cx - panelW / 2 + 3, cy - panelH / 2 + 3,
                cx + panelW / 2 - 3, cy + panelH / 2 - 3, 0xFF2E1438);
        graphics.drawCenteredString(font,
                Component.translatable("screen.jadetransmutavel.form_wheel"),
                cx, cy - panelH / 2 + 10, 0xFFFF8FB8);
        graphics.drawCenteredString(font,
                Component.translatable("tooltip.jadetransmutavel.level", level + 1, 7,
                        Component.translatable("tier.jadetransmutavel." + level)),
                cx, cy - 8, 0xFFFFFFFF);
        String shown = hovered >= 0 ? TransmutableItem.FORMS[hovered] : current;
        graphics.drawCenteredString(font,
                Component.translatable("form.jadetransmutavel." + shown),
                cx, cy + 6, 0xFF7CF2DC);
        graphics.drawCenteredString(font,
                Component.translatable("screen.jadetransmutavel.select"),
                cx, cy + panelH / 2 - 18, 0xFFE8DFF2);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hovered >= 0 && hovered < TransmutableItem.FORMS.length) {
            PacketDistributor.sendToServer(new JadeNetwork.SelectForm(TransmutableItem.FORMS[hovered]));
            onClose();
            return true;
        }
        if (button == 0) {
            onClose();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(null);
    }
}
