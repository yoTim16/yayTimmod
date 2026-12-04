package de.modhelfer;

import java.util.*;
import java.util.function.IntPredicate;

/** Merkt sich gedrueckte Tasten, damit jeder Druck nur einmal zaehlt. Reines Java. */
final class Hotkeys {
    private static final long CONFIRM_MILLIS = 3000;
    private final Set<Integer> held = new HashSet<>();
    private String waiting;
    private long waitingSince;

    /** Gibt die Tasten zurueck, die gerade neu gedrueckt wurden. allowed = false, solange ein Menue offen ist. */
    List<Integer> poll(Collection<Integer> bound, IntPredicate isDown, boolean allowed) {
        Set<Integer> down = new LinkedHashSet<>();
        for (int key : bound) {
            if (key > 0 && isDown.test(key)) down.add(key);
        }
        List<Integer> pressed = new ArrayList<>();
        if (allowed) {
            for (int key : down) {
                if (!held.contains(key)) pressed.add(key);
            }
        }
        held.clear();
        held.addAll(down);
        return pressed;
    }

    /** true beim zweiten Aufruf mit derselben Aktion innerhalb von 3 Sekunden. */
    boolean confirm(String action, long now) {
        if (action.equals(waiting) && now - waitingSince <= CONFIRM_MILLIS) {
            waiting = null;
            return true;
        }
        waiting = action;
        waitingSince = now;
        return false;
    }
}
