package de.modhelfer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public abstract class BaseScreen extends Screen {
    protected final Screen parent;

    protected BaseScreen(String title, Screen parent) {
        super(Component.literal(title));
        this.parent = parent;
    }

    protected static Config config() {
        return ModHelfer.STORAGE.config;
    }

    protected Button button(String label, int x, int y, int w, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, 20).build());
    }

    protected EditBox field(String hint, int x, int y, int w, String value, int maxLength, Consumer<String> onChange) {
        EditBox box = new EditBox(font, x, y, w, 20, Component.literal(hint));
        box.setHint(Component.literal(hint));
        box.setMaxLength(maxLength);
        box.setValue(value);
        box.setResponder(onChange);
        return addRenderableWidget(box);
    }

    protected int panelHalfWidth() {
        return 164;
    }

    protected boolean showTitle() {
        return true;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.renderBackground(graphics, mouseX, mouseY, delta);
        int half = Math.min(panelHalfWidth(), width / 2 - 2);
        Hud.background(graphics, config().style, width / 2 - half, 2, width / 2 + half, height - 2);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        if (showTitle()) graphics.drawCenteredString(font, title, width / 2, 8, Layout.color(config().style.titleColor));
    }

    protected void line(GuiGraphics graphics, String text, int x, int y, int maxWidth, String color) {
        Hud.text(graphics, font, config().style, text, x, y, maxWidth, color);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        ModHelfer.STORAGE.saveConfig();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
