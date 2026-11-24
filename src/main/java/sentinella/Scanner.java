// Copyright (c) 2026 Light (Alessandro Maule). Tutti i diritti riservati. Software proprietario.
package sentinella;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Scanner {
    private static final Logger LOGGER = Logger.getLogger(Scanner.class.getName());
    static final long MAX_BYTES = 1_000_000;
    static final Set<String> SKIP_DIRS = Set.of(".git", "node_modules");
    static final String IGNORE_MARK = "sentinella:ignore";
    private static final Pattern HUNK_NEW = Pattern.compile("\\+(\\d+)");

    private final RuleSet rules;

    public Scanner(RuleSet rules) {
        this.rules = Objects.requireNonNull(rules, "rules");
    }

    /** Scansiona i file correnti sotto root (symlink non seguiti, binari e file > 1 MB saltati). */
    public List<Finding> scanFiles(Path root) throws IOException {
        Path radice = validaRoot(root);
        List<Finding> out = new ArrayList<>();
        Files.walkFileTree(radice, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path d, BasicFileAttributes a) {
                return !d.equals(radice) && SKIP_DIRS.contains(d.getFileName().toString())
                        ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path f, BasicFileAttributes a) throws IOException {
                if (!a.isRegularFile() || a.size() > MAX_BYTES) return FileVisitResult.CONTINUE;
                scansionaFile(f, radice.relativize(f).toString().replace('\\', '/'), out);
                return FileVisitResult.CONTINUE;
            }
        });
        return out;
    }

    /**
     * Scansiona un singolo file sotto root, con lo stesso percorso relativo e le stesse regole di
     * {@link #scanFiles(Path)}. Serve agli hook pre-commit, che ricevono i soli file modificati.
     */
    public List<Finding> scanFile(Path root, Path file) throws IOException {
        Path radice = validaRoot(root);
        Path f = Objects.requireNonNull(file, "file").toAbsolutePath().normalize();
        if (!f.startsWith(radice)) throw new IllegalArgumentException("il file non è sotto la radice: " + file);
        if (!Files.isRegularFile(f)) throw new IllegalArgumentException("non è un file: " + file);
        Path reale = f.toRealPath();
        Path radiceReale = radice.toRealPath();
        if (!reale.startsWith(radiceReale)) throw new IllegalArgumentException("il file non è sotto la radice: " + file);
        List<Finding> out = new ArrayList<>();
        scansionaFile(reale, radiceReale.relativize(reale).toString().replace('\\', '/'), out);
        return out;
    }

    private static Path validaRoot(Path root) {
        Path r = Objects.requireNonNull(root, "root").toAbsolutePath().normalize();
        if (!Files.isDirectory(r)) throw new IllegalArgumentException("la radice non è una cartella: " + root);
        return r;
    }

    /** Applica le regole a un file: salta i binari e divide il contenuto in righe numerate da 1. */
    private void scansionaFile(Path f, String rel, List<Finding> out) throws IOException {
        byte[] b = Files.readAllBytes(f);
        for (int i = 0, n = Math.min(b.length, 8000); i < n; i++) {
            if (b[i] == 0) return;
        }
        int ln = 0;
        for (String line : new String(b, StandardCharsets.UTF_8).split("\r?\n", -1)) {
            scanLine(rel, ++ln, null, line, out);
        }
    }

    /** Scansiona le righe aggiunte in tutti i commit di tutti i rami (richiede il comando git). */
    public List<Finding> scanHistory(Path repo) throws IOException, InterruptedException {
        Process p = new ProcessBuilder("git", "-C", repo.toString(), "-c", "core.quotepath=false", "log", "--all",
                "-p", "-U0", "--no-color", "--no-ext-diff", "--format=@@commit %H")
                .redirectErrorStream(true).start();
        List<Finding> out = new ArrayList<>();
        List<String> tail = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
            leggiLog(r, out, tail);
        }
        if (p.waitFor() != 0) throw new IOException("git log fallito: " + String.join(" | ", tail));
        return out;
    }

    /** Legge l'output di "git log -p" e accumula i rilevamenti sulle righe aggiunte; tail tiene le ultime righe. */
    void leggiLog(BufferedReader r, List<Finding> out, List<String> tail) throws IOException {
        String commit = null, file = null;
        int ln = 0;
        for (String l; (l = r.readLine()) != null; ) {
            if (tail.size() >= 5) tail.remove(0);
            tail.add(l);
            if (l.startsWith("@@commit ")) {
                commit = l.substring(9);
                file = null;
            } else if (l.startsWith("+++ ")) {
                file = l.startsWith("+++ b/") ? l.substring(6) : null;
            } else if (l.startsWith("@@ ")) {
                ln = hunkStart(l);
            } else if (l.startsWith("+") && file != null) {
                scanLine(file, ln++, commit, l.substring(1), out);
            }
        }
    }

    /** Prima riga nuova di un'intestazione "@@ -a,b +c,d @@"; 0 se manca. */
    static int hunkStart(String header) {
        Matcher m = HUNK_NEW.matcher(header);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    void scanLine(String path, int lineNo, String commit, String line, List<Finding> out) {
        if (line.contains(IGNORE_MARK)) return;
        for (Rule r : rules.rules()) {
            if (!r.appliesTo(path)) continue;
            Matcher m = r.pattern().matcher(line);
            if (m.find()) out.add(new Finding(r, path, lineNo, commit, excerpt(r, m.group())));
        }
    }

    // Il segreto non finisce mai per intero nei rapporti.
    private static String excerpt(Rule r, String match) {
        if (!r.kind().equals("secret")) return match.strip();
        return match.length() <= 8 ? "***" : match.substring(0, 4) + "***";
    }
}
