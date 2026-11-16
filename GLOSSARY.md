# Glossario

Termini usati in Sentinella e nella sua documentazione.

- **Rilevamento (Finding)**: una corrispondenza: regola, percorso, riga, commit, estratto oscurato e impronta.
- **Regola**: blocco `rule` in `rules/default.rules`: id, gravità, espressione regolare, filtro per estensione.
- **Gravità**: `low`, `medium`, `high`; la soglia `--fail-on` decide se un rilevamento blocca.
- **SAST**: analisi statica del codice; oggi solo per pattern, senza flusso dei dati.
- **SARIF**: formato standard (2.1.0) per i risultati di analisi statica.
- **`sentinella:ignore`**: marcatore da scrivere in una riga per escluderla dalla scansione.
- **SBOM, SCA**: inventario dei componenti e analisi delle vulnerabilità: in roadmap.
- **Nucleo**: la prima versione funzionante (0.1.0): solo ciò che il codice fa oggi; il resto è in ROADMAP.md.
- **Harness di test**: il piccolo programma di prova scritto nel repository (nessuna libreria di test di terzi).
- **Solo JDK**: regola del progetto: nessuna dipendenza di terzi nel codice, solo la libreria standard di Java.
