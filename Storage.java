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
    private final Path dir = FabricLoader.getInstance().getConfigDir().resolve("modhelfer");
    public Config config = new Config();
    private Map<String, List<String>> notes = new TreeMap<>();
    private boolean configBroken;
    private boolean notesBroken;

    public void load() {
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            ModHelfer.LOG.error("Ordner konnte nicht erstellt werden", e);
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
        Path file = dir.resolve("config.json");
        if (!Files.exists(file)) {
            saveConfig();
            return true;
        }
        try {
            Config read = GSON.fromJson(Files.readString(file), Config.class);
            if (read != null) config = read;
            configBroken = false;
            return true;
        } catch (Exception e) {
            configBroken = true;
            ModHelfer.LOG.error("config.json ist fehlerhaft", e);
            return false;
        }
    }

    public void saveConfig() {
        if (!configBroken) write("config.json", GSON.toJson(config));
    }

    public List<String> notes(String player) {
        return notes.getOrDefault(player.toLowerCase(Locale.ROOT), List.of());
    }

    public void addNote(String player, String text) {
        notes.computeIfAbsent(player.toLowerCase(Locale.ROOT), k -> new ArrayList<>())
                .add(LocalDateTime.now().format(TIME) + "  " + text);
        if (!notesBroken) write("notes.json", GSON.toJson(notes));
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

    private void write(String name, String content) {
        try {
            Files.writeString(dir.resolve(name), content);
        } catch (IOException e) {
            ModHelfer.LOG.error("{} konnte nicht gespeichert werden", name, e);
        }
    }
}
