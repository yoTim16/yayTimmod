package de.modhelfer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;

/** Eigene Konfigurationen, z. B. eine pro Server. */
public class ProfileScreen extends BaseScreen {
    private String input = "";
    private String info = "";
    private boolean confirmDelete;
    private int scroll;

    public ProfileScreen(Screen parent) {
        super("Profile", parent);
    }

    @Override
    protected void init() {
        int left = width / 2 - 154;
        String active = ModHelfer.STORAGE.profile();
        field("Name für neues Profil", left, 24, 200, input, 24, v -> input = v);
        button("Neu anlegen", left + 204, 24, 104, () -> {
            info = ModHelfer.STORAGE.createProfile(input) ? "Profil angelegt (Kopie vom vorherigen)."
                    : "Name leer oder schon vergeben (a-z, 0-9, - und _).";
            input = "";
            confirmDelete = false;
            rebuildWidgets();
        });
        List<String> names = ModHelfer.STORAGE.profiles();
        int rows = Math.max(1, (height - 92) / 22);
        scroll = Layout.clamp(scroll, 0, Math.max(0, names.size() - rows));
        for (int i = scroll; i < Math.min(names.size(), scroll + rows); i++) {
            String name = names.get(i);
            button(name.equals(active) ? "> " + name + " <" : name, left, 60 + (i - scroll) * 22, 308, () -> {
                info = ModHelfer.STORAGE.switchProfile(name) ? "Gewechselt zu " + name : "Profil ist fehlerhaft, siehe Log.";
                confirmDelete = false;
                rebuildWidgets();
            });
        }
        var delete = button(confirmDelete ? "Wirklich löschen?" : "Aktives löschen", left, height - 28, 150, () -> {
            if (!confirmDelete) {
                confirmDelete = true;
            } else {
                info = ModHelfer.STORAGE.deleteProfile() ? "Profil gelöscht." : "Löschen nicht möglich.";
                confirmDelete = false;
            }
            rebuildWidgets();
        });
        delete.active = !active.equals("standard");
        button("Zurück", left + 158, height - 28, 150, this::onClose);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        rebuildWidgets();
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        line(graphics, info, width / 2 - 154, 49, 308, config().style.textColor);
    }
}
