package de.modhelfer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;

/** Straf-Menue mit Reitern: Strafe, Notizen, Chatverlauf. */
public class PunishScreen extends BaseScreen {
    private final String player;
    private int tab;
    private int type;
    private int duration;
    private int reason;
    private int typePage;
    private int durationPage;
    private int reasonPage;
    private int scroll;
    private String custom = "";
    private String note = "";
    private boolean confirm;
    private int previewY;
    private ModHelfer.Flagged evidence;

    public PunishScreen(String player, Screen parent) {
        super("Spieler: " + player, parent);
        this.player = player;
    }

    /** Aus dem Filter-Chat: Grund ist vorausgewaehlt, die Nachricht steht dabei. */
    public PunishScreen(ModHelfer.Flagged message, Screen parent) {
        this(message.player(), parent);
        this.evidence = message;
        String wanted = message.reasons().contains("Werbung") ? "Werbung"
                : message.reasons().contains("Wort") || message.reasons().contains("Regex") ? "Beleidigung" : "Spam";
        for (int i = 0; i < config().reasons.size(); i++) {
            if (config().reasons.get(i).equalsIgnoreCase(wanted)) {
                reason = i;
                reasonPage = config().reasons.size() > 8 ? i / 7 : 0;
            }
        }
    }

    private static <T> T pick(List<T> list, int index) {
        return list.get(Math.floorMod(index, list.size()));
    }

    private boolean complete() {
        return !config().punishments.isEmpty() && !config().durations.isEmpty() && !config().reasons.isEmpty();
    }

    private String command() {
        Config.Punishment p = pick(config().punishments, type);
        String why = custom.isBlank() ? pick(config().reasons, reason) : custom.trim();
        return p.command.replace("{player}", player)
                .replace("{duration}", p.timed ? pick(config().durations, duration) : "")
                .replace("{reason}", why)
                .replaceAll(" +", " ").trim();
    }

    @Override
    protected void init() {
        int left = width / 2 - 154;
        String[] tabs = {"Strafe", "Notizen (" + ModHelfer.STORAGE.notes(player).size() + ")", "Chat"};
        for (int i = 0; i < tabs.length; i++) {
            int index = i;
            button(tabs[i], left + i * 104, 20, 100, () -> {
                tab = index;
                scroll = 0;
                confirm = false;
                rebuildWidgets();
            }).active = tab != i;
        }
        if (tab == 0) punishTab(left);
        if (tab == 1) {
            field("Neue Notiz", left, 44, 230, note, 200, v -> note = v);
            button("Speichern", left + 234, 44, 74, () -> {
                if (note.isBlank()) return;
                ModHelfer.STORAGE.addNote(player, note.trim());
                note = "";
                scroll = 0;
                rebuildWidgets();
            });
        }
        button("Schnellbefehle", left, height - 24, 152, () -> minecraft.setScreen(new QuickScreen(player, this)));
        button("Zurück", left + 156, height - 24, 152, this::onClose);
    }

    private void punishTab(int left) {
        Config c = config();
        if (!complete()) {
            button("Strafen, Dauern oder Gründe fehlen (K)", left, 60, 308, this::onClose);
            return;
        }
        int y = 44;
        y = choices(left, y, c.punishments.size(), 5, 1, typePage, i -> c.punishments.get(i).label,
                Math.floorMod(type, c.punishments.size()), i -> type = i, i -> typePage = i);
        if (pick(c.punishments, type).timed) {
            y = choices(left, y, c.durations.size(), 6, 1, durationPage, c.durations::get,
                    Math.floorMod(duration, c.durations.size()), i -> duration = i, i -> durationPage = i);
        } else {
            y += 22;
        }
        y = choices(left, y, c.reasons.size(), 4, 2, reasonPage, c.reasons::get,
                custom.isBlank() ? Math.floorMod(reason, c.reasons.size()) : -1,
                i -> { reason = i; custom = ""; }, i -> reasonPage = i);
        field("Eigener Grund (optional)", left, y, 308, custom, 100, v -> { custom = v; confirm = false; });
        previewY = y + 23;
        button(confirm ? "§cWirklich senden? Nochmal klicken" : "Strafe ausführen", left, y + 33, 308, () -> {
            if (!confirm) {
                confirm = true;
                rebuildWidgets();
                return;
            }
            String command = command();
            minecraft.setScreen(null);
            ModHelfer.send(command);
            ModHelfer.STORAGE.addNote(player, "Befehl gesendet: /" + command);
            if (evidence != null) {
                ModHelfer.STORAGE.addNote(player, "Wegen Nachricht: " + evidence.message());
                ModHelfer.FLAGGED.remove(evidence);
            }
        });
    }

    /** Eine Auswahl als Knopfreihen; bei zu vielen Eintraegen blaettert der letzte Knopf weiter. */
    private int choices(int left, int y, int count, int columns, int rows, int page, IntFunction<String> label,
                        int selected, IntConsumer select, IntConsumer setPage) {
        int slots = columns * rows;
        boolean paged = count > slots;
        int perPage = paged ? slots - 1 : slots;
        int pages = Math.max(1, (count + perPage - 1) / perPage);
        int current = Math.floorMod(page, pages);
        int w = (308 - (columns - 1) * 3) / columns;
        for (int i = current * perPage; i < Math.min(count, (current + 1) * perPage); i++) {
            int index = i;
            int n = i - current * perPage;
            String text = index == selected ? "§a> " + label.apply(index) : label.apply(index);
            button(text, left + (n % columns) * (w + 3), y + (n / columns) * 22, w, () -> {
                select.accept(index);
                confirm = false;
                rebuildWidgets();
            });
        }
        if (paged) {
            button("mehr " + (current + 1) + "/" + pages, left + (columns - 1) * (w + 3), y + (rows - 1) * 22, w, () -> {
                setPage.accept(current + 1);
                rebuildWidgets();
            });
        }
        return y + rows * 22;
    }

    private List<String> lines() {
        List<String> source = tab == 1 ? ModHelfer.STORAGE.notes(player) : ModHelfer.recent(player);
        return source.reversed();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (tab == 0) return false;
        scroll = Layout.clamp(scroll - (int) Math.signum(vertical), 0, Math.max(0, lines().size() - 1));
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        int left = width / 2 - 154;
        if (tab == 0) {
            if (complete()) line(graphics, "/" + command(), left, previewY, 308, config().style.nameColor);
            if (evidence != null) {
                line(graphics, "Nachricht: " + evidence.message(), left, previewY + 34, 308, config().style.textColor);
            }
            return;
        }
        List<String> lines = lines();
        int y = tab == 1 ? 70 : 46;
        if (lines.isEmpty()) {
            line(graphics, tab == 1 ? "Noch keine Notizen." : "Noch keine Nachrichten seit Spielstart.", left, y, 308, config().style.textColor);
        }
        for (int i = scroll; i < lines.size() && y < height - 34; i++, y += 11) {
            line(graphics, lines.get(i), left, y, 308, config().style.textColor);
        }
    }
}
