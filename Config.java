package de.modhelfer;

import java.util.*;

/** Ein Profil. Liegt als JSON in config/modhelfer und kann auch im Spiel bearbeitet werden. */
public class Config {
    /** Platzhalter: {player} {duration} {reason} */
    public List<Punishment> punishments = new ArrayList<>(List.of(
            new Punishment("Warnen", "warn {player} {reason}", false),
            new Punishment("Mute", "tempmute {player} {duration} {reason}", true),
            new Punishment("Kick", "kick {player} {reason}", false),
            new Punishment("Tempban", "tempban {player} {duration} {reason}", true),
            new Punishment("Ban", "ban {player} {reason}", false)));
    public List<String> durations = new ArrayList<>(List.of("10m", "1h", "1d", "7d", "30d"));
    public List<String> reasons = new ArrayList<>(List.of("Beleidigung", "Spam", "Werbung", "Hacking", "Griefing"));
    /** Befehle ohne "/". Text mit "say:" davor wird als Chatnachricht gesendet. {player} = ausgewaehlter Spieler */
    public List<Quick> quickActions = new ArrayList<>(List.of(
            new Quick("Vanish", "vanish"),
            new Quick("Zu Spieler teleportieren", "tp {player}"),
            new Quick("Zuschauermodus", "gamemode spectator"),
            new Quick("Survival", "gamemode survival"),
            new Quick("Inventar ansehen", "invsee {player}"),
            new Quick("Regelhinweis", "say:Bitte haltet euch an die Regeln. Danke!"),
            new Quick("Kein Spam", "say:{player}, bitte hoer auf zu spammen."),
            new Quick("Hilfe anbieten", "say:Hallo {player}, wie kann ich dir helfen?")));
    public List<String> badWords = new ArrayList<>(List.of("idiot", "noob", "hurensohn*", "wichser", "fick*", "spast*"));
    public List<String> allowedWords = new ArrayList<>();
    public List<String> allowedDomains = new ArrayList<>(List.of("youtube.com"));
    public int capsPercent = 70;
    public int spamRepeats = 3;
    public int floodMessages = 6;
    public int spamSeconds = 10;
    public boolean sound = true;
    public boolean hud = true;
    public boolean quickHud = true;
    public boolean logAllChat = true;
    public boolean pingName = true;
    public boolean pingSound = true;
    public List<String> pingWords = new ArrayList<>();
    /** Auto-Strafen sind aus, bis du sie selbst einschaltest */
    public boolean autoEnabled;
    public List<AutoRule> autoRules = new ArrayList<>();
    public List<String> autoExempt = new ArrayList<>();
    public List<String> texts = new ArrayList<>(List.of(
            "Bitte haltet euch an die Regeln. Danke!",
            "Bitte kein Spam im Chat.",
            "Fragen? Schreibt dem Team einfach an."));
    /** Timer sind aus, bis du sie einschaltest, und laufen nur auf diesem Server */
    public boolean timersEnabled;
    public String timerServer = "";
    public List<Timer> timers = new ArrayList<>();
    public Panel filterPanel = new Panel(1.0, 0.0, 220, 5);
    public Panel quickPanel = new Panel(0.0, 0.5, 130, 5);
    public Window quickWindow = new Window();
    public Style style = new Style();

    /** Faengt fehlende oder leere Eintraege in von Hand bearbeiteten Dateien ab. */
    public Config repair() {
        Config d = new Config();
        if (punishments == null) punishments = d.punishments;
        if (durations == null) durations = d.durations;
        if (reasons == null) reasons = d.reasons;
        if (quickActions == null) quickActions = d.quickActions;
        if (badWords == null) badWords = d.badWords;
        if (allowedWords == null) allowedWords = d.allowedWords;
        if (allowedDomains == null) allowedDomains = d.allowedDomains;
        if (filterPanel == null) filterPanel = d.filterPanel;
        if (quickPanel == null) quickPanel = d.quickPanel;
        if (quickWindow == null) quickWindow = d.quickWindow;
        if (style == null) style = d.style;
        if (pingWords == null) pingWords = d.pingWords;
        if (autoRules == null) autoRules = d.autoRules;
        if (autoExempt == null) autoExempt = d.autoExempt;
        for (List<?> list : List.of(pingWords, autoRules, autoExempt)) list.removeIf(Objects::isNull);
        if (texts == null) texts = d.texts;
        if (timers == null) timers = d.timers;
        if (timerServer == null) timerServer = "";
        texts.removeIf(Objects::isNull);
        timers.removeIf(Objects::isNull);
        for (Timer t : timers) {
            if (t.name == null) t.name = "Timer";
            if (t.messages == null) t.messages = new ArrayList<>();
            t.messages.removeIf(Objects::isNull);
        }
        for (AutoRule r : autoRules) {
            AutoRule blank = new AutoRule();
            if (r.name == null) r.name = blank.name;
            if (r.pattern == null) r.pattern = "";
            if (r.command == null) r.command = "";
            if (r.duration == null) r.duration = "";
            if (r.reason == null) r.reason = "";
        }
        for (List<?> list : List.of(punishments, durations, reasons, quickActions, badWords, allowedWords, allowedDomains)) {
            list.removeIf(Objects::isNull);
        }
        for (Punishment p : punishments) {
            if (p.label == null) p.label = "";
            if (p.command == null) p.command = "";
        }
        for (Quick q : quickActions) {
            if (q.label == null) q.label = "";
            if (q.command == null) q.command = "";
        }
        return this;
    }

