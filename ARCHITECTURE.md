# Architettura

Pacchetto unico `sentinella`, solo JDK, circa 440 righe in `src/main/java`. Motivazioni in [docs/adr/](docs/adr/README.md) e [docs/architettura.md](docs/architettura.md).

| Classe | Ruolo |
|---|---|
| `Main` | CLI (`scan`, `rules`), opzioni, codici d'uscita 0, 1, 2 |
| `RuleSet`, `Rule`, `Severity` | caricamento e validazione delle regole (`rules/default.rules`, incluse nel jar come `/default.rules`) |
| `Scanner` | cammina i file e legge la storia git (`git log --all -p -U0`), applica le regole riga per riga |
| `Finding` | un rilevamento (regola, percorso, riga, commit, estratto oscurato, impronta) |
| `Report` | scrittura text, JSON (scritto a mano) e SARIF 2.1.0 |

## Flusso
`Main` → `RuleSet.load*` → `Scanner.scanFiles` (e `scanHistory`) → `Report.*` → codice d'uscita.

## Scelte
Una regola è una espressione regolare per riga con filtro per estensione; nessuna rete; nessuna dipendenza. Flusso dei dati e SAST completa sono in ROADMAP.md.

## Test
`src/test/java/sentinella/Tests.java`: harness proprio, lanciato con `./build.sh test`.
