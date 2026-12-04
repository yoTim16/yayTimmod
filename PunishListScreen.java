package de.modhelfer;

import net.minecraft.client.gui.screens.Screen;

import java.util.List;

/** Die Befehle des Straf-Menues. */
public class PunishListScreen extends BaseScreen {
    private int scroll;

    public PunishListScreen(Screen parent) {
        super("Straf-Befehle", parent);
    }

    @Override
    protected void init() {
        List<Config.Punishment> list = config().punishments;
        int rows = Math.max(1, (height - 58) / 22);
        scroll = Layout.clamp(scroll, 0, Math.max(0, list.size() - rows));
        for (int i = scroll; i < Math.min(list.size(), scroll + rows); i++) {
            Config.Punishment p = list.get(i);
            button(p.label + ":  /" + p.command, width / 2 - 154, 24 + (i - scroll) * 22, 308,
                    () -> minecraft.setScreen(new PunishEditScreen(this, p)));
        }
        button("Neue Strafe", width / 2 - 154, height - 28, 150, () -> {
            Config.Punishment p = new Config.Punishment("Neu", "kick {player} {reason}", false);
            list.add(p);
            minecraft.setScreen(new PunishEditScreen(this, p));
        });
        button("Zurück", width / 2 + 4, height - 28, 150, this::onClose);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        rebuildWidgets();
        return true;
    }
}
