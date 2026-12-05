package de.modhelfer;

import net.minecraft.client.gui.screens.Screen;

import java.util.List;

/** Regeln: bestimmte Woerter loesen eine Strafe aus. */
public class AutoRulesScreen extends BaseScreen {
    private int scroll;

    public AutoRulesScreen(Screen parent) {
        super("Auto-Strafen", parent);
    }

    @Override
    protected void init() {
        Config c = config();
        int left = width / 2 - 154;
        button("Auto-Strafen: " + (c.autoEnabled ? "AN" : "AUS"), left, 24, 150,
                () -> { c.autoEnabled = !c.autoEnabled; rebuildWidgets(); });
        button("Ausgenommene Spieler", left + 158, 24, 150,
                () -> minecraft.setScreen(new ListEditScreen("Ausgenommene Spieler", this, () -> config().autoExempt, false)));
        button("Neue Regel", left, 48, 150, () -> {
            Config.AutoRule rule = new Config.AutoRule();
            c.autoRules.add(rule);
            minecraft.setScreen(new AutoRuleEditScreen(this, rule));
        });
        button("Wörter auswählen", left + 158, 48, 150, () -> minecraft.setScreen(new WordPickScreen(this)));
        List<Config.AutoRule> rules = c.autoRules;
        int rows = Math.max(1, (height - 104) / 22);
        scroll = Layout.clamp(scroll, 0, Math.max(0, rules.size() - rows));
        for (int i = scroll; i < Math.min(rules.size(), scroll + rows); i++) {
            Config.AutoRule rule = rules.get(i);
            String mode = !rule.active ? "aus" : rule.automatic ? "automatisch" : "nachfragen";
            button(rule.name + "  [" + mode + "]", left, 74 + (i - scroll) * 22, 308,
                    () -> minecraft.setScreen(new AutoRuleEditScreen(this, rule)));
        }
        button("Zurück", width / 2 - 75, height - 28, 150, this::onClose);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        rebuildWidgets();
        return true;
    }
}
