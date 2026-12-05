package de.modhelfer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Eine Auto-Regel: Woerter oder Regex, Konsequenz und Modus. */
public class AutoRuleEditScreen extends BaseScreen {
    private final Config.AutoRule rule;
    private String test = "";
    private int preset = -1;

    public AutoRuleEditScreen(Screen parent, Config.AutoRule rule) {
        super("Auto-Regel", parent);
        this.rule = rule;
    }

    @Override
    protected void init() {
        int left = width / 2 - 154;
        int right = left + 158;
        field("Name der Regel", left, 22, 200, rule.name, 30, v -> rule.name = v);
        button("Aktiv: " + (rule.active ? "ja" : "nein"), left + 204, 22, 104, () -> { rule.active = !rule.active; rebuildWidgets(); });
        field(rule.regex ? "Regex" : "Wörter, mit Komma getrennt", left, 44, 230, rule.pattern, 200, v -> rule.pattern = v);
        button(rule.regex ? "Regex" : "Wörter", left + 234, 44, 74, () -> { rule.regex = !rule.regex; rebuildWidgets(); });
        List<Config.Punishment> choices = new ArrayList<>();
        choices.add(new Config.Punishment("Perma-Mute", "mute {player} {reason}", false));
        choices.addAll(config().punishments);
        button("Konsequenz aus Vorlage wählen", left, 66, 308, () -> {
            preset = (preset + 1) % choices.size();
            rule.command = choices.get(preset).command;
            if (rule.name.equals("Neue Regel")) rule.name = choices.get(preset).label;
            rebuildWidgets();
        });
        field("Befehl ohne /", left, 88, 308, rule.command, 200, v -> rule.command = v);
        field("Dauer", left, 110, 80, rule.duration, 20, v -> rule.duration = v);
        field("Grund", left + 84, 110, 224, rule.reason, 100, v -> rule.reason = v);
        button("Modus: " + (rule.automatic ? "automatisch" : "nachfragen"), left, 132, 150,
                () -> { rule.automatic = !rule.automatic; rebuildWidgets(); });
        button("Auch Plugin-Chat: " + (rule.pluginChat ? "ja" : "nein"), right, 132, 150,
                () -> { rule.pluginChat = !rule.pluginChat; rebuildWidgets(); }).active = rule.automatic;
        field("Testnachricht (wird nicht gesendet)", left, 154, 308, test, 200, v -> test = v);
        button("Löschen", left, height - 28, 150, () -> { config().autoRules.remove(rule); onClose(); });
        button("Fertig", right, height - 28, 150, this::onClose);
    }

    private boolean valid() {
        if (rule.regex) return Filter.pattern(Filter.REGEX_PREFIX + rule.pattern) != null;
        return !rule.pattern.replace(",", "").isBlank();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        int left = width / 2 - 154;
        String result = !valid() ? "Muster fehlt oder Regex ist fehlerhaft."
                : AutoMod.matches(rule, test) ? "TREFFER: /" + AutoMod.command(rule, "Spieler")
                : "Kein Treffer. Befehl: /" + AutoMod.command(rule, "Spieler");
        line(graphics, result, left, 178, 308, config().style.nameColor);
        String first = rule.regex ? rule.pattern : rule.pattern.split(",", 2)[0].trim();
        Pattern pattern = Filter.pattern(rule.regex ? Filter.REGEX_PREFIX + first : first);
        if (pattern != null) line(graphics, "Regex: " + pattern.pattern(), left, 189, 308, config().style.textColor);
    }
}
