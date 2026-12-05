package de.modhelfer;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/** Prueft Chatnachrichten. Reines Java, ohne Minecraft. */
public final class Filter {
    static final String REGEX_PREFIX = "regex:";
    /** Zeichen, die gern zwischen Buchstaben geschoben werden. */
    private static final String SEPARATORS = "._\\-*'~^,;:+=/\\\\|\"`´’·•#";
    private static final Pattern IP = Pattern.compile("(?<![\\d.])(\\d{1,3}\\.){3}\\d{1,3}(?![\\d.]*\\d)");
    private static final Pattern DOMAIN = Pattern.compile(
            "(?<![a-z0-9-])([a-z0-9-]+\\.)+(de|com|net|org|gg|eu|io|me|xyz)(?![a-z0-9])");
    private static final Map<String, Optional<Pattern>> CACHE = new HashMap<>();
    private final Map<String, Deque<Entry>> history = new HashMap<>();

    private record Entry(String text, long time) {}

    /** Gibt die Gruende zurueck, warum die Nachricht auffaellt. Leer = unauffaellig. */
    public List<String> check(String sender, String message, long now, Config config) {
        List<String> reasons = new ArrayList<>();
        String lower = message.toLowerCase(Locale.ROOT);

        String forWords = withoutAllowed(message, config.allowedWords);
        for (String word : config.badWords) {
            if (containsWord(forWords, word)) {
                reasons.add(word.startsWith(REGEX_PREFIX) ? "Regex" : "Wort: " + word);
                break;
            }
        }

        String links = lower.replaceAll("\\s*[\\(\\[\\{]\\s*(?:dot|punkt|\\.)\\s*[\\)\\]\\}]\\s*", ".");
        for (String allowed : config.allowedDomains) {
            if (allowed.isBlank()) continue;
            links = links.replaceAll("(?<![a-z0-9-])" + Pattern.quote(allowed.trim().toLowerCase(Locale.ROOT))
                    + "(?![a-z0-9.-]*[a-z0-9])", " ");
        }
        if (IP.matcher(links).find() || DOMAIN.matcher(links).find()) reasons.add("Werbung");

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

    static String withoutAllowed(String message, List<String> allowedWords) {
        String result = message.toLowerCase(Locale.ROOT);
        for (String allowed : allowedWords) {
            if (allowed.isBlank()) continue;
            result = result.replaceAll("(?<![\\p{L}\\p{N}])" + Pattern.quote(allowed.trim().toLowerCase(Locale.ROOT))
                    + "(?![\\p{L}\\p{N}])", " ");
        }
        return result;
    }

    /**
     * Erkennt auch huurreenss00hn, h.u.r.e.n.s.o.h.n, hur3ns0hn, huren sohn und i d i o t.
     * "*" am Anfang oder Ende erlaubt Wortteile, "regex:..." ist ein eigener regulaerer Ausdruck.
     */
    static boolean containsWord(String message, String entry) {
        Pattern pattern = pattern(entry);
        if (pattern == null) return false;
        String plain = normalize(message);
        for (String variant : new String[] {plain, leet(plain, 'i'), leet(plain, 'l')}) {
            if (pattern.matcher(variant).find() || pattern.matcher(joinSingles(variant)).find()) return true;
        }
        return false;
    }

    /** null, wenn der Eintrag leer oder die Regex fehlerhaft ist. */
    static Pattern pattern(String entry) {
        return CACHE.computeIfAbsent(entry, e -> Optional.ofNullable(compile(e))).orElse(null);
    }

    private static Pattern compile(String entry) {
        String trimmed = entry.trim();
        if (trimmed.startsWith(REGEX_PREFIX)) {
            String regex = trimmed.substring(REGEX_PREFIX.length()).trim();
            if (regex.isEmpty()) return null;
            try {
                return Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
            } catch (PatternSyntaxException e) {
                return null;
            }
        }
        boolean openStart = trimmed.startsWith("*");
        boolean openEnd = trimmed.endsWith("*");
        String word = normalize(trimmed.replace("*", ""));
        boolean severalWords = word.chars().anyMatch(Character::isWhitespace);
        word = word.replaceAll("[\\s" + SEPARATORS + "]", "");
        if (word.isEmpty()) return null;

        // kurze Woerter ohne Trennzeichen, Leerzeichen erst ab 7 Buchstaben (sonst zu viele Fehltreffer)
        String space = severalWords || word.length() >= 7 ? "\\s" : "";
        String gap = word.length() >= 4 ? "[" + SEPARATORS + space + "]{0,3}" : "";
        StringBuilder regex = new StringBuilder(openStart ? "" : "(?<![\\p{L}\\p{N}])");
        for (int i = 0; i < word.length(); ) {
            char c = word.charAt(i);
            int n = 1;
            while (i + n < word.length() && word.charAt(i + n) == c) n++;
            String letter = Pattern.quote(String.valueOf(c));
            if (i > 0) regex.append(gap);
            regex.append(letter).append("(?:").append(gap).append(letter).append("){").append(n - 1).append(",}");
            i += n;
        }
        if (!openEnd) regex.append("(?![\\p{L}\\p{N}])");
        return Pattern.compile(regex.toString());
    }

    /** Kleinbuchstaben, ohne Farbcodes, unsichtbare Zeichen, Akzente und Doppelgaenger-Buchstaben. */
    static String normalize(String text) {
        String s = text.replaceAll("§.", "").toLowerCase(Locale.ROOT)
                .replace('ä', '\u0001').replace('ö', '\u0002').replace('ü', '\u0003');
        s = Normalizer.normalize(s, Normalizer.Form.NFKD).replaceAll("[\\p{M}\\p{Cf}]+", "").toLowerCase(Locale.ROOT)
                .replace('\u0001', 'ä').replace('\u0002', 'ö').replace('\u0003', 'ü')
                .replace("ß", "ss");
        String from = "аеорсхуіοα";
        String to = "aeopcxyioa";
        for (int i = 0; i < from.length(); i++) s = s.replace(from.charAt(i), to.charAt(i));
        return s;
    }

    private static String leet(String s, char one) {
        return s.replace('0', 'o').replace('1', one).replace('3', 'e').replace('4', 'a').replace('5', 's')
                .replace('7', 't').replace('8', 'b').replace('@', 'a').replace('$', 's').replace('€', 'e')
                .replaceAll("(?<=\\p{L})[!|](?=\\p{L})", "i")
                .replaceAll("(?<=\\p{L})\\+(?=\\p{L})", "t");
    }

    /** einzeln getippte Buchstaben zusammenziehen: "i d i o t" -> "idiot" */
    private static String joinSingles(String s) {
        return s.replaceAll("(?<=(?<!\\p{L})\\p{L})[ ._-]+(?=\\p{L}(?!\\p{L}))", "");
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
