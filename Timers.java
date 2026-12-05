package de.modhelfer;

import java.util.*;

/** Nachrichten im Intervall, wie Timer bei einem Chat-Bot. Reines Java. */
final class Timers {
    private static final long GAP = 30_000;
    private final Map<Config.Timer, State> states = new IdentityHashMap<>();
    private long lines;
    private Long lastSent;

    private static final class State {
        long since; long linesBefore; int next;
    }

    void chatLine() {
        lines++;
    }

    void reset() {
        states.clear();
        lastSent = null;
    }

    /** Hoechstens eine Nachricht pro Aufruf und mindestens 30 Sekunden Abstand. */
    Optional<String> tick(List<Config.Timer> timers, long now) {
        Config.Timer due = null;
        long oldest = Long.MAX_VALUE;
        for (Config.Timer timer : timers) {
            if (!timer.active || timer.messages.isEmpty()) {
                states.remove(timer);
                continue;
            }
            State s = states.computeIfAbsent(timer, t -> {
                State fresh = new State();
                fresh.since = now;
                fresh.linesBefore = lines;
                return fresh;
            });
            boolean ready = now - s.since >= Math.max(1, timer.minutes) * 60_000L && lines - s.linesBefore >= timer.minLines;
            if (ready && s.since < oldest) {
                due = timer;
                oldest = s.since;
            }
        }
        if (due == null || lastSent != null && now - lastSent < GAP) return Optional.empty();
        State s = states.get(due);
        String message = due.messages.get(Math.floorMod(s.next++, due.messages.size()));
        s.since = now;
        s.linesBefore = lines;
        lastSent = now;
        return Optional.of(message);
    }
}
