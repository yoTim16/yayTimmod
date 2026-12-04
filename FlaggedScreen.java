package de.modhelfer;

import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** Der separate Chat mit allen auffaelligen Nachrichten. */
public class FlaggedScreen extends BaseScreen {
    private final List<ModHelfer.Flagged> shown = new ArrayList<>();
    private int offset;

    public FlaggedScreen() {
        super("Filter-Chat");
    }

    @Override
    protected void init() {
        shown.clear();
        int rows = Math.max(1, (height - 58) / 24);
        offset = Math.max(0, Math.min(offset, ModHelfer.FLAGGED.size() - rows));
        for (int i = offset; i < Math.min(ModHelfer.FLAGGED.size(), offset + rows); i++) {
            ModHelfer.Flagged f = ModHelfer.FLAGGED.get(i);
            shown.add(f);
            button("Aktion", width - 64, 26 + (i - offset) * 24, 56, () -> minecraft.setScreen(new PunishScreen(f.player())));
        }
        button("Leeren", width / 2 - 154, height - 28, 150, () -> { ModHelfer.FLAGGED.clear(); rebuildWidgets(); });
        button("Schließen", width / 2 + 4, height - 28, 150, this::onClose);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        offset -= (int) Math.signum(vertical);
        rebuildWidgets();
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        if (shown.isEmpty()) graphics.drawCenteredString(font, "Noch nichts Auffälliges.", width / 2, 40, 0xFFAAAAAA);
        for (int i = 0; i < shown.size(); i++) {
            ModHelfer.Flagged f = shown.get(i);
            int y = 26 + i * 24;
            graphics.drawString(font, font.plainSubstrByWidth(f.time() + " " + f.player() + " (" + f.reasons() + ")", width - 80), 8, y, 0xFFFFAA00);
            graphics.drawString(font, font.plainSubstrByWidth(f.message(), width - 80), 8, y + 10, 0xFFFFFFFF);
        }
    }
}
