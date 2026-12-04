package de.modhelfer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;
import java.util.function.Consumer;

/** Farben der Anzeigen und Menues. */
public class StyleScreen extends BaseScreen {
    public StyleScreen(Screen parent) {
        super("Style und Farben", parent);
    }

    @Override
    protected void init() {
        Config.Style s = config().style;
        int left = width / 2 - 154;
        int right = left + 158;
        button("Vorlage: " + s.name + "  (klicken zum Wechseln)", left, 24, 308, () -> {
            List<Config.Style> presets = Config.Style.presets();
            int current = 0;
            for (int i = 0; i < presets.size(); i++) {
                if (presets.get(i).name.equals(s.name)) current = i;
            }
            config().style = presets.get((current + 1) % presets.size());
            rebuildWidgets();
        });
        color(left, 48, s.background, v -> s.background = v);
        button("Deckkraft: " + s.opacity + "%", right, 48, 150,
                () -> { s.opacity = s.opacity >= 100 ? 0 : Math.min(100, s.opacity + 10); rebuildWidgets(); });
        color(left, 72, s.borderColor, v -> s.borderColor = v);
        button("Rahmen: " + (s.border ? "an" : "aus"), right, 72, 150, () -> { s.border = !s.border; rebuildWidgets(); });
        color(left, 96, s.titleColor, v -> s.titleColor = v);
        color(right, 96, s.nameColor, v -> s.nameColor = v);
        color(left, 120, s.textColor, v -> s.textColor = v);
        button("Textschatten: " + (s.shadow ? "an" : "aus"), right, 120, 150, () -> { s.shadow = !s.shadow; rebuildWidgets(); });
        button("Fertig", width / 2 - 75, height - 28, 150, this::onClose);
    }

    private void color(int x, int y, String value, Consumer<String> apply) {
        field("#RRGGBB", x + 82, y, 68, value, 7, v -> {
            if (Layout.validColor(v)) apply.accept(v);
        });
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        Config.Style s = config().style;
        int left = width / 2 - 154;
        int right = left + 158;
        line(graphics, "Hintergrund", left, 54, 80, s.textColor);
        line(graphics, "Rahmenfarbe", left, 78, 80, s.textColor);
        line(graphics, "Titel", left, 102, 80, s.textColor);
        line(graphics, "Namen", right, 102, 80, s.textColor);
        line(graphics, "Text", left, 126, 80, s.textColor);
        int x = width / 2 - 110;
        Hud.background(graphics, s, x, 148, x + 220, 188);
        line(graphics, "Vorschau", x + 4, 152, 212, s.titleColor);
        line(graphics, "12:00 Spieler (Spam)", x + 4, 164, 212, s.nameColor);
        line(graphics, "so sieht der Text aus", x + 4, 175, 212, s.textColor);
    }
}
