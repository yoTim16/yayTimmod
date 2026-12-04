package de.modhelfer;

import java.util.*;

/** Alles hier landet in config/modhelfer/config.json und kann dort geaendert werden. */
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
    public List<String> allowedDomains = new ArrayList<>(List.of("youtube.com"));
    public int capsPercent = 70;
    public int spamRepeats = 3;
    public int floodMessages = 6;
    public int spamSeconds = 10;
    public boolean sound = true;
    public boolean hud = true;
    public boolean logAllChat = true;

    public static class Punishment {
        public String label; public String command; public boolean timed;
        public Punishment() {}
        public Punishment(String label, String command, boolean timed) {
            this.label = label; this.command = command; this.timed = timed;
        }
    }

    public static class Quick {
        public String label; public String command;
        public Quick() {}
        public Quick(String label, String command) { this.label = label; this.command = command; }
    }
}
