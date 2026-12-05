package de.modhelfer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

/** Benachrichtigung, wenn dein Name im Chat steht. */
public class PingScreen extends BaseScreen {
    public PingScreen(Screen parent) {
        super("Namens-Ping", parent);
    }

    @Override
    protected void init() {
        Config c = config();
        int left = width / 2 - 154;
        button("Ping bei meinem Namen: " + (c.pingName ? "an" : "aus"), left, 28, 308,
                () -> { c.pingName = !c.pingName; rebuildWidgets(); });
        button("Ping-Ton: " + (c.pingSound ? "an" : "aus"), left, 52, 308,
                () -> { c.pingSound = !c.pingSound; rebuildWidgets(); });
        button("Weitere Ping-Wörter (Spitznamen)", left, 76, 308,
                () -> minecraft.setScreen(new ListEditScreen("Ping-Wörter", this, () -> config().pingWords, false)));
        button("Zurück", width / 2 - 75, height - 28, 150, this::onClose);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        line(graphics, "Test: /mh test hallo DeinName", width / 2 - 154, 106, 308, config().style.textColor);
    }
}
