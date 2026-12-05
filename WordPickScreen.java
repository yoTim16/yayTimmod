package de.modhelfer;

import net.minecraft.client.gui.screens.Screen;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Woerter aus der Filterliste ankreuzen und daraus Regeln machen. */
public class WordPickScreen extends BaseScreen {
    private final Set<String> picked = new LinkedHashSet<>();
    private int scroll;

    public WordPickScreen(Screen parent) {
        super("Wörter auswählen", parent);
    }

    @Override
    protected void init() {
        List<String> words = config().badWords;
        int rows = Math.max(1, (height - 58) / 22);
        int total = (words.size() + 1) / 2;
        scroll = Layout.clamp(scroll, 0, Math.max(0, total - rows));
        for (int i = scroll * 2; i < Math.min(words.size(), (scroll + rows) * 2); i++) {
            String word = words.get(i);
            int n = i - scroll * 2;
            button((picked.contains(word) ? "[x] " : "[  ] ") + word, width / 2 - 154 + (n % 2) * 158, 24 + (n / 2) * 22, 150, () -> {
                if (!picked.remove(word)) picked.add(word);
                rebuildWidgets();
            });
        }
        button("Regel erstellen (" + picked.size() + ")", width / 2 - 154, height - 28, 150, this::create).active = !picked.isEmpty();
        button("Zurück", width / 2 + 4, height - 28, 150, this::onClose);
    }

    /** Normale Woerter kommen zusammen in eine Regel, jede eigene Regex bekommt ihre eigene. */
    private void create() {
        List<String> plain = new ArrayList<>();
        Config.AutoRule last = null;
        for (String word : picked) {
            if (word.startsWith(Filter.REGEX_PREFIX)) {
                last = new Config.AutoRule();
                last.regex = true;
                last.pattern = word.substring(Filter.REGEX_PREFIX.length()).trim();
                config().autoRules.add(last);
            } else {
                plain.add(word);
            }
        }
        if (!plain.isEmpty()) {
            last = new Config.AutoRule();
            last.pattern = String.join(", ", plain);
            config().autoRules.add(last);
        }
        if (last != null) minecraft.setScreen(new AutoRuleEditScreen(parent, last));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        rebuildWidgets();
        return true;
    }
}
