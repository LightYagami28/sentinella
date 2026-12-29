// Copyright (c) 2026 Light (Alessandro Maule). Tutti i diritti riservati. Software proprietario.
package sentinella;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    private Main() {}

    static final String HELP = """
            Sentinella %s - scanner di segreti e SAST

            Uso:
              sentinella scan [opzioni]     scansiona file (e storia git) e stampa il rapporto
              sentinella rules [--rules F]  elenca le regole attive
              sentinella --help | --version

            Opzioni di scan:
              --path DIR       cartella da scansionare (default: .)
              --file FILE      scansiona solo FILE sotto --path (per hook pre-commit)
              --history        scansiona anche tutti i commit di tutti i rami (serve git)
              --rules FILE     file di regole al posto di quelle incluse
              --format F       text (default) | json | sarif
              --output FILE    scrive il rapporto su FILE invece che su stdout
              --fail-on L      low (default) | medium | high | none: soglia che fa uscire con codice 1

            Codici d'uscita: 0 nessun rilevamento sopra soglia, 1 rilevamenti bloccanti, 2 errore.
            Per ignorare una riga scrivi nella riga il marcatore: sentinella:ignore
            """.formatted(Report.VERSION);

    public static void main(String[] args) {
        System.exit(run(args));
    }

    static int run(String[] args) {
        try {
            if (args.length == 0 || args[0].equals("--help") || args[0].equals("-h")) {
                System.out.print(HELP);
                return args.length == 0 ? 2 : 0;
            }
            if (args[0].equals("--version")) {
                System.out.println("sentinella " + Report.VERSION);
                return 0;
            }
            if (!args[0].equals("scan") && !args[0].equals("rules")) {
                throw new IllegalArgumentException("comando sconosciuto: " + args[0]);
            }
            Options opts = parseOptions(args);
            RuleSet rs = opts.rulesFile == null ? RuleSet.loadDefault() : RuleSet.load(opts.rulesFile);
            if (args[0].equals("rules")) {
                printRules(rs);
                return 0;
            }
            validate(opts);
            return executeScan(rs, opts);
        } catch (IllegalArgumentException | IOException | InterruptedException e) {
            LOGGER.log(Level.FINE, "errore", e);
            System.err.println("errore: " + e.getMessage());
            return 2;
        }
    }

    record Options(Path path, Path rulesFile, Path output, Path singleFile, String format, String failOn, boolean history) {}

    private static Options parseOptions(String[] args) {
        Path path = Path.of(".");
        Path rulesFile = null, output = null, singleFile = null;
        String format = "text", failOn = "low";
        boolean history = false;
        for (int i = 1; i < args.length; i++) {
            switch (args[i]) {
                case "--path" -> path = Path.of(val(args, ++i));
                case "--file" -> singleFile = Path.of(val(args, ++i));
                case "--rules" -> rulesFile = Path.of(val(args, ++i));
                case "--output" -> output = Path.of(val(args, ++i));
                case "--format" -> format = val(args, ++i);
                case "--fail-on" -> failOn = val(args, ++i);
                case "--history" -> history = true;
                default -> throw new IllegalArgumentException("opzione sconosciuta: " + args[i]);
            }
        }
        return new Options(path, rulesFile, output, singleFile, format, failOn, history);
    }

    private static void printRules(RuleSet rs) {
        System.out.println("ruleset " + rs.version());
        for (Rule r : rs.rules()) {
            System.out.println(r.id() + " [" + r.severity().name().toLowerCase(Locale.ROOT) + "] " + r.kind() + " - " + r.title());
        }
    }

    private static void validate(Options opts) {
        if (!List.of("text", "json", "sarif").contains(opts.format)) {
            throw new IllegalArgumentException("formato non valido: " + opts.format);
        }
        if (!opts.failOn.equals("none") && !List.of("low", "medium", "high").contains(opts.failOn)) {
            throw new IllegalArgumentException("soglia non valida: " + opts.failOn);
        }
        if (!Files.isDirectory(opts.path)) {
            throw new IllegalArgumentException("cartella inesistente: " + opts.path);
        }
        if (opts.singleFile != null && opts.history) {
            throw new IllegalArgumentException("--file e --history non sono compatibili");
        }
    }

    private static int executeScan(RuleSet rs, Options opts) throws IOException, InterruptedException {
        Severity min = opts.failOn.equals("none") ? null : Severity.valueOf(opts.failOn.toUpperCase(Locale.ROOT));
        Scanner sc = new Scanner(rs);
        List<Finding> fs = new ArrayList<>(opts.singleFile == null ? sc.scanFiles(opts.path) : sc.scanFile(opts.path, opts.singleFile));
        if (opts.history) {
            fs.addAll(sc.scanHistory(opts.path));
        }
        String rep = formatReport(opts.format, rs, fs);
        if (opts.output == null) {
            System.out.print(rep);
        } else {
            Files.writeString(opts.output, rep, StandardCharsets.UTF_8);
            System.err.println(fs.size() + " rilevamenti, rapporto in " + opts.output);
        }
        return min != null && fs.stream().anyMatch(f -> f.rule().severity().compareTo(min) >= 0) ? 1 : 0;
    }

    private static String formatReport(String format, RuleSet rs, List<Finding> fs) {
        return switch (format) {
            case "json" -> Report.json(rs, fs);
            case "sarif" -> Report.sarif(rs, fs);
            default -> Report.text(fs);
        };
    }

    private static String val(String[] a, int i) {
        if (i >= a.length) throw new IllegalArgumentException("manca il valore dell'opzione " + a[i - 1]);
        return a[i];
    }
}