    public static class Timer {
        public String name = "Neuer Timer";
        public List<String> messages = new ArrayList<>();
        public int minutes = 10;
        /** so viele Nachrichten anderer Spieler muessen dazwischen liegen */
        public int minLines = 5;
        public boolean active = true;
    }

    public static class AutoRule {
        public String name = "Neue Regel";
        /** Woerter mit Komma getrennt, oder eine Regex */
        public String pattern = "";
        public boolean regex;
        public String command = "mute {player} {reason}";
        public String duration = "1d";
        public String reason = "Beleidigung";
        public boolean active = true;
        /** false = erst mit Taste bestaetigen */
        public boolean automatic;
        /** auch automatisch, wenn der Absender nur aus der Chatzeile erkannt wurde */
        public boolean pluginChat;
    }

    public static class Punishment {
        public String label = ""; public String command = ""; public boolean timed;
        public Punishment() {}
        public Punishment(String label, String command, boolean timed) {
            this.label = label; this.command = command; this.timed = timed;
        }
    }

    public static class Quick {
        public String label = ""; public String command = "";
        /** GLFW-Tastencode, 0 = kein Hotkey */
        public int key;
        /** Hotkey muss zweimal gedrueckt werden */
        public boolean askTwice;
        public Quick() {}
        public Quick(String label, String command) { this.label = label; this.command = command; }
        public boolean needsPlayer() { return command.contains("{player}"); }
        public String resolve(String player) { return player == null ? command : command.replace("{player}", player); }
    }

    /** Anzeige im Spiel. x und y von 0 (links/oben) bis 1 (rechts/unten). */
    public static class Panel {
        public double x; public double y; public double scale = 1.0; public int width = 180; public int lines = 5;
        public Panel() {}
        public Panel(double x, double y, int width, int lines) {
            this.x = x; this.y = y; this.width = width; this.lines = lines;
        }
    }

    /** Das Schnellbefehle-Fenster (Taste V). */
    public static class Window {
        public double x = 0.5; public double y = 0.4; public int buttonWidth = 140; public int columns = 2;
    }

    /** Farben als #RRGGBB. */
    public static class Style {
        public String name = "Rot";
        public String background = "#000000";
        public int opacity = 60;
        public boolean border = true;
        public String borderColor = "#AA3333";
        public String titleColor = "#FF5555";
        public String nameColor = "#FFAA00";
        public String textColor = "#FFFFFF";
        public boolean shadow = true;

        public Style() {}

        private Style(String name, String background, int opacity, boolean border, String borderColor,
                      String titleColor, String nameColor, String textColor, boolean shadow) {
            this.name = name; this.background = background; this.opacity = opacity; this.border = border;
            this.borderColor = borderColor; this.titleColor = titleColor; this.nameColor = nameColor;
            this.textColor = textColor; this.shadow = shadow;
        }

        public static List<Style> presets() {
            return List.of(new Style(),
                    new Style("Ozean", "#0B1E33", 75, true, "#3388CC", "#55CCFF", "#88DDFF", "#FFFFFF", true),
                    new Style("Wald", "#0F2414", 75, true, "#44AA55", "#77EE77", "#CCFF88", "#FFFFFF", true),
                    new Style("Lila", "#1E0F2E", 75, true, "#9955DD", "#CC88FF", "#FF99DD", "#FFFFFF", true),
                    new Style("Hell", "#F2F2F2", 90, true, "#888888", "#AA0000", "#885500", "#111111", false),
                    new Style("Minimal", "#000000", 30, false, "#000000", "#FFFFFF", "#CCCCCC", "#FFFFFF", true));
        }
    }
}
