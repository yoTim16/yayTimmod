package de.modhelfer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;

/** Strafe, Dauer und Grund waehlen, Befehl pruefen, senden. Dazu Notizen zum Spieler. */
public class PunishScreen extends BaseScreen {
    private final String player;
    private int type;
    private int duration;
    private int reason;
    private String custom = "";
    private String note = "";
    private boolean confirm;

    public PunishScreen(String player, Screen parent) {
        super("Spieler: " + player, parent);
        this.player = player;
    }

    private static <T> T pick(List<T> list, int index) {
        return list.get(Math.floorMod(index, list.size()));
    }

    private String command() {
        Config c = ModHelfer.STORAGE.config;
        Config.Punishment p = pick(c.punishments, type);
        String why = custom.isBlank() ? pick(c.reasons, reason) : custom.trim();
        return p.command.replace("{player}", player)
                .replace("{duration}", p.timed ? pick(c.durations, duration) : "")
                .replace("{reason}", why)
                .replaceAll(" +", " ").trim();
    }

    @Override
    protected void init() {
        Config c = ModHelfer.STORAGE.config;
        if (c.punishments.isEmpty() || c.durations.isEmpty() || c.reasons.isEmpty()) {
            button("Config ist unvollständig - Schließen", width / 2 - 120, 40, 240, this::onClose);
            return;
        }
        int left = width / 2 - 154;
        button("Strafe: " + pick(c.punishments, type).label, left, 24, 150, () -> { type++; changed(); });
        button("Dauer: " + (pick(c.punishments, type).timed ? pick(c.durations, duration) : "-"), left + 158, 24, 150,
                () -> { duration++; changed(); });
        button("Grund: " + pick(c.reasons, reason), left, 48, 308, () -> { reason++; changed(); });

        field("Eigener Grund (optional)", left, 72, 308, custom, 100, v -> { custom = v; confirm = false; });

        button(confirm ? "Wirklich senden? Nochmal klicken" : "Strafe ausführen", left, 108, 308, () -> {
            if (!confirm) {
                confirm = true;
                rebuildWidgets();
                return;
            }
            String command = command();
            minecraft.setScreen(null);
            ModHelfer.send(command);
            ModHelfer.STORAGE.addNote(player, "Befehl gesendet: /" + command);
        });

        field("Neue Notiz", left, 134, 230, note, 200, v -> note = v);
        button("Speichern", left + 234, 134, 74, () -> {
            if (note.isBlank()) return;
            ModHelfer.STORAGE.addNote(player, note.trim());
            note = "";
            rebuildWidgets();
        });

        button("Schnellbefehle", left, height - 28, 150, () -> minecraft.setScreen(new QuickScreen(player, this)));
        button("Zurück", left + 158, height - 28, 150, this::onClose);
    }

    private void changed() {
        confirm = false;
        rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        Config c = ModHelfer.STORAGE.config;
        if (c.punishments.isEmpty() || c.durations.isEmpty() || c.reasons.isEmpty()) return;
        int left = width / 2 - 154;
        line(graphics, "/" + command(), left, 96, 308, c.style.nameColor);
        List<String> notes = ModHelfer.STORAGE.notes(player);
        int y = 160;
        for (int i = notes.size() - 1; i >= 0 && y < height - 40; i--, y += 10) {
            line(graphics, notes.get(i), left, y, 308, c.style.textColor);
        }
    }
}
