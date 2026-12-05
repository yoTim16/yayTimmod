package de.modhelfer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

public class TimerEditScreen extends BaseScreen {
    private final Config.Timer timer;

    public TimerEditScreen(Screen parent, Config.Timer timer) {
        super("Timer bearbeiten", parent);
        this.timer = timer;
    }

    @Override
    protected void init() {
        int left = width / 2 - 154;
        field("Name", left, 24, 200, timer.name, 30, v -> timer.name = v);
        button("Aktiv: " + (timer.active ? "ja" : "nein"), left + 204, 24, 104, () -> { timer.active = !timer.active; rebuildWidgets(); });
        field("Minuten", left + 158, 48, 150, String.valueOf(timer.minutes), 4, v -> timer.minutes = number(v, timer.minutes, 1));
        field("Chatzeilen", left + 158, 72, 150, String.valueOf(timer.minLines), 4, v -> timer.minLines = number(v, timer.minLines, 0));
        button("Nachrichten bearbeiten (" + timer.messages.size() + ")", left, 96, 308,
                () -> minecraft.setScreen(new ListEditScreen("Nachrichten", this, () -> timer.messages, false)));
        button("Aus meinen Texten hinzufügen", left, 120, 308, () -> minecraft.setScreen(new TextPickScreen(this, text -> {
            if (!timer.messages.contains(text)) timer.messages.add(text);
        })));
        button("Löschen", left, height - 28, 150, () -> { config().timers.remove(timer); onClose(); });
        button("Fertig", left + 158, height - 28, 150, this::onClose);
    }

    private static int number(String text, int before, int min) {
        return text.matches("\\d{1,4}") ? Math.max(min, Integer.parseInt(text)) : before;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        int left = width / 2 - 154;
        String color = config().style.textColor;
        line(graphics, "Intervall in Minuten", left, 54, 154, color);
        line(graphics, "Mindest-Chatzeilen", left, 78, 154, color);
        line(graphics, "Mehrere Nachrichten werden abgewechselt.", left, 148, 308, color);
        line(graphics, "Gesendet wird, wenn Zeit UND Zeilen erreicht sind.", left, 160, 308, color);
    }
}
