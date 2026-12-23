package uk.iwaservice.sbwarmory.client;

import uk.iwaservice.sbwarmory.entity.AdvancedTargetEntity;
import uk.iwaservice.sbwarmory.network.ModNetworking;
import uk.iwaservice.sbwarmory.network.SetAdvancedTargetPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Settings screen for {@link AdvancedTargetEntity}: max health, armor and armor toughness. */
public class AdvancedTargetScreen extends Screen {

    private static final Attribute[] ATTRIBUTES = {Attributes.MAX_HEALTH, Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS};

    private final AdvancedTargetEntity target;
    private final EditBox[] boxes = new EditBox[3];
    private final Component[] labels = {
            Component.translatable("gui.sbwarmory.advanced_target.max_health", (int) AdvancedTargetEntity.MAX_HEALTH_LIMIT),
            Component.translatable("gui.sbwarmory.advanced_target.armor", (int) AdvancedTargetEntity.ARMOR_LIMIT),
            Component.translatable("gui.sbwarmory.advanced_target.toughness", (int) AdvancedTargetEntity.TOUGHNESS_LIMIT)};

    private AdvancedTargetScreen(AdvancedTargetEntity target) {
        super(Component.translatable("gui.sbwarmory.advanced_target.title"));
        this.target = target;
    }

    public static void open(AdvancedTargetEntity target) {
        Minecraft.getInstance().setScreen(new AdvancedTargetScreen(target));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        for (int i = 0; i < 3; i++) {
            EditBox box = new EditBox(font, x, height / 2 - 50 + i * 34, 200, 20, labels[i]);
            box.setFilter(s -> s.matches("[0-9]*\\.?[0-9]*"));
            box.setValue(trim(target.getAttributeBaseValue(ATTRIBUTES[i])));
            boxes[i] = addRenderableWidget(box);
        }
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> done()).bounds(x, height / 2 + 60, 98, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> onClose()).bounds(x + 102, height / 2 + 60, 98, 20).build());
    }

    private static String trim(double v) {
        return v == Math.rint(v) ? Long.toString((long) v) : Double.toString(v);
    }

    private void done() {
        float[] v = new float[3];
        for (int i = 0; i < 3; i++) {
            try {
                v[i] = Float.parseFloat(boxes[i].getValue());
            } catch (NumberFormatException e) {
                v[i] = (float) target.getAttributeBaseValue(ATTRIBUTES[i]); // empty / "." -> keep current
            }
        }
        ModNetworking.CHANNEL.sendToServer(new SetAdvancedTargetPacket(target.getId(), v[0], v[1], v[2]));
        onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        g.drawCenteredString(font, title, width / 2, height / 2 - 80, 0xFFFFFF);
        for (int i = 0; i < 3; i++) {
            g.drawString(font, labels[i], width / 2 - 100, height / 2 - 62 + i * 34, 0xA0A0A0);
        }
        super.render(g, mouseX, mouseY, partial);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
