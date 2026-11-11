// Copyright (c) 2026 Light (Alessandro Maule). Tutti i diritti riservati. Software proprietario.
package sentinella;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Una regola: ext vuoto = tutti i file. */
public record Rule(String id, String kind, Severity severity, String title, Set<String> exts, Pattern pattern) {
    public boolean appliesTo(String path) {
        if (exts.isEmpty()) return true;
        int dot = path.lastIndexOf('.');
        return dot >= 0 && exts.contains(path.substring(dot + 1).toLowerCase(Locale.ROOT));
    }
}
