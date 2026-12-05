package de.modhelfer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.*;
import java.util.function.Consumer;

/** Spieler suchen und auswaehlen. */
public class PlayerScreen extends BaseScreen {
    private final String preselected;
    private final Consumer<String> onPick;
    private final List<Button> slots = new ArrayList<>();
    private List<String> found = List.of();
    private Map<String, Integer> flagged = Map.of();
    private Button previous;
    private Button next;
    private Button manual;
    private String query = "";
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
        int left = width / 2 - 154;
        EditBox search = field("Suchen... (auch Offline-Namen)", left, 22, 308, query, 17, v -> {
            query = v;
            page = 0;
            refresh();
        });
        if (preselected != null) {
            button("Angeschaut: " + preselected, left, 46, 308, () -> onPick.accept(preselected));
        }
        int top = preselected != null ? 70 : 46;
        int rows = Math.max(1, (height - top - 44) / 22);
        slots.clear();
        for (int i = 0; i < rows * 2; i++) {
            int slot = i;
            slots.add(button("", left + (i % 2) * 156, top + (i / 2) * 22, 152, () -> {
                int index = page * slots.size() + slot;
                if (index < found.size()) onPick.accept(found.get(index));
            }));
        }
        manual = button("", left, top, 308, () -> onPick.accept(query.trim()));
        previous = button("<", left, height - 28, 40, () -> { page--; refresh(); });
        next = button(">", left + 268, height - 28, 40, () -> { page++; refresh(); });
        button("Zurück", width / 2 - 60, height - 28, 120, this::onClose);
        refresh();
        setInitialFocus(search);
    }

    private void refresh() {
        Map<String, Integer> counts = new HashMap<>();
        for (ModHelfer.Flagged f : ModHelfer.FLAGGED) counts.merge(f.player(), 1, Integer::sum);
        flagged = counts;
        found = PlayerSearch.search(ModHelfer.onlineNames(), query, counts);
        int pages = Math.max(1, (found.size() + slots.size() - 1) / slots.size());
        page = Layout.clamp(page, 0, pages - 1);
        for (int i = 0; i < slots.size(); i++) {
            int index = page * slots.size() + i;
            Button slot = slots.get(i);
            slot.visible = index < found.size();
            if (!slot.visible) continue;
            String name = found.get(index);
            int hits = flagged.getOrDefault(name, 0);
            int notes = ModHelfer.STORAGE.notes(name).size();
            String label = name + (hits > 0 ? "  §c!" + hits : "") + (notes > 0 ? "  §eN" + notes : "");
            slot.setMessage(Component.literal(label));
        }
        manual.visible = found.isEmpty() && PlayerSearch.validName(query.trim());
        manual.setMessage(Component.literal("Nicht online: " + query.trim() + " trotzdem wählen"));
        previous.active = page > 0;
        next.active = page < pages - 1;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        if (found.isEmpty() && !manual.visible) {
            graphics.drawCenteredString(font, "Kein Spieler gefunden.", width / 2, height / 2, Layout.color(config().style.textColor));
        }
        graphics.drawCenteredString(font, "! = markierte Nachrichten, N = Notizen", width / 2, height - 40,
                Layout.color(config().style.textColor));
    }
}
