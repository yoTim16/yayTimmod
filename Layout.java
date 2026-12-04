package de.modhelfer;

/** Positionen und Farben. Reines Java. */
final class Layout {
    private Layout() {}

    record Box(int x, int y, int w, int h, float scale) {
        boolean contains(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
        /** die Ecke unten rechts zum Vergroessern */
        boolean onHandle(double mx, double my) { return contains(mx, my) && mx >= x + w - 8 && my >= y + h - 8; }
    }

    static double clamp(double value, double min, double max) {
        return Double.isNaN(value) ? min : Math.max(min, Math.min(max, value));
    }

    static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    static int position(double fraction, int screen, int size) {
        return (int) Math.round(clamp(fraction, 0.0, 1.0) * Math.max(0, screen - size));
    }

    static double fraction(double position, int screen, int size) {
        int free = screen - size;
        return free <= 0 ? 0 : clamp(position / free, 0.0, 1.0);
    }

    static Box box(Config.Panel panel, int height, int screenWidth, int screenHeight) {
        float scale = (float) clamp(panel.scale, 0.5, 2.0);
        int w = Math.round(clamp(panel.width, 80, 400) * scale);
        int h = Math.round(height * scale);
        return new Box(position(panel.x, screenWidth, w), position(panel.y, screenHeight, h), w, h, scale);
    }

    static boolean validColor(String hex) {
        return hex != null && hex.matches("#[0-9a-fA-F]{6}");
    }

    /** ARGB-Farbe aus #RRGGBB und Deckkraft in Prozent. */
    static int color(String hex, int percent) {
        int rgb = validColor(hex) ? Integer.parseInt(hex.substring(1), 16) : 0xFFFFFF;
        return (clamp(percent, 0, 100) * 255 / 100) << 24 | rgb;
    }

    static int color(String hex) {
        return color(hex, 100);
    }
}
