package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import br.lucas.jadetransmutavel.network.JadeNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Locale;

public final class FormWheelScreen extends Screen {
    private static final ResourceLocation BACKGROUND =
            ResourceLocation.fromNamespaceAndPath(JadeTransmutavel.MODID, "textures/gui/form_wheel.png");
    private int hovered = -1;

    public FormWheelScreen() {
        super(Component.translatable("screen.jadetransmutavel.form_wheel"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int centerX() { return width / 2; }
    private int centerY() { return height / 2; }

    private int slotX(int index) {
        double angle = -Math.PI / 2.0D + (Math.PI * 2.0D * index / TransmutableItem.FORMS.length);
        return centerX() + (int) (92.0D * Math.cos(angle));
    }

    private int slotY(int index) {
        double angle = -Math.PI / 2.0D + (Math.PI * 2.0D * index / TransmutableItem.FORMS.length);
        return centerY() + (int) (92.0D * Math.sin(angle));
    }

    private int findHovered(double mouseX, double mouseY) {
        for (int i = 0; i < TransmutableItem.FORMS.length; i++) {
            double dx = mouseX - slotX(i);
            double dy = mouseY - slotY(i);
            if (dx * dx + dy * dy <= 22.0D * 22.0D) return i;
        }
        return -1;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0x99040A10);
        int cx = centerX();
        int cy = centerY();
        graphics.blit(BACKGROUND, cx - 128, cy - 128, 0.0F, 0.0F, 256, 256, 256, 256);

        ItemStack held = Minecraft.getInstance().player == null
                ? ItemStack.EMPTY : Minecraft.getInstance().player.getMainHandItem();
        int level = held.getItem() instanceof TransmutableItem ? TransmutableItem.getLevel(held) : 0;
        String current = held.getItem() instanceof TransmutableItem ? TransmutableItem.getForm(held) : "sword";
        hovered = findHovered(mouseX, mouseY);

        for (int i = 0; i < TransmutableItem.FORMS.length; i++) {
            int x = slotX(i);
            int y = slotY(i);
            boolean selected = TransmutableItem.FORMS[i].equals(current);
            boolean focus = i == hovered;
            int color = focus ? 0xFFB4FFE0 : selected ? 0xFF5BE0B4 : 0xFF315D58;
            graphics.fill(x - 19, y - 19, x + 19, y + 19, 0xCC08161B);
            graphics.fill(x - 16, y - 16, x + 16, y + 16, color);
            graphics.fill(x - 13, y - 13, x + 13, y + 13, 0xFF10262A);

            ItemStack preview = held.isEmpty() ? new ItemStack(JadeTransmutavel.TRANSMUTABLE_HEART.get()) : held.copy();
            if (preview.getItem() instanceof TransmutableItem) {
                preview.set(DataComponents.CUSTOM_MODEL_DATA,
                        new CustomModelData(TransmutableItem.modelValue(level, TransmutableItem.FORMS[i], false)));
            }
            graphics.renderItem(preview, x - 8, y - 8);
            if (focus) {
                graphics.drawCenteredString(font,
                        Component.translatable("form.jadetransmutavel." + TransmutableItem.FORMS[i]),
                        x, y + 22, 0xFFE8FFF5);
            }
        }

        graphics.fill(cx - 48, cy - 27, cx + 48, cy + 27, 0xDD0A171D);
        graphics.drawCenteredString(font, Component.translatable("screen.jadetransmutavel.form_wheel"), cx, cy - 18, 0xFFB3F6D7);
        graphics.drawCenteredString(font,
                Component.translatable("tooltip.jadetransmutavel.level", level + 1, 7,
                        Component.translatable("tier.jadetransmutavel." + level)),
                cx, cy - 4, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("screen.jadetransmutavel.select"), cx, cy + 11, 0xFF8CC3B1);
        super.render(graphics, mouseX, mouseY, partialTick);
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
