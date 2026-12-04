package de.modhelfer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Config, Notizen und Logs. Alles bleibt auf deinem PC. */
public final class Storage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final String DEFAULT = "standard";
    private final Path dir = FabricLoader.getInstance().getConfigDir().resolve("modhelfer");
    public Config config = new Config();
    private String profile = DEFAULT;
    private Map<String, List<String>> notes = new TreeMap<>();
    private boolean configBroken;
    private boolean notesBroken;

    public void load() {
        try {
            Files.createDirectories(dir.resolve("profiles"));
            Path active = dir.resolve("profile.txt");
            if (Files.exists(active)) {
                String name = cleanName(Files.readString(active));
                if (!name.isEmpty() && Files.exists(configPath(name))) profile = name;
            }
        } catch (IOException e) {
            ModHelfer.LOG.error("Ordner konnte nicht gelesen werden", e);
        }
        reloadConfig();
        Path file = dir.resolve("notes.json");
        if (Files.exists(file)) {
            try {
                Map<String, List<String>> read = GSON.fromJson(Files.readString(file),
                        new TypeToken<TreeMap<String, List<String>>>() {}.getType());
                if (read != null) notes = read;
            } catch (Exception e) {
                notesBroken = true;
                ModHelfer.LOG.error("notes.json ist fehlerhaft und wird nicht ueberschrieben", e);
            }
        }
    }

    public boolean reloadConfig() {
        Path file = configPath(profile);
        if (!Files.exists(file)) {
            configBroken = false;
            saveConfig();
            return true;
        }
        try {
            Config read = GSON.fromJson(Files.readString(file), Config.class);
            if (read != null) config = read.repair();
            configBroken = false;
            return true;
        } catch (Exception e) {
            configBroken = true;
            ModHelfer.LOG.error("{} ist fehlerhaft", file, e);
            return false;
        }
    }

    public void saveConfig() {
        if (!configBroken) write(configPath(profile), GSON.toJson(config));
    }

    public String profile() {
        return profile;
    }

    public List<String> profiles() {
        List<String> names = new ArrayList<>();
        try (var files = Files.list(dir.resolve("profiles"))) {
            files.map(p -> p.getFileName().toString())
                    .filter(n -> n.endsWith(".json"))
                    .map(n -> n.substring(0, n.length() - 5))
                    .filter(n -> n.equals(cleanName(n)) && !n.equals(DEFAULT))
                    .sorted()
                    .forEach(names::add);
        } catch (IOException e) {
            ModHelfer.LOG.error("Profile konnten nicht gelesen werden", e);
        }
        names.add(0, DEFAULT);
        return names;
    }

    /** Legt ein Profil als Kopie des aktuellen an und wechselt dorthin. */
    public boolean createProfile(String wanted) {
        String name = cleanName(wanted);
        if (name.isEmpty() || name.equals(DEFAULT) || Files.exists(configPath(name))) return false;
        saveConfig();
        write(configPath(name), GSON.toJson(config));
        return switchProfile(name);
    }

    public boolean switchProfile(String wanted) {
        String name = cleanName(wanted);
        if (name.isEmpty() || !name.equals(DEFAULT) && !Files.exists(configPath(name))) return false;
        saveConfig();
        String before = profile;
        profile = name;
        if (!reloadConfig()) {
            profile = before;
            reloadConfig();
            return false;
        }
        write(dir.resolve("profile.txt"), profile);
        return true;
    }

    /** Loescht das aktive Profil. "standard" bleibt immer. */
    public boolean deleteProfile() {
        if (profile.equals(DEFAULT)) return false;
        try {
            Files.deleteIfExists(configPath(profile));
        } catch (IOException e) {
            ModHelfer.LOG.error("Profil konnte nicht geloescht werden", e);
            return false;
        }
        profile = DEFAULT;
        reloadConfig();
        write(dir.resolve("profile.txt"), profile);
        return true;
    }

    static String cleanName(String name) {
        String clean = name.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "");
        return clean.length() > 24 ? clean.substring(0, 24) : clean;
    }

    private Path configPath(String name) {
        return name.equals(DEFAULT) ? dir.resolve("config.json") : dir.resolve("profiles").resolve(name + ".json");
    }

    public List<String> notes(String player) {
        return notes.getOrDefault(player.toLowerCase(Locale.ROOT), List.of());
    }

    public void addNote(String player, String text) {
        notes.computeIfAbsent(player.toLowerCase(Locale.ROOT), k -> new ArrayList<>())
                .add(LocalDateTime.now().format(TIME) + "  " + text);
        if (!notesBroken) write(dir.resolve("notes.json"), GSON.toJson(notes));
    }

    public void log(String prefix, String line) {
        try {
            Path file = dir.resolve(prefix + "-" + LocalDate.now() + ".log");
            Files.writeString(file, LocalDateTime.now().format(TIME) + "  " + line + System.lineSeparator(),
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            ModHelfer.LOG.error("Log konnte nicht geschrieben werden", e);
        }
    }

    private void write(Path file, String content) {
        try {
            Files.writeString(file, content);
        } catch (IOException e) {
            ModHelfer.LOG.error("{} konnte nicht gespeichert werden", file, e);
        }
    }
}
