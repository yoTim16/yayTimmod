package de.modhelfer;

import java.util.List;

/** Spieler auswaehlen. */
public class PlayerScreen extends BaseScreen {
    private final String preselected;
    private int page;

    public PlayerScreen(String preselected) {
        super("Spieler auswählen");
        this.preselected = preselected;
    }

    @Override
    protected void init() {
        if (preselected != null && page == 0) {
            button("Angeschaut: " + preselected, width / 2 - 100, 24, 200,
                    () -> minecraft.setScreen(new PunishScreen(preselected)));
        }
        List<String> names = ModHelfer.onlineNames();
        int rows = Math.max(1, (height - 90) / 22);
        int perPage = rows * 3;
        int pages = Math.max(1, (names.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);
        for (int i = page * perPage; i < Math.min(names.size(), (page + 1) * perPage); i++) {
            int n = i - page * perPage;
            String name = names.get(i);
            button(name, width / 2 - 154 + (n % 3) * 104, 50 + (n / 3) * 22, 100,
                    () -> minecraft.setScreen(new PunishScreen(name)));
        }
        button("<", width / 2 - 154, height - 28, 40, () -> { page = Math.max(0, page - 1); rebuildWidgets(); });
        button(">", width / 2 + 114, height - 28, 40, () -> { page = Math.min(pages - 1, page + 1); rebuildWidgets(); });
        button("Schließen", width / 2 - 60, height - 28, 120, this::onClose);
    }
}
