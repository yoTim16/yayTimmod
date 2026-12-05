package de.modhelfer;

import net.minecraft.client.gui.screens.Screen;

/** Hauptmenue (Taste K). */
public class MainScreen extends BaseScreen {
    public MainScreen() {
        super("ModHelfer", null);
    }

    @Override
    protected void init() {
        entry(0, "Straf-Menü", () -> open(new PlayerScreen(null, this)));
        entry(1, "Filter-Chat", () -> open(new FlaggedScreen(this)));
        entry(2, "Schnellbefehle", () -> open(new QuickScreen(null, this)));
        entry(3, "Hotkeys bearbeiten", () -> open(new QuickEditScreen(this)));
        entry(4, "Straf-Befehle", () -> open(new PunishListScreen(this)));
        entry(5, "Gründe", () -> open(new ListEditScreen("Gründe", this, () -> config().reasons, false)));
        entry(6, "Dauern", () -> open(new ListEditScreen("Dauern", this, () -> config().durations, false)));
        entry(7, "Filter-Wörter", () -> open(new ListEditScreen("Filter-Wörter", this, () -> config().badWords, true)));
        entry(8, "Erlaubte Wörter", () -> open(new ListEditScreen("Erlaubte Wörter", this, () -> config().allowedWords, false)));
        entry(9, "Erlaubte Domains", () -> open(new ListEditScreen("Erlaubte Domains", this, () -> config().allowedDomains, false)));
        entry(10, "Fenster verschieben", () -> open(new HudEditScreen(this)));
        entry(11, "Style und Farben", () -> open(new StyleScreen(this)));
        entry(12, "Profil: " + ModHelfer.STORAGE.profile(), () -> open(new ProfileScreen(this)));
        entry(13, "Einstellungen", () -> open(new SettingsScreen(this)));
        entry(14, "Namens-Ping", () -> open(new PingScreen(this)));
        entry(15, "Auto-Strafen", () -> open(new AutoRulesScreen(this)));
        entry(16, "Auto-Texte und Timer", () -> open(new AutoTextScreen(this)));
        entry(17, "Schließen", this::onClose);
    }

    private void entry(int index, String label, Runnable action) {
        button(label, width / 2 - 154 + (index % 2) * 158, 24 + (index / 2) * 22, 150, action);
    }

    private void open(Screen screen) {
        minecraft.setScreen(screen);
    }
}
