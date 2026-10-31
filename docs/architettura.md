# Architettura

Pacchetto unico `sentinella` (`src/main/java/sentinella`):

| Classe | Ruolo |
|---|---|
| `Main` | CLI, parsing opzioni, codici d'uscita |
| `RuleSet`, `Rule`, `Severity` | caricamento e validazione delle regole (`rules/default.rules`, inclusa nel jar come `/default.rules`) |
| `Scanner` | cammina i file e legge la storia git (`git log --all -p -U0`), applica le regole riga per riga |
| `Finding` | un rilevamento (regola, percorso, riga, commit, estratto oscurato, fingerprint) |
| `Report` | scrittura text, JSON e SARIF 2.1.0 (JSON scritto a mano) |

Flusso: `Main` -> `RuleSet.load*` -> `Scanner.scanFiles` (+ `scanHistory`) -> `Report.*` -> codice d'uscita.

Scelte: una regola e un'espressione regolare per riga (con filtro per estensione); nessuna rete; nessuna dipendenza. Il flusso dei dati (taint) e la SAST completa sono in roadmap (vedi `SPEC.md`).
