// Copyright (c) 2026 Light (Alessandro Maule). Tutti i diritti riservati. Software proprietario.
package sentinella;

import java.util.List;
import java.util.Locale;

public final class Report {
    public static final String VERSION = "0.1.0";

    private Report() {}

    public static String text(List<Finding> fs) {
        StringBuilder sb = new StringBuilder();
        for (Finding f : fs) {
            sb.append(f.path()).append(':').append(f.line()).append(": [").append(f.rule().severity().name().toLowerCase(Locale.ROOT))
                    .append("] ").append(f.rule().id()).append(' ').append(f.rule().title());
            if (f.commit() != null) sb.append(" (commit ").append(f.commit(), 0, Math.min(8, f.commit().length())).append(')');
            sb.append(" -> ").append(f.excerpt()).append('\n');
        }
        return sb.append(fs.size()).append(" rilevamenti\n").toString();
    }

    public static String json(RuleSet rs, List<Finding> fs) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"tool\":\"sentinella\",\"version\":").append(q(VERSION))
                .append(",\"rulesetVersion\":").append(q(rs.version())).append(",\"findings\":[");
        for (int i = 0; i < fs.size(); i++) {
            Finding f = fs.get(i);
            if (i > 0) sb.append(',');
            sb.append("{\"rule\":").append(q(f.rule().id())).append(",\"kind\":").append(q(f.rule().kind()))
                    .append(",\"severity\":").append(q(f.rule().severity().name().toLowerCase(Locale.ROOT)))
                    .append(",\"title\":").append(q(f.rule().title())).append(",\"path\":").append(q(f.path()))
                    .append(",\"line\":").append(f.line()).append(",\"commit\":")
                    .append(f.commit() == null ? "null" : q(f.commit()))
                    .append(",\"excerpt\":").append(q(f.excerpt())).append(",\"fingerprint\":")
                    .append(q(f.fingerprint())).append('}');
        }
        return sb.append("]}\n").toString();
    }

    /** SARIF 2.1.0. */
    public static String sarif(RuleSet rs, List<Finding> fs) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"$schema\":\"https://json.schemastore.org/sarif-2.1.0.json\",\"version\":\"2.1.0\",\"runs\":[{")
                .append("\"tool\":{\"driver\":{\"name\":\"sentinella\",\"version\":").append(q(VERSION))
                .append(",\"properties\":{\"rulesetVersion\":").append(q(rs.version())).append("},\"rules\":[");
        List<Rule> rl = rs.rules();
        for (int i = 0; i < rl.size(); i++) {
            Rule r = rl.get(i);
            if (i > 0) sb.append(',');
            sb.append("{\"id\":").append(q(r.id())).append(",\"shortDescription\":{\"text\":").append(q(r.title()))
                    .append("},\"defaultConfiguration\":{\"level\":").append(q(r.severity().sarifLevel())).append("}}");
        }
        sb.append("]}},\"results\":[");
        for (int i = 0; i < fs.size(); i++) {
            Finding f = fs.get(i);
            if (i > 0) sb.append(',');
            sb.append("{\"ruleId\":").append(q(f.rule().id())).append(",\"level\":").append(q(f.rule().severity().sarifLevel()))
                    .append(",\"message\":{\"text\":").append(q(f.rule().title() + ": " + f.excerpt())).append("},")
                    .append("\"locations\":[{\"physicalLocation\":{\"artifactLocation\":{\"uri\":").append(q(f.path()))
                    .append("},\"region\":{\"startLine\":").append(Math.max(1, f.line())).append("}}}],")
                    .append("\"partialFingerprints\":{\"sentinella/v1\":").append(q(f.fingerprint())).append("}");
            if (f.commit() != null) sb.append(",\"properties\":{\"commit\":").append(q(f.commit())).append('}');
            sb.append('}');
        }
        return sb.append("]}]}\n").toString();
    }

    static String q(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.append('"').toString();
    }
}
