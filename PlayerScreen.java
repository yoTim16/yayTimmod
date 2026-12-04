package de.modhelfer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;
import java.util.function.Consumer;

/** Spieler auswaehlen. */
public class PlayerScreen extends BaseScreen {
    private final String preselected;
    private final Consumer<String> onPick;
    private int page;

    /** Zum Bestrafen. */
    public PlayerScreen(String preselected, Screen parent) {
        super("Spieler auswählen", parent);
        this.preselected = preselected;
        this.onPick = name -> Minecraft.getInstance().setScreen(new PunishScreen(name, this));
    }

    public PlayerScreen(String preselected, Screen parent, Consumer<String> onPick) {
        super("Spieler auswählen", parent);
        this.preselected = preselected;
        this.onPick = onPick;
    }

    @Override
    protected void init() {
        if (preselected != null && page == 0) {
            button("Angeschaut: " + preselected, width / 2 - 100, 24, 200, () -> onPick.accept(preselected));
        }
        List<String> names = ModHelfer.onlineNames();
        int rows = Math.max(1, (height - 90) / 22);
        int perPage = rows * 3;
        int pages = Math.max(1, (names.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);
        for (int i = page * perPage; i < Math.min(names.size(), (page + 1) * perPage); i++) {
            int n = i - page * perPage;
            String name = names.get(i);
            button(name, width / 2 - 154 + (n % 3) * 104, 50 + (n / 3) * 22, 100, () -> onPick.accept(name));
        }
        button("<", width / 2 - 154, height - 28, 40, () -> { page = Math.max(0, page - 1); rebuildWidgets(); });
        button(">", width / 2 + 114, height - 28, 40, () -> { page = Math.min(pages - 1, page + 1); rebuildWidgets(); });
        button("Zurück", width / 2 - 60, height - 28, 120, this::onClose);
    }
}
