package de.modhelfer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.ArrayList;
import java.util.List;

/** Der separate Chat mit allen auffaelligen Nachrichten. */
public class FlaggedScreen extends BaseScreen {
    private final List<ModHelfer.Flagged> shown = new ArrayList<>();
    private int offset;

    public FlaggedScreen(Screen parent) {
        super("Filter-Chat", parent);
    }

    @Override
    protected int panelHalfWidth() {
        return width / 2;
    }

    @Override
    protected void init() {
        shown.clear();
        int rows = Math.max(1, (height - 58) / 24);
        offset = Math.max(0, Math.min(offset, ModHelfer.FLAGGED.size() - rows));
        for (int i = offset; i < Math.min(ModHelfer.FLAGGED.size(), offset + rows); i++) {
            ModHelfer.Flagged f = ModHelfer.FLAGGED.get(i);
            shown.add(f);
            button("Aktion", width - 66, 26 + (i - offset) * 24, 56, () -> minecraft.setScreen(new PunishScreen(f, this)));
        }
        button("Leeren", width / 2 - 154, height - 28, 150, () -> { ModHelfer.FLAGGED.clear(); rebuildWidgets(); });
        button("Zurück", width / 2 + 4, height - 28, 150, this::onClose);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        double y = event.y() - 26;
        int row = (int) Math.floor(y / 24);
        if (event.button() != 0 || y < 0 || row >= shown.size()) return false;
        minecraft.setScreen(new PunishScreen(shown.get(row), this));
        return true;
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
        if (shown.isEmpty()) {
            graphics.drawCenteredString(font, "Noch nichts Auffälliges.", width / 2, 40, Layout.color(config().style.textColor));
        }
        for (int i = 0; i < shown.size(); i++) {
            ModHelfer.Flagged f = shown.get(i);
            int y = 26 + i * 24;
            line(graphics, f.time() + " " + f.player() + " (" + f.reasons() + ")", 10, y, width - 84, config().style.nameColor);
            line(graphics, f.message(), 10, y + 10, width - 84, config().style.textColor);
        }
    }
}
