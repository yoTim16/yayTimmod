package de.modhelfer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

public class PunishEditScreen extends BaseScreen {
    private final Config.Punishment punishment;

    public PunishEditScreen(Screen parent, Config.Punishment punishment) {
        super("Strafe bearbeiten", parent);
        this.punishment = punishment;
    }

    @Override
    protected void init() {
        int left = width / 2 - 154;
        field("Name", left, 24, 308, punishment.label, 30, v -> punishment.label = v);
        field("Befehl ohne /", left, 48, 308, punishment.command, 200, v -> punishment.command = v);
        button("Mit Dauer: " + (punishment.timed ? "ja" : "nein"), left, 72, 150,
                () -> { punishment.timed = !punishment.timed; rebuildWidgets(); });
        button("Löschen", left + 158, 72, 150, () -> { config().punishments.remove(punishment); onClose(); });
        button("Fertig", width / 2 - 75, height - 28, 150, this::onClose);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        line(graphics, "Platzhalter: {player} {duration} {reason}", width / 2 - 154, 102, 308, config().style.textColor);
    }
}
