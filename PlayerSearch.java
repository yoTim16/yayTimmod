package de.modhelfer;

import java.util.*;

/** Sortiert und durchsucht die Spielerliste. Reines Java. */
final class PlayerSearch {
    private PlayerSearch() {}

    /** Treffer am Namensanfang zuerst, dann Spieler mit den meisten markierten Nachrichten, dann A bis Z. */
    static List<String> search(List<String> names, String query, Map<String, Integer> flagged) {
        String q = query.trim().toLowerCase(Locale.ROOT);
        return names.stream()
                .filter(n -> n.toLowerCase(Locale.ROOT).contains(q))
                .sorted(Comparator.<String, Boolean>comparing(n -> !n.toLowerCase(Locale.ROOT).startsWith(q))
                        .thenComparing(n -> -flagged.getOrDefault(n, 0))
                        .thenComparing(String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    static boolean validName(String name) {
        return name.matches("\\.?[A-Za-z0-9_]{2,16}");
    }
}
