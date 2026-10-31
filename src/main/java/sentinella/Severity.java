// Copyright (c) 2026 Light (Alessandro Maule). Tutti i diritti riservati. Software proprietario.
package sentinella;

public enum Severity {
    LOW, MEDIUM, HIGH;

    public String sarifLevel() {
        return switch (this) {
            case HIGH -> "error";
            case MEDIUM -> "warning";
            case LOW -> "note";
        };
    }
}
