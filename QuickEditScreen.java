package de.modhelfer;

import net.minecraft.client.gui.screens.Screen;

import java.util.List;

/** Liste aller Schnellbefehle zum Bearbeiten. */
public class QuickEditScreen extends BaseScreen {
    private int scroll;

    public QuickEditScreen(Screen parent) {
        super("Schnellbefehle und Hotkeys", parent);
    }

    @Override
    protected void init() {
        List<Config.Quick> actions = config().quickActions;
        int rows = Math.max(1, (height - 58) / 22);
        scroll = Layout.clamp(scroll, 0, Math.max(0, actions.size() - rows));
        for (int i = scroll; i < Math.min(actions.size(), scroll + rows); i++) {
            Config.Quick q = actions.get(i);
            String key = q.key > 0 ? ModHelfer.keyName(q.key) : "-";
            button(q.label + "   [Taste: " + key + "]", width / 2 - 154, 24 + (i - scroll) * 22, 308,
                    () -> minecraft.setScreen(new ActionEditScreen(this, q)));
        }
        button("Neuer Befehl", width / 2 - 154, height - 28, 150, () -> {
            Config.Quick q = new Config.Quick("Neu", "");
            actions.add(q);
            minecraft.setScreen(new ActionEditScreen(this, q));
        });
        button("Zurück", width / 2 + 4, height - 28, 150, this::onClose);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        rebuildWidgets();
        return true;
    }
}
