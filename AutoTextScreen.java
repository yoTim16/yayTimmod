package de.modhelfer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;

/** Eigene Texte und Timer. */
public class AutoTextScreen extends BaseScreen {
    private int scroll;

    public AutoTextScreen(Screen parent) {
        super("Auto-Texte und Timer", parent);
    }

    @Override
    protected void init() {
        Config c = config();
        int left = width / 2 - 154;
        button("Timer: " + (c.timersEnabled ? "AN" : "AUS"), left, 24, 150, () -> {
            ModHelfer.setTimers(!config().timersEnabled);
            rebuildWidgets();
        });
        button("Meine Texte", left + 158, 24, 150,
                () -> minecraft.setScreen(new ListEditScreen("Meine Texte", this, () -> config().texts, false)));
        button("Neuer Timer", left, 48, 308, () -> {
            Config.Timer timer = new Config.Timer();
            c.timers.add(timer);
            minecraft.setScreen(new TimerEditScreen(this, timer));
        });
        List<Config.Timer> timers = c.timers;
        int rows = Math.max(1, (height - 116) / 22);
        scroll = Layout.clamp(scroll, 0, Math.max(0, timers.size() - rows));
        for (int i = scroll; i < Math.min(timers.size(), scroll + rows); i++) {
            Config.Timer t = timers.get(i);
            String state = t.active ? "alle " + t.minutes + " min, " + t.minLines + " Zeilen" : "aus";
            button(t.name + "  [" + state + "]", left, 74 + (i - scroll) * 22, 308,
                    () -> minecraft.setScreen(new TimerEditScreen(this, t)));
        }
        button("Zurück", width / 2 - 75, height - 28, 150, this::onClose);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        rebuildWidgets();
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        String info = config().timersEnabled ? "Läuft nur auf: " + config().timerServer : "Timer starten auf dem aktuellen Server.";
        line(graphics, info, width / 2 - 154, height - 40, 308, config().style.textColor);
    }
}
