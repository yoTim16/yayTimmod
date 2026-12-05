package de.modhelfer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;
import java.util.function.Supplier;

/** Eine Liste von Texten bearbeiten (Woerter, Gruende, Dauern, Domains). */
public class ListEditScreen extends BaseScreen {
    private final Supplier<List<String>> source;
    private final boolean words;
    private String input = "";
    private String error = "";
    private int scroll;

    public ListEditScreen(String title, Screen parent, Supplier<List<String>> source, boolean words) {
        super(title, parent);
        this.source = source;
        this.words = words;
    }

    @Override
    protected void init() {
        int left = width / 2 - 154;
        List<String> list = source.get();
        field(words ? "Wort, *wortteil* oder regex:..." : "Neuer Eintrag", left, 24, 230, input, 200, v -> input = v);
        button("Hinzufügen", left + 234, 24, 74, () -> {
            String value = input.trim();
            if (value.isEmpty()) return;
            if (words && Filter.pattern(value) == null) {
                error = "Ungültiger Eintrag oder fehlerhafte Regex.";
            } else {
                if (!list.contains(value)) list.add(0, value);
                input = "";
                error = "";
                scroll = 0;
                ModHelfer.STORAGE.saveConfig();
            }
            rebuildWidgets();
        });
        int rows = Math.max(1, (height - 92) / 22);
        scroll = Layout.clamp(scroll, 0, Math.max(0, list.size() - rows));
        for (int i = scroll; i < Math.min(list.size(), scroll + rows); i++) {
            int index = i;
            button("X  " + list.get(i), left, 60 + (i - scroll) * 22, 308, () -> {
                list.remove(index);
                ModHelfer.STORAGE.saveConfig();
                rebuildWidgets();
            });
        }
        if (words) {
            button("Auto-Strafen...", left, height - 28, 150, () -> minecraft.setScreen(new AutoRulesScreen(this)));
            button("Zurück", left + 158, height - 28, 150, this::onClose);
        } else {
            button("Zurück", width / 2 - 75, height - 28, 150, this::onClose);
        }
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
        String text = error.isEmpty() ? "Klick auf einen Eintrag löscht ihn." : error;
        line(graphics, text, width / 2 - 154, 49, 308, config().style.textColor);
    }
}
