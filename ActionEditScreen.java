package de.modhelfer;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Einen Schnellbefehl bearbeiten und eine Taste belegen. */
public class ActionEditScreen extends BaseScreen {
    private final Config.Quick action;
    private boolean capturing;
    private String info = "";

    public ActionEditScreen(Screen parent, Config.Quick action) {
        super("Schnellbefehl bearbeiten", parent);
        this.action = action;
    }

    @Override
    protected void init() {
        int left = width / 2 - 154;
        field("Name", left, 24, 308, action.label, 40, v -> action.label = v);
        field("Befehl, z. B. vanish oder say:Hallo {player}", left, 48, 308, action.command, 200, v -> action.command = v);
        String key = action.key > 0 ? ModHelfer.keyName(action.key) : "keine";
        button(capturing ? "> Taste drücken (Esc: Abbruch, Entf: löschen) <" : "Hotkey: " + key + "  (hier klicken)",
                left, 72, 308, () -> { capturing = true; info = ""; rebuildWidgets(); });
        button("Hotkey zweimal drücken: " + (action.askTwice ? "an" : "aus"), left, 96, 308,
                () -> { action.askTwice = !action.askTwice; rebuildWidgets(); });
        button("Nach oben", left, 120, 100, () -> move(-1));
        button("Nach unten", left + 104, 120, 100, () -> move(1));
        button("Löschen", left + 208, 120, 100, () -> { config().quickActions.remove(action); onClose(); });
        button("Text aus meinen Texten wählen", left, 186, 308,
                () -> minecraft.setScreen(new TextPickScreen(this, text -> action.command = "say:" + text)));
        button("Fertig", width / 2 - 75, height - 28, 150, this::onClose);
    }

    private void move(int step) {
        List<Config.Quick> list = config().quickActions;
        int from = list.indexOf(action);
        int to = from + step;
        if (from >= 0 && to >= 0 && to < list.size()) {
            Collections.swap(list, from, to);
            info = "Position " + (to + 1) + " von " + list.size();
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!capturing) return super.keyPressed(event);
        int key = event.key();
        capturing = false;
        if (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) {
            action.key = 0;
        } else if (!event.isEscape() && key > 0) {
            assign(key);
        }
        ModHelfer.STORAGE.saveConfig();
        rebuildWidgets();
        return true;
    }

    private void assign(int key) {
        for (Config.Quick other : config().quickActions) {
            if (other != action && other.key == key) {
                other.key = 0;
                info = "Taste von \"" + other.label + "\" entfernt. ";
            }
        }
        action.key = key;
        String pressed = ModHelfer.keyId(key);
        List<String> used = new ArrayList<>();
        for (KeyMapping mapping : minecraft.options.keyMappings) {
            if (mapping.saveString().equals(pressed)) used.add(Component.translatable(mapping.getName()).getString());
        }
        if (!used.isEmpty()) info += "Achtung, auch belegt mit: " + String.join(", ", used);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        int left = width / 2 - 154;
        line(graphics, info, left, 148, 308, config().style.nameColor);
        line(graphics, "{player} = Spieler, den du anschaust.", left, 162, 308, config().style.textColor);
        line(graphics, "Schaust du keinen an, kommt die Spielerliste.", left, 172, 308, config().style.textColor);
    }
}
