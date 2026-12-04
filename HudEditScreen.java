package de.modhelfer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.List;

/** Anzeigen mit der Maus verschieben und vergroessern. */
public class HudEditScreen extends BaseScreen {
    private static final List<ModHelfer.Flagged> SAMPLE = List.of(
            new ModHelfer.Flagged("12:00", "Beispiel", "so sieht eine markierte Nachricht aus", "Spam"),
            new ModHelfer.Flagged("12:01", "Spieler2", "komm auf meinen server", "Werbung"),
            new ModHelfer.Flagged("12:02", "Spieler3", "HALLO HALLO HALLO", "Caps"));
    private boolean quickSelected;
    private boolean moving;
    private boolean resizing;
    private double grabX;
    private double grabY;

    public HudEditScreen(Screen parent) {
        super("Ziehen: verschieben. Ecke oder Mausrad: Größe", parent);
    }

    private Config.Panel selected() {
        return quickSelected ? config().quickPanel : config().filterPanel;
    }

    private List<ModHelfer.Flagged> entries() {
        return ModHelfer.FLAGGED.isEmpty() ? SAMPLE : ModHelfer.FLAGGED;
    }

    private Layout.Box box(boolean quick) {
        return quick ? Hud.quickBox(config(), Hud.quickRows(config(), true).size(), width, height)
                : Hud.filterBox(config(), entries().size(), width, height);
    }

    @Override
    protected void init() {
        int left = width / 2 - 154;
        boolean visible = quickSelected ? config().quickHud : config().hud;
        button("Gewählt: " + (quickSelected ? "Schnellaktionen" : "Filter-Chat"), left, height - 72, 150,
                () -> { quickSelected = !quickSelected; rebuildWidgets(); });
        button("Sichtbar: " + (visible ? "ja" : "nein"), left + 158, height - 72, 150, () -> {
            if (quickSelected) config().quickHud = !config().quickHud;
            else config().hud = !config().hud;
            rebuildWidgets();
        });
        small(0, "Größe -", () -> rescale(selected().scale - 0.1));
        small(1, "Größe +", () -> rescale(selected().scale + 0.1));
        small(2, "Breite -", () -> selected().width = Layout.clamp(selected().width - 20, 80, 400));
        small(3, "Breite +", () -> selected().width = Layout.clamp(selected().width + 20, 80, 400));
        small(4, "Zeilen -", () -> selected().lines = Layout.clamp(selected().lines - 1, 1, 10)).active = !quickSelected;
        small(5, "Zeilen +", () -> selected().lines = Layout.clamp(selected().lines + 1, 1, 10)).active = !quickSelected;
        button("Zurücksetzen", left, height - 24, 150, () -> {
            config().filterPanel = new Config().filterPanel;
            config().quickPanel = new Config().quickPanel;
        });
        button("Fertig", left + 158, height - 24, 150, this::onClose);
    }

    private net.minecraft.client.gui.components.Button small(int index, String label, Runnable action) {
        return button(label, width / 2 - 154 + index * 52, height - 48, 48, action);
    }

    /** neue Groesse, die linke obere Ecke bleibt stehen */
    private void rescale(double scale) {
        Layout.Box before = box(quickSelected);
        selected().scale = Layout.clamp(Math.round(scale * 20) / 20.0, 0.5, 2.0);
        place(before.x(), before.y());
    }

    private void place(double x, double y) {
        Layout.Box now = box(quickSelected);
        selected().x = Layout.fraction(x, width, now.w());
        selected().y = Layout.fraction(y, height, now.h());
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x40000000);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        Hud.drawFilter(graphics, font, config(), entries(), box(false));
        Hud.drawQuick(graphics, font, config(), Hud.quickRows(config(), true), box(true));
        Layout.Box b = box(quickSelected);
        graphics.fill(b.x() + b.w() - 6, b.y() + b.h() - 6, b.x() + b.w(), b.y() + b.h(), 0xFFFFFFFF);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        if (event.button() != 0) return false;
        // das gewaehlte Fenster hat Vorrang, falls sich beide ueberlappen
        for (boolean quick : new boolean[] {quickSelected, !quickSelected}) {
            Layout.Box b = box(quick);
            if (!b.contains(event.x(), event.y())) continue;
            quickSelected = quick;
            resizing = b.onHandle(event.x(), event.y());
            moving = !resizing;
            grabX = event.x() - b.x();
            grabY = event.y() - b.y();
            rebuildWidgets();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (moving) {
            place(event.x() - grabX, event.y() - grabY);
            return true;
        }
        if (resizing) {
            rescale((event.x() - box(quickSelected).x()) / Layout.clamp(selected().width, 80, 400));
            return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (!moving && !resizing) return super.mouseReleased(event);
        moving = false;
        resizing = false;
        ModHelfer.STORAGE.saveConfig();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (box(!quickSelected).contains(mouseX, mouseY) && !box(quickSelected).contains(mouseX, mouseY)) {
            quickSelected = !quickSelected;
            rebuildWidgets();
        }
        rescale(selected().scale + Math.signum(vertical) * 0.1);
        return true;
    }
}
