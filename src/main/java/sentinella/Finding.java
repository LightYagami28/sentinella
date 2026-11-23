// Copyright (c) 2026 Light (Alessandro Maule). Tutti i diritti riservati. Software proprietario.
package sentinella;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** commit e null per la scansione dei file; excerpt non contiene mai il segreto intero. */
public record Finding(Rule rule, String path, int line, String commit, String excerpt) {
    public String fingerprint() {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(
                    (rule.id() + "|" + path + "|" + line + "|" + commit).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h, 0, 8);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
