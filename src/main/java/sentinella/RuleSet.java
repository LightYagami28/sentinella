// Copyright (c) 2026 Light (Alessandro Maule). Tutti i diritti riservati. Software proprietario.
package sentinella;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public record RuleSet(String version, List<Rule> rules) {

    public static RuleSet loadDefault() throws IOException {
        return loadResource("/default.rules");
    }

    static RuleSet loadResource(String name) throws IOException {
        try (InputStream in = RuleSet.class.getResourceAsStream(name)) {
            if (in == null) throw new IOException(name + " non trovato nel classpath");
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    public static RuleSet load(Path file) throws IOException {
        return parse(Files.readString(file, StandardCharsets.UTF_8));
    }

    public static RuleSet parse(String text) {
        String version = null;
        List<Rule> rules = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        Map<String, String> cur = null;
        int n = 0;
        for (String raw : text.split("\r?\n", -1)) {
            n++;
            String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#")) continue;
            int sp = line.indexOf(' ');
            if (sp < 0) throw new IllegalArgumentException("riga " + n + ": formato non valido");
            String key = line.substring(0, sp);
            String val = line.substring(sp + 1).strip();
            if (key.equals("version")) {
                version = val;
            } else if (key.equals("rule")) {
                if (cur != null) rules.add(build(cur, ids));
                cur = new LinkedHashMap<>();
                cur.put("id", val);
                cur.put("@line", String.valueOf(n));
            } else if (cur == null) {
                throw new IllegalArgumentException("riga " + n + ": chiave fuori da una regola");
            } else {
                cur.put(key, val);
            }
        }
        if (cur != null) rules.add(build(cur, ids));
        if (version == null) throw new IllegalArgumentException("manca la riga 'version'");
        return new RuleSet(version, List.copyOf(rules));
    }

    private static Rule build(Map<String, String> m, Set<String> ids) {
        String id = m.get("id");
        String at = "regola " + id + " (riga " + m.get("@line") + "): ";
        for (String k : new String[] {"kind", "severity", "title", "pattern"}) {
            if (!m.containsKey(k)) throw new IllegalArgumentException(at + "manca '" + k + "'");
        }
        if (!ids.add(id)) throw new IllegalArgumentException(at + "id duplicato");
        Severity sev;
        try {
            sev = Severity.valueOf(m.get("severity").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(at + "severity non valida");
        }
        Set<String> exts = new HashSet<>();
        String e = m.getOrDefault("ext", "*");
        if (!e.equals("*")) for (String x : e.split(",")) exts.add(x.strip().toLowerCase(Locale.ROOT));
        try {
            return new Rule(id, m.get("kind"), sev, m.get("title"), exts, Pattern.compile(m.get("pattern")));
        } catch (PatternSyntaxException ex) {
            throw new IllegalArgumentException(at + "pattern non valido: " + ex.getDescription());
        }
    }
}
