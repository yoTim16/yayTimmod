package de.modhelfer;

import net.minecraft.client.gui.screens.Screen;

import java.util.List;
import java.util.function.Consumer;

/** Einen der eigenen Texte auswaehlen. */
public class TextPickScreen extends BaseScreen {
    private final Consumer<String> onPick;
    private int scroll;

    public TextPickScreen(Screen parent, Consumer<String> onPick) {
        super("Text auswählen", parent);
        this.onPick = onPick;
    }

    @Override
    protected void init() {
        List<String> texts = config().texts;
        int rows = Math.max(1, (height - 58) / 22);
        scroll = Layout.clamp(scroll, 0, Math.max(0, texts.size() - rows));
        for (int i = scroll; i < Math.min(texts.size(), scroll + rows); i++) {
            String text = texts.get(i);
            button(text, width / 2 - 154, 24 + (i - scroll) * 22, 308, () -> {
                onPick.accept(text);
                onClose();
            });
        }
        button("Neuer Text", width / 2 - 154, height - 28, 150,
                () -> minecraft.setScreen(new ListEditScreen("Meine Texte", this, () -> config().texts, false)));
        button("Zurück", width / 2 + 4, height - 28, 150, this::onClose);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        rebuildWidgets();
        return true;
    }
}
