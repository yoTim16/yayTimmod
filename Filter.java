package de.modhelfer;

import java.util.*;
import java.util.regex.Pattern;

/** Prueft Chatnachrichten. Reines Java, ohne Minecraft. */
public final class Filter {
    private static final Pattern IP = Pattern.compile("(?<![\\d.])(\\d{1,3}\\.){3}\\d{1,3}(?![\\d.]*\\d)");
    private static final Pattern DOMAIN = Pattern.compile(
            "(?<![a-z0-9-])([a-z0-9-]+\\.)+(de|com|net|org|gg|eu|io|me|xyz)(?![a-z0-9])");
    private final Map<String, Deque<Entry>> history = new HashMap<>();

    private record Entry(String text, long time) {}

    /** Gibt die Gruende zurueck, warum die Nachricht auffaellt. Leer = unauffaellig. */
    public List<String> check(String sender, String message, long now, Config config) {
        List<String> reasons = new ArrayList<>();
        String lower = message.toLowerCase(Locale.ROOT);

        for (String word : config.badWords) {
            if (containsWord(lower, word)) {
                reasons.add("Wort: " + word);
                break;
            }
        }

        String withoutAllowed = lower;
        for (String allowed : config.allowedDomains) {
            if (allowed.isBlank()) continue;
            withoutAllowed = withoutAllowed.replaceAll(
                    "(?<![a-z0-9-])" + Pattern.quote(allowed.toLowerCase(Locale.ROOT)) + "(?![a-z0-9.-]*[a-z0-9])", " ");
        }
        if (IP.matcher(withoutAllowed).find() || DOMAIN.matcher(withoutAllowed).find()) reasons.add("Werbung");

        long letters = message.chars().filter(Character::isLetter).count();
        long upper = message.chars().filter(Character::isUpperCase).count();
        if (letters >= 10 && upper * 100 / letters >= config.capsPercent) reasons.add("Caps");

        Deque<Entry> list = history.computeIfAbsent(sender.toLowerCase(Locale.ROOT), k -> new ArrayDeque<>());
        list.removeIf(e -> now - e.time() > config.spamSeconds * 1000L);
        list.addLast(new Entry(lower.trim(), now));
        long same = list.stream().filter(e -> e.text().equals(lower.trim())).count();
        if (same >= config.spamRepeats || list.size() >= config.floodMessages) reasons.add("Spam");

        return reasons;
    }

    /** Ganzes Wort; "*" am Anfang oder Ende erlaubt Wortteile. Erkennt idiiiot, 1d10t und i d i o t. */
    static boolean containsWord(String lowerMessage, String entry) {
        String word = entry.trim().toLowerCase(Locale.ROOT);
        boolean openStart = word.startsWith("*");
        boolean openEnd = word.endsWith("*");
        word = word.replace("*", "");
        if (word.isEmpty()) return false;

        StringBuilder regex = new StringBuilder(openStart ? "" : "(?<![\\p{L}\\p{N}])");
        for (int i = 0; i < word.length(); ) {
            char c = word.charAt(i);
            int n = 1;
            while (i + n < word.length() && word.charAt(i + n) == c) n++;
            regex.append(Pattern.quote(String.valueOf(c))).append('{').append(n).append(",}");
            i += n;
        }
        if (!openEnd) regex.append("(?![\\p{L}\\p{N}])");
        Pattern pattern = Pattern.compile(regex.toString());

        if (pattern.matcher(lowerMessage).find()) return true;
        String leet = lowerMessage.replace('0', 'o').replace('1', 'i').replace('3', 'e')
                .replace('4', 'a').replace('@', 'a').replace('$', 's');
        if (pattern.matcher(leet).find()) return true;
        // einzeln getippte Buchstaben zusammenziehen: "i d i o t" -> "idiot"
        String joined = leet.replaceAll("(?<=(?<!\\p{L})\\p{L})[ ._-]+(?=\\p{L}(?!\\p{L}))", "");
        return pattern.matcher(joined).find();
    }

    /** Sucht den Absender in Server-Chatzeilen wie "[VIP] Name: Text" oder "Name » Text". */
    static String[] parseLine(String line, Collection<String> onlineNames) {
        var separator = Pattern.compile(":|»|›|>>|>| \\| ").matcher(line);
        while (separator.find()) {
            String head = line.substring(0, separator.start());
            if (head.length() > 60) break;
            String[] tokens = head.split("[^A-Za-z0-9_]+");
            for (int i = tokens.length - 1; i >= 0; i--) {
                for (String name : onlineNames) {
                    if (name.equalsIgnoreCase(tokens[i])) {
                        return new String[] {name, line.substring(separator.end()).trim()};
                    }
                }
            }
        }
        return null;
    }
}
