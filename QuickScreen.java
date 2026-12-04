package de.modhelfer;

/** Schnellbefehle und Textbausteine. */
public class QuickScreen extends BaseScreen {
    private final String player;

    public QuickScreen(String player) {
        super(player == null ? "Schnellbefehle" : "Schnellbefehle für " + player);
        this.player = player;
    }

    @Override
    protected void init() {
        int i = 0;
        for (Config.Quick q : ModHelfer.STORAGE.config.quickActions) {
            int y = 28 + (i / 2) * 22;
            if (y > height - 52) break;
            var b = button(q.label, width / 2 - 154 + (i % 2) * 158, y, 150, () -> {
                onClose();
                ModHelfer.send(player == null ? q.command : q.command.replace("{player}", player));
            });
            b.active = player != null || !q.command.contains("{player}");
            i++;
        }
        button("Spieler wählen", width / 2 - 154, height - 28, 150, () -> minecraft.setScreen(new PlayerScreen(player)));
        button("Schließen", width / 2 + 4, height - 28, 150, this::onClose);
    }
}
