// Copyright (c) 2026 Light (Alessandro Maule). Tutti i diritti riservati. Software proprietario.
package sentinella;

import static sentinella.Harness.check;
import static sentinella.Harness.eq;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;

/** Tutti i segreti sono finti e costruiti a runtime: nel sorgente non compare nessuna stringa che somigli a un token. */
public final class Tests {
    static String aws() { return "AK" + "IA" + "ABCDEFGHIJKLMNOP"; }
    static String gh() { return "gh" + "p_" + "a".repeat(36); }
    static String slack() { return "xo" + "xb-" + "1234567890-abcdefgh"; }
    static String stripe() { return "sk" + "_live_" + "a".repeat(24); }
    static String pem() { return "-----BEGIN " + "RSA PRIVATE KEY-----"; }
    static String cred() { return "pass" + "word = \"" + "valorefinto1" + "\""; }

    static RuleSet rs;
    static Scanner sc;

    public static void main(String[] a) throws Exception {
        rs = RuleSet.loadDefault();
        sc = new Scanner(rs);
        Harness h = new Harness();

        h.test("regole: default caricate e versionate", () -> {
            eq("1.0.0", rs.version(), "versione");
            check(rs.rules().size() >= 8, "numero regole");
        });
        h.test("regole: formato non valido rifiutato", () -> {
            for (String bad : new String[] {
                    "rule X\nkind secret\nseverity high\ntitle t\npattern a",           // manca version
                    "version 1\nrule X\nkind secret\nseverity high\ntitle t",            // manca pattern
                    "version 1\nrule X\nkind k\nseverity alta\ntitle t\npattern a",      // severity
                    "version 1\nrule X\nkind k\nseverity low\ntitle t\npattern (",       // regex rotta
                    "version 1\nrule X\nkind k\nseverity low\ntitle t\npattern a\nrule X\nkind k\nseverity low\ntitle t\npattern a"}) {
                try {
                    RuleSet.parse(bad);
                } catch (IllegalArgumentException e) {
                    continue;
                }
                throw new AssertionError("accettato: " + bad);
            }
        });

        h.test("segreti: ogni regola trova il suo segreto finto e lo oscura", () -> {
            for (String[] c : new String[][] {{"SEC001", aws()}, {"SEC002", gh()}, {"SEC003", pem()},
                    {"SEC004", slack()}, {"SEC005", stripe()}, {"SEC006", cred()}}) {
                List<Finding> fs = scan("v = " + c[1] + "\n", "a.txt");
                check(fs.stream().anyMatch(f -> f.rule().id().equals(c[0])), c[0] + " non rilevato");
                for (Finding f : fs) check(!f.excerpt().equals(c[1]) && f.excerpt().length() < c[1].length(), "excerpt non oscurato " + c[0]);
            }
        });
        h.test("segreti: file pulito, marcatore ignore, CRLF e numero di riga", () -> {
            eq(0, scan("niente da vedere\n", "a.txt").size(), "pulito");
            eq(0, scan(aws() + " // sentinella:ignore\n", "a.txt").size(), "ignore");
            List<Finding> fs = scan("uno\r\ndue\r\n" + aws() + "\r\n", "a.txt");
            eq(1, fs.size(), "uno solo");
            eq(3, fs.get(0).line(), "riga");
        });
        h.test("file: binari, .git e percorsi annidati", () -> {
            Path d = tmp();
            Files.write(d.resolve("b.bin"), (aws() + "\0").getBytes(StandardCharsets.UTF_8));
            Files.createDirectories(d.resolve(".git"));
            Files.writeString(d.resolve(".git/x.txt"), aws());
            Files.createDirectories(d.resolve("sub/dir"));
            Files.writeString(d.resolve("sub/dir/c.txt"), aws());
            List<Finding> fs = sc.scanFiles(d);
            eq(1, fs.size(), "solo il file annidato");
            eq("sub/dir/c.txt", fs.get(0).path(), "percorso relativo con /");
            rm(d);
        });

        h.test("SAST: hash debole in Java e eval in Python, solo sulle estensioni giuste", () -> {
            String md5 = "MessageDigest.getInstance(\"" + "MD5\")";
            check(scan(md5 + ";\n", "A.java").stream().anyMatch(f -> f.rule().id().equals("SAST001")), "SAST001");
            eq(0, scan(md5 + ";\n", "a.txt").size(), "estensione");
            eq(0, scan("MessageDigest.getInstance(\"SHA-256\");\n", "A.java").size(), "sha-256 ok");
            check(scan("x = ev" + "al(s)\n", "a.py").stream().anyMatch(f -> f.rule().id().equals("SAST002")), "SAST002");
        });

        h.test("storia: segreto aggiunto e poi rimosso viene trovato nel commit", () -> {
            Path d = tmp();
            git(d, "init", "-q");
            Path hooks = Files.createDirectories(d.resolve("..hooks-vuoti"));
            git(d, "config", "core.hooksPath", hooks.toString());
            Files.writeString(d.resolve("k.txt"), "ciao\n" + aws() + "\n");
            git(d, "add", "k.txt");
            git(d, "-c", "user.name=t", "-c", "user.email=t@example.invalid", "-c", "commit.gpgsign=false", "commit", "-q", "-m", "a");
            Files.writeString(d.resolve("k.txt"), "ciao\n");
            git(d, "add", "k.txt");
            git(d, "-c", "user.name=t", "-c", "user.email=t@example.invalid", "-c", "commit.gpgsign=false", "commit", "-q", "-m", "b");
            eq(0, sc.scanFiles(d).size(), "file correnti puliti");
            List<Finding> fs = sc.scanHistory(d);
            eq(1, fs.size(), "storia");
            eq("k.txt", fs.get(0).path(), "path");
            eq(2, fs.get(0).line(), "riga nel commit");
            check(fs.get(0).commit() != null && (fs.get(0).commit().length() == 40 || fs.get(0).commit().length() == 64), "hash commit");
            rm(d);
        });
        h.test("storia: cartella senza git da errore", () -> {
            Path d = tmp();
            try {
                sc.scanHistory(d);
                throw new AssertionError("nessun errore");
            } catch (IOException expected) {
                // atteso
            }
            rm(d);
        });

        h.test("rapporti: JSON e SARIF contengono i campi attesi e l'escape e corretto", () -> {
            List<Finding> fs = scan(aws() + "\n", "a\"b.txt");
            String j = Report.json(rs, fs);
            check(j.contains("\"rule\":\"SEC001\"") && j.contains("\"path\":\"a\\\"b.txt\"") && j.contains("\"rulesetVersion\":\"1.0.0\""), j);
            check(!j.contains(aws()), "il segreto non deve comparire");
            String s = Report.sarif(rs, fs);
            check(s.contains("\"version\":\"2.1.0\"") && s.contains("\"ruleId\":\"SEC001\"") && s.contains("\"startLine\":1")
                    && s.contains("\"level\":\"error\"") && s.contains("partialFingerprints"), s);
            check(!s.contains(aws()), "il segreto non deve comparire");
            eq("\"a\\n\\u0001\"", Report.q("a\n\u0001"), "escape");
        });

        h.test("CLI: codici d'uscita e opzioni", () -> {
            Path d = tmp();
            Path out = d.resolve("rep.json");
            Files.writeString(d.resolve("ok.txt"), "tutto bene\n");
            eq(0, Main.run(new String[] {"scan", "--path", d.toString()}), "pulito");
            Files.writeString(d.resolve("s.java"), "MessageDigest.getInstance(\"" + "MD5\");\n");
            eq(1, Main.run(new String[] {"scan", "--path", d.toString()}), "medium blocca di default");
            eq(0, Main.run(new String[] {"scan", "--path", d.toString(), "--fail-on", "high"}), "medium sotto soglia high");
            eq(0, Main.run(new String[] {"scan", "--path", d.toString(), "--fail-on", "none"}), "none");
            Files.writeString(d.resolve("t.txt"), aws() + "\n");
            eq(1, Main.run(new String[] {"scan", "--path", d.toString(), "--fail-on", "high", "--format", "json", "--output", out.toString()}), "high");
            check(Files.readString(out).contains("SEC001"), "output su file");
            eq(2, Main.run(new String[] {"scan", "--path", d.toString(), "--history"}), "history senza git");
            eq(2, Main.run(new String[] {"scan", "--format", "xml"}), "formato");
            eq(2, Main.run(new String[] {"scan", "--fail-on", "alta"}), "soglia");
            eq(2, Main.run(new String[] {"scan", "--path", d.resolve("no").toString()}), "cartella");
            eq(2, Main.run(new String[] {"boh"}), "comando");
            eq(0, Main.run(new String[] {"--help"}), "help");
            eq(0, Main.run(new String[] {"rules"}), "rules");
            rm(d);
        });

        System.exit(h.finish());
    }

    static List<Finding> scan(String content, String name) throws IOException {
        Path d = tmp();
        Path f = d.resolve(name.replace("\"", "_"));
        Files.writeString(f, content);
        List<Finding> fs = sc.scanFiles(d);
        // il nome con virgolette non e valido su Windows: lo si rimpiazza solo per il file e si riscrive il percorso
        List<Finding> out = fs.stream().map(x -> new Finding(x.rule(), name, x.line(), x.commit(), x.excerpt())).toList();
        rm(d);
        return out;
    }

    static Path tmp() throws IOException {
        return Files.createTempDirectory("sentinella-test");
    }

    static void git(Path dir, String... args) throws Exception {
        String[] cmd = new String[args.length + 3];
        cmd[0] = "git";
        cmd[1] = "-C";
        cmd[2] = dir.toString();
        System.arraycopy(args, 0, cmd, 3, args.length);
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        String o = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (p.waitFor() != 0) throw new AssertionError("git " + String.join(" ", args) + ": " + o);
    }

    static void rm(Path d) throws IOException {
        Files.walkFileTree(d, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path f, BasicFileAttributes a) throws IOException {
                f.toFile().setWritable(true);
                Files.delete(f);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path p, IOException e) throws IOException {
                Files.delete(p);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
