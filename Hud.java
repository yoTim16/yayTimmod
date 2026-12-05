package de.modhelfer;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** Zeichnet die verschiebbaren Anzeigen. */
final class Hud {
    private Hud() {}

    static int filterHeight(Config c, int entries) {
        return 16 + Math.max(1, Math.min(Layout.clamp(c.filterPanel.lines, 1, 10), entries)) * 20;
    }

    static List<String> quickRows(Config c, boolean sample) {
        List<String> rows = new ArrayList<>();
        for (Config.Quick q : c.quickActions) {
            if (q.key > 0) rows.add("[" + ModHelfer.keyName(q.key) + "] " + q.label);
        }
        if (rows.isEmpty() && sample) rows.add("[R] Beispiel");
        return rows;
    }

    static Layout.Box filterBox(Config c, int entries, int screenWidth, int screenHeight) {
        return Layout.box(c.filterPanel, filterHeight(c, entries), screenWidth, screenHeight);
    }

    static Layout.Box quickBox(Config c, int rows, int screenWidth, int screenHeight) {
        return Layout.box(c.quickPanel, 18 + rows * 10, screenWidth, screenHeight);
    }

    static void background(GuiGraphics g, Config.Style s, int x1, int y1, int x2, int y2) {
        g.fill(x1, y1, x2, y2, Layout.color(s.background, s.opacity));
        if (!s.border) return;
        int color = Layout.color(s.borderColor);
        g.fill(x1, y1, x2, y1 + 1, color);
        g.fill(x1, y2 - 1, x2, y2, color);
        g.fill(x1, y1, x1 + 1, y2, color);
        g.fill(x2 - 1, y1, x2, y2, color);
    }

    static void text(GuiGraphics g, Font font, Config.Style s, String text, int x, int y, int width, String color) {
        g.drawString(font, font.plainSubstrByWidth(text, width), x, y, Layout.color(color), s.shadow);
    }

    static void drawFilter(GuiGraphics g, Font font, Config c, List<ModHelfer.Flagged> entries, Layout.Box box) {
        Config.Style s = c.style;
        int width = Layout.clamp(c.filterPanel.width, 80, 400);
        int count = Math.min(Layout.clamp(c.filterPanel.lines, 1, 10), entries.size());
        g.pose().pushMatrix();
        g.pose().translate((float) box.x(), (float) box.y());
        g.pose().scale(box.scale(), box.scale());
        background(g, s, 0, 0, width, filterHeight(c, entries.size()));
        text(g, font, s, "Filter-Chat (Chat öffnen + Klick)", 4, 4, width - 8, s.titleColor);
        for (int i = 0; i < count; i++) {
            ModHelfer.Flagged f = entries.get(i);
            int y = 16 + i * 20;
            text(g, font, s, f.time() + " " + f.player() + " (" + f.reasons() + ")", 4, y, width - 8, s.nameColor);
            text(g, font, s, f.message(), 4, y + 9, width - 8, s.textColor);
        }
        g.pose().popMatrix();
    }

    static void drawQuick(GuiGraphics g, Font font, Config c, List<String> rows, Layout.Box box) {
        Config.Style s = c.style;
        int width = Layout.clamp(c.quickPanel.width, 80, 400);
        g.pose().pushMatrix();
        g.pose().translate((float) box.x(), (float) box.y());
        g.pose().scale(box.scale(), box.scale());
        background(g, s, 0, 0, width, 18 + rows.size() * 10);
        text(g, font, s, "Schnellaktionen", 4, 4, width - 8, s.titleColor);
        for (int i = 0; i < rows.size(); i++) text(g, font, s, rows.get(i), 4, 15 + i * 10, width - 8, s.textColor);
        g.pose().popMatrix();
    }
}
