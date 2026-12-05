package de.modhelfer;

import net.minecraft.client.gui.screens.Screen;

public class SettingsScreen extends BaseScreen {
    public SettingsScreen(Screen parent) {
        super("Einstellungen", parent);
    }

    @Override
    protected void init() {
        Config c = config();
        toggle(0, "Ton bei Treffer: " + onOff(c.sound), () -> c.sound = !c.sound);
        toggle(1, "Chat mitschreiben: " + onOff(c.logAllChat), () -> c.logAllChat = !c.logAllChat);
        toggle(2, "Filter-Fenster: " + onOff(c.hud), () -> c.hud = !c.hud);
        toggle(3, "Hotkey-Anzeige: " + onOff(c.quickHud), () -> c.quickHud = !c.quickHud);
        toggle(4, "Caps ab: " + c.capsPercent + "%", () -> c.capsPercent = next(c.capsPercent, 10, 50, 100));
        toggle(5, "Spam: " + c.spamRepeats + "x gleich", () -> c.spamRepeats = next(c.spamRepeats, 1, 2, 6));
        toggle(6, "Flood: " + c.floodMessages + " Nachrichten", () -> c.floodMessages = next(c.floodMessages, 1, 4, 12));
        toggle(7, "Zeitfenster: " + c.spamSeconds + " s", () -> c.spamSeconds = next(c.spamSeconds, 5, 5, 30));
        button("Namens-Ping...", width / 2 - 154, 124, 150, () -> minecraft.setScreen(new PingScreen(this)));
        button("Auto-Strafen...", width / 2 + 4, 124, 150, () -> minecraft.setScreen(new AutoRulesScreen(this)));
        button("Zurück", width / 2 - 75, height - 28, 150, this::onClose);
    }

    private static String onOff(boolean value) {
        return value ? "an" : "aus";
    }

    private static int next(int value, int step, int min, int max) {
        return value + step > max ? min : Math.max(min, value + step);
    }

    private void toggle(int index, String label, Runnable change) {
        button(label, width / 2 - 154 + (index % 2) * 158, 28 + (index / 2) * 24, 150, () -> {
            change.run();
            ModHelfer.STORAGE.saveConfig();
            rebuildWidgets();
        });
    }
}
