package de.modhelfer;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Supplier;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class ModHelfer implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("modhelfer");
    public static final Storage STORAGE = new Storage();
    public static final List<Flagged> FLAGGED = new ArrayList<>();
    private static final Filter FILTER = new Filter();
    private static final Hotkeys HOTKEYS = new Hotkeys();
    private static Supplier<Screen> pending;

    public record Flagged(String time, String player, String message, String reasons) {}

    @Override
    public void onInitializeClient() {
        STORAGE.load();

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("modhelfer", "main"));
        KeyMapping punish = key("punish", GLFW.GLFW_KEY_G, category);
        KeyMapping flagged = key("flagged", GLFW.GLFW_KEY_J, category);
        KeyMapping quick = key("quick", GLFW.GLFW_KEY_V, category);
        KeyMapping hud = key("hud", GLFW.GLFW_KEY_H, category);
        KeyMapping menu = key("menu", GLFW.GLFW_KEY_K, category);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (pending != null) {
                client.setScreen(pending.get());
                pending = null;
            }
            while (punish.consumeClick()) client.setScreen(new PlayerScreen(lookedAtPlayer(), null));
            while (flagged.consumeClick()) client.setScreen(new FlaggedScreen(null));
            while (quick.consumeClick()) client.setScreen(new QuickScreen(lookedAtPlayer(), null));
            while (menu.consumeClick()) client.setScreen(new MainScreen());
            while (hud.consumeClick()) {
                STORAGE.config.hud = !STORAGE.config.hud;
                STORAGE.saveConfig();
            }
            pollHotkeys(client);
        });

        // signierter Spielerchat (Vanilla)
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, timestamp) -> {
            String text = signed != null ? signed.signedContent() : message.getString();
            if (sender != null) handle(sender.name(), text);
            else handleLine(message.getString());
        });
        // Chat, den Server-Plugins als Systemnachricht schicken
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) handleLine(message.getString());
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("modhelfer", "flagged"),
                (graphics, delta) -> renderHud(graphics));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(literal("mh")
                .executes(c -> {
                    say("/mh menu | strafe <Spieler> | notiz <Spieler> <Text> | wort add/remove <Wort> | profil <Name> | test <Text> | reload");
                    return 1;
                })
                .then(literal("menu").executes(c -> {
                    pending = MainScreen::new;
                    return 1;
                }))
                .then(literal("profil").then(argument("name", StringArgumentType.word()).executes(c -> {
                    String name = StringArgumentType.getString(c, "name");
                    say(STORAGE.switchProfile(name) ? "Profil: " + STORAGE.profile() : "Profil nicht gefunden: " + name);
                    return 1;
                })))
                .then(literal("strafe").then(argument("spieler", StringArgumentType.word()).executes(c -> {
                    String name = StringArgumentType.getString(c, "spieler");
                    pending = () -> new PunishScreen(name, null);
                    return 1;
                })))
                .then(literal("notiz").then(argument("spieler", StringArgumentType.word())
                        .then(argument("text", StringArgumentType.greedyString()).executes(c -> {
                            STORAGE.addNote(StringArgumentType.getString(c, "spieler"), StringArgumentType.getString(c, "text"));
                            say("Notiz gespeichert.");
                            return 1;
                        }))))
                .then(literal("wort")
                        .then(literal("add").then(argument("wort", StringArgumentType.greedyString()).executes(c -> {
                            String word = cleanWord(StringArgumentType.getString(c, "wort"));
                            if (Filter.pattern(word) == null) {
                                say("Ungültiger Eintrag oder fehlerhafte Regex.");
                                return 0;
                            }
                            if (!STORAGE.config.badWords.contains(word)) STORAGE.config.badWords.add(word);
                            STORAGE.saveConfig();
                            say("Wort hinzugefügt: " + word);
                            return 1;
                        })))
                        .then(literal("remove").then(argument("wort", StringArgumentType.greedyString()).executes(c -> {
                            boolean removed = STORAGE.config.badWords.remove(cleanWord(StringArgumentType.getString(c, "wort")));
                            STORAGE.saveConfig();
                            say(removed ? "Wort entfernt." : "Wort nicht in der Liste.");
                            return 1;
                        }))))
                .then(literal("test").then(argument("text", StringArgumentType.greedyString()).executes(c -> {
                    List<String> reasons = handle("Testspieler", StringArgumentType.getString(c, "text"));
                    say(reasons.isEmpty() ? "Unauffällig." : "Erkannt: " + String.join(", ", reasons));
                    return 1;
                })))
                .then(literal("reload").executes(c -> {
                    say(STORAGE.reloadConfig() ? "Config neu geladen." : "Fehler in config.json, siehe Log.");
                    return 1;
                }))));
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.modhelfer." + name, InputConstants.Type.KEYSYM, code, category));
    }

    private static String cleanWord(String word) {
        return word.startsWith(Filter.REGEX_PREFIX) ? word : word.toLowerCase(Locale.ROOT);
    }

    private static void pollHotkeys(Minecraft client) {
        List<Integer> bound = STORAGE.config.quickActions.stream().map(q -> q.key).toList();
        boolean allowed = client.player != null && client.screen == null;
        for (int key : HOTKEYS.poll(bound, k -> InputConstants.isKeyDown(client.getWindow(), k), allowed)) {
            // ein Menue kann gerade durch eine andere Taste aufgegangen sein
            if (client.screen != null) return;
            STORAGE.config.quickActions.stream().filter(q -> q.key == key).findFirst().ifPresent(ModHelfer::hotkey);
        }
    }

    private static void hotkey(Config.Quick action) {
        Minecraft mc = Minecraft.getInstance();
        String target = action.needsPlayer() ? lookedAtPlayer() : null;
        if (action.needsPlayer() && target == null) {
            mc.setScreen(new PlayerScreen(null, null, name -> {
                mc.setScreen(null);
                send(action.resolve(name));
            }));
            return;
        }
        String command = action.resolve(target);
        if (action.askTwice && !HOTKEYS.confirm(action.key + " " + command, System.currentTimeMillis())) {
            if (mc.player != null) {
                mc.player.displayClientMessage(Component.literal("Nochmal " + keyName(action.key) + " drücken: " + command)
                        .withStyle(ChatFormatting.YELLOW), true);
            }
            return;
        }
        send(command);
    }

    public static String keyName(int code) {
        return InputConstants.Type.KEYSYM.getOrCreate(code).getDisplayName().getString();
    }

    public static String keyId(int code) {
        return InputConstants.Type.KEYSYM.getOrCreate(code).getName();
    }

    private static void handleLine(String line) {
        String[] parsed = Filter.parseLine(line, onlineNames());
        if (parsed != null) handle(parsed[0], parsed[1]);
    }

    private static List<String> handle(String player, String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && player.equalsIgnoreCase(mc.player.getGameProfile().name())) return List.of();
        if (STORAGE.config.logAllChat) STORAGE.log("chat", player + ": " + text);
        List<String> reasons = FILTER.check(player, text, System.currentTimeMillis(), STORAGE.config);
        if (reasons.isEmpty()) return reasons;
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        String joined = String.join(", ", reasons);
        FLAGGED.add(0, new Flagged(time, player, text, joined));
        if (FLAGGED.size() > 200) FLAGGED.remove(FLAGGED.size() - 1);
        STORAGE.log("auffaellig", player + " [" + joined + "]: " + text);
        if (STORAGE.config.sound) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING.value(), 1.0f));
        return reasons;
    }

    private static void renderHud(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.screen instanceof HudEditScreen) return;
        Config c = STORAGE.config;
        if (c.hud && !FLAGGED.isEmpty()) {
            Hud.drawFilter(graphics, mc.font, c, FLAGGED,
                    Hud.filterBox(c, FLAGGED.size(), graphics.guiWidth(), graphics.guiHeight()));
        }
        List<String> rows = Hud.quickRows(c, false);
        if (c.quickHud && !rows.isEmpty()) {
            Hud.drawQuick(graphics, mc.font, c, rows, Hud.quickBox(c, rows.size(), graphics.guiWidth(), graphics.guiHeight()));
        }
    }

    public static List<String> onlineNames() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() == null) return List.of();
        List<String> names = new ArrayList<>();
        for (PlayerInfo info : mc.getConnection().getOnlinePlayers()) names.add(info.getProfile().name());
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    private static String lookedAtPlayer() {
        if (Minecraft.getInstance().hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof Player p) {
            return p.getGameProfile().name();
        }
        return null;
    }

    /** Sendet einen Befehl oder, mit "say:" davor, eine Chatnachricht. */
    public static void send(String action) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || action.isBlank()) return;
        if (action.startsWith("say:")) {
            String text = action.substring(4).trim();
            // laengere Chatnachrichten lehnt der Server ab
            if (!text.isEmpty()) mc.player.connection.sendChat(text.length() > 256 ? text.substring(0, 256) : text);
        } else mc.player.connection.sendCommand(action.startsWith("/") ? action.substring(1) : action);
    }

    public static void say(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal("[ModHelfer] " + text).withStyle(ChatFormatting.AQUA), false);
        }
    }
}
