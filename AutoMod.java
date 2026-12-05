package de.modhelfer;

import java.util.*;

/** Entscheidet, ob eine Nachricht eine Auto-Strafe ausloest. Reines Java. */
final class AutoMod {
    private static final long PLAYER_PAUSE = 60_000;
    private static final int MAX_PER_MINUTE = 5;
    private final Map<String, Long> lastHit = new HashMap<>();
    private final Deque<Long> executed = new ArrayDeque<>();

    /** execute = sofort senden, sonst erst nachfragen */
    record Result(Config.AutoRule rule, String player, String command, boolean execute) {}

    static boolean matches(Config.AutoRule rule, String message) {
        if (rule.regex) return Filter.containsWord(message, Filter.REGEX_PREFIX + rule.pattern);
        for (String word : rule.pattern.split(",")) {
            if (!word.isBlank() && Filter.containsWord(message, word.trim())) return true;
        }
        return false;
    }

    static String command(Config.AutoRule rule, String player) {
        return rule.command.replace("{duration}", rule.duration).replace("{reason}", rule.reason)
                .replace("{player}", player).replaceAll(" +", " ").trim();
    }

    /** verified = der Absender steht sicher fest (signierter Chat), nicht nur aus der Zeile geraten. */
    Optional<Result> evaluate(String sender, String message, boolean verified, Config config, long now) {
        if (!config.autoEnabled || !sender.matches("\\.?[A-Za-z0-9_]{1,16}")) return Optional.empty();
        if (config.autoExempt.stream().anyMatch(n -> n.trim().equalsIgnoreCase(sender))) return Optional.empty();
        String text = Filter.withoutAllowed(message, config.allowedWords);
        for (Config.AutoRule rule : config.autoRules) {
            if (!rule.active || rule.command.isBlank() || !matches(rule, text)) continue;
            String key = sender.toLowerCase(Locale.ROOT);
            Long last = lastHit.get(key);
            if (last != null && now - last < PLAYER_PAUSE) return Optional.empty();
            lastHit.put(key, now);
            executed.removeIf(time -> now - time >= 60_000);
            boolean execute = rule.automatic && (verified || rule.pluginChat) && executed.size() < MAX_PER_MINUTE;
            if (execute) executed.add(now);
            return Optional.of(new Result(rule, sender, command(rule, sender), execute));
        }
        return Optional.empty();
    }

    /** true, wenn der eigene Name oder ein Ping-Wort als ganzes Wort vorkommt. */
    static boolean mentions(String message, String ownName, List<String> extra) {
        List<String> words = new ArrayList<>(extra);
        words.add(ownName);
        for (String word : words) {
            if (word == null || word.isBlank()) continue;
            var pattern = java.util.regex.Pattern.compile(
                    "(?<![\\p{L}\\p{N}_])" + java.util.regex.Pattern.quote(word.trim()) + "(?![\\p{L}\\p{N}_])",
                    java.util.regex.Pattern.CASE_INSENSITIVE | java.util.regex.Pattern.UNICODE_CASE);
            if (pattern.matcher(message).find()) return true;
        }
        return false;
    }
}
