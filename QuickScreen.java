package de.modhelfer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.List;

/** Schnellbefehle als Fenster: an der Titelleiste verschieben, mit - und + die Groesse aendern. */
public class QuickScreen extends BaseScreen {
    private final String player;
    private int left;
    private int top;
    private int windowWidth;
    private int windowHeight;
    private int scroll;
    private boolean dragging;
    private double grabX;
    private double grabY;

    public QuickScreen(String player, Screen parent) {
        super(player == null ? "Schnellbefehle" : "Schnellbefehle: " + player, parent);
        this.player = player;
    }

    @Override
    protected void init() {
        Config.Window w = config().quickWindow;
        List<Config.Quick> actions = config().quickActions;
        int columns = Layout.clamp(w.columns, 1, 4);
        int buttonWidth = Math.min(Layout.clamp(w.buttonWidth, 60, 200), (width - 8 - (columns - 1) * 4) / columns);
        int rows = (actions.size() + columns - 1) / columns;
        int visible = Math.max(1, Math.min(rows, (height - 60) / 22));
        scroll = Layout.clamp(scroll, 0, Math.max(0, rows - visible));
        int gridWidth = columns * buttonWidth + (columns - 1) * 4;
        windowWidth = Math.max(gridWidth + 8, 212);
        windowHeight = 18 + visible * 22 + 26;
        left = Layout.position(w.x, width, windowWidth);
        top = Layout.position(w.y, height, windowHeight);

        int gridLeft = left + (windowWidth - gridWidth) / 2;
        for (int i = scroll * columns; i < Math.min(actions.size(), (scroll + visible) * columns); i++) {
            Config.Quick q = actions.get(i);
            int n = i - scroll * columns;
            String label = q.key > 0 ? q.label + " [" + ModHelfer.keyName(q.key) + "]" : q.label;
            var b = button(label, gridLeft + (n % columns) * (buttonWidth + 4), top + 18 + (n / columns) * 22, buttonWidth, () -> {
                minecraft.setScreen(null);
                ModHelfer.send(q.resolve(player));
            });
            b.active = player != null || !q.needsPlayer();
        }

        int y = top + windowHeight - 23;
        int x = left + (windowWidth - 204) / 2;
        button("-", x, y, 20, () -> { w.buttonWidth = Layout.clamp(w.buttonWidth - 20, 60, 200); rebuildWidgets(); });
        button("+", x + 22, y, 20, () -> { w.buttonWidth = Layout.clamp(w.buttonWidth + 20, 60, 200); rebuildWidgets(); });
        button("Spalten", x + 44, y, 52, () -> { w.columns = columns % 4 + 1; rebuildWidgets(); });
        button("Spieler", x + 98, y, 52, () -> minecraft.setScreen(
                new PlayerScreen(player, this, name -> minecraft.setScreen(new QuickScreen(name, parent)))));
        button("Ändern", x + 152, y, 52, () -> minecraft.setScreen(new QuickEditScreen(this)));
    }

    @Override
    protected boolean showTitle() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        Hud.background(graphics, config().style, left, top, left + windowWidth, top + windowHeight);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        line(graphics, title.getString(), left + 6, top + 5, windowWidth - 12, config().style.titleColor);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        boolean onTitle = event.x() >= left && event.x() < left + windowWidth && event.y() >= top && event.y() < top + 18;
        if (event.button() != 0 || !onTitle) return false;
        dragging = true;
        grabX = event.x() - left;
        grabY = event.y() - top;
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (!dragging) return super.mouseDragged(event, deltaX, deltaY);
        config().quickWindow.x = Layout.fraction(event.x() - grabX, width, windowWidth);
        config().quickWindow.y = Layout.fraction(event.y() - grabY, height, windowHeight);
        rebuildWidgets();
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (!dragging) return super.mouseReleased(event);
        dragging = false;
        ModHelfer.STORAGE.saveConfig();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        rebuildWidgets();
        return true;
    }
}
