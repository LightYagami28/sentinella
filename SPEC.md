# SPEC: Sentinella (nucleo v0.1.0)

## Obiettivo

Il nucleo di Sentinella è finito quando una CLI senza dipendenze di terzi cerca
segreti nei file e in tutta la storia git con regole versionate, produce
rapporti text, JSON e SARIF 2.1.0 con i segreti oscurati e blocca con un codice
d'uscita, con coverage 100%, SonarCloud A/A/A, zero avvisi in compilazione e
test. SCA, SBOM, controlli crittografici, fuzzing e integrazioni sono nella
roadmap.

## Stato attuale verificato

Letto dai file e provato il 2026-11-11, ramo `main`. Software proprietario
(`LICENSE`), solo JDK, nessuna rete.

| Funzione | Classe | Sorgente |
| --- | --- | --- |
| CLI e codici d'uscita | `Main` | `src/main/java/sentinella/Main.java` |
| Scansione di file e storia (`git log -p`) | `Scanner` | `src/main/java/sentinella/Scanner.java` |
| Caricamento e validazione delle regole | `RuleSet`, `Rule` | `RuleSet.java`, `Rule.java` |
| Rilevamento e severità | `Finding`, `Severity` | `Finding.java`, `Severity.java` |
| Rapporti text, JSON, SARIF | `Report` | `Report.java` |
| Test con harness proprio (10 test) | `Harness`, `Tests` | `src/test/java/sentinella/` |
| Regole 1.0.0 (6 segreti, 2 SAST) | - | `rules/default.rules` |

Versioni lette dai file:

| Componente | Versione | File |
| --- | --- | --- |
| Java | 25 LTS (`--release 25`, Temurin in CI) | `build.sh`, `ci.yml` |
| actions/checkout | v7.0.1 (SHA) | `.github/workflows/ci.yml` |
| actions/setup-java | v6.2.0 (SHA) | `.github/workflows/ci.yml` |
| SonarSource/sonarqube-scan-action | v8.4.1 (SHA) | `.github/workflows/ci.yml` |
| Insieme di regole | 1.0.0 | `rules/default.rules` |

Esito del 2026-11-11 con JDK 25.0.5: `./build.sh test` compila con `-Xlint:all
-Werror` e riporta «10 test, 0 falliti»; `./build.sh build` crea
`out/sentinella.jar`; `java -jar out/sentinella.jar scan --history` sul repo
stesso riporta «0 rilevamenti». Il codice conta 667 righe tra `src/main` e
`src/test`. Coverage misurata in locale con JaCoCo 0.8.16 sui 10 test: righe
92,8% (207 su 223), rami 83,0% (142 su 171), istruzioni 91,6% (1477 su 1612). Il
100% richiesto non è raggiunto; la CI non misura la coverage.

CI: job `ci` su Linux, Windows e macOS (test, build, auto-scansione con storia)
e job `SonarCloud`.

Incongruenze trovate:

- Il vecchio SPEC indicava `actions/setup-java` v6.1.0; il workflow ha v6.2.0.
- `sonar-project.properties` non importa un report di coverage: la coverage
  Sonar resta vuota.

## Architettura

Un solo pacchetto `sentinella`, solo JDK. Dipendenze: `Main -> Scanner ->
RuleSet, Rule, Finding` e `Main -> Report`. Unico programma esterno: `git` (solo
con `--history`). Dettagli in [docs/architettura.md](docs/architettura.md).

### Formato delle regole (`sentinella-rules`)

File UTF-8; `#` commento. Prima una riga `version X.Y.Z`, poi blocchi `rule ID`,
`kind secret|sast`, `severity low|medium|high`, `title Testo`, `ext` (default
`*`, oppure estensioni separate da virgola) e `pattern` (espressione
`java.util.regex` applicata a ogni riga). Obbligatori: `kind`, `severity`,
`title`, `pattern`. Id duplicati, severity errata e regex non valide fanno
fallire il caricamento (codice 2). Le regole incluse sono nel jar; `--rules
FILE` le sostituisce.

Regole 1.0.0: SEC001 chiave AWS, SEC002 token GitHub, SEC003 chiave privata,
SEC004 token Slack, SEC005 chiave Stripe live, SEC006 credenziale assegnata in
chiaro, SAST001 hash debole MD5/SHA-1 in Java, SAST002 eval/exec in Python.

### Modello dei dati: rilevamento

`rule`, `kind`, `severity`, `title`, `path` (relativo, con `/`), `line`,
`commit` (null per i file), `excerpt` (segreto oscurato: primi 4 caratteri più
`***`; per SAST il testo trovato), `fingerprint` (SHA-256 troncato a 16
esadecimali di regola, percorso, riga e commit; non dipende dal segreto).

JSON: `{"tool","version","rulesetVersion","findings":[...]}`. SARIF: una run,
`tool.driver.rules` con tutte le regole, un `result` per rilevamento con
`partialFingerprints["sentinella/v1"]` e, per la storia, `properties.commit`.

### Interfacce

- `sentinella scan [--path DIR] [--history] [--rules FILE] [--format
  text|json|sarif] [--output FILE] [--fail-on low|medium|high|none]` (soglia
  predefinita `low`).
- `sentinella rules [--rules FILE]`: elenca le regole attive.
- Marcatore `sentinella:ignore` nella riga per escluderla (file e storia).
- Codici d'uscita: 0 nessun rilevamento a o sopra soglia; 1 almeno un
  rilevamento a o sopra soglia; 2 errore d'uso o di esecuzione (opzione errata,
  regole non valide, `git` assente con `--history`).

## Requisiti funzionali

1. Rileva i segreti delle regole SEC001-SEC006 nei file. Accettazione: i test in
   `Tests.java` per file e regole passano.
2. Rileva i segreti anche nella storia di tutti i rami. Accettazione: il test
   sulla storia passa e `scan --history` sul repo riporta 0 rilevamenti.
3. Il segreto non compare mai in chiaro nei rapporti. Accettazione: il test
   sull'oscuramento passa (primi 4 caratteri più `***`).
4. Rapporti text, JSON e SARIF 2.1.0 validi. Accettazione: i test dei formati
   passano; il SARIF ha `partialFingerprints`.
5. Soglia bloccante `--fail-on`. Accettazione: i test sui codici d'uscita 0, 1 e
   2 passano.
6. Regole non valide rifiutate. Accettazione: id duplicati, severity errata e
   regex non valide danno codice 2.
7. Si salta ciò che non va letto. Accettazione: file oltre 1 MB, binari (byte
   NUL nei primi 8000), symlink, `.git` e `node_modules` non sono scansionati.

## Requisiti non funzionali

- Sicurezza: nessuna rete; processi esterni solo `git log`; segreti oscurati nei
  rapporti; azioni di CI fissate per SHA. Segnalazioni: `SECURITY.md`.
- Prestazioni: file oltre 1 MB saltati; misure su repository grandi da fare (da
  confermare).
- Accessibilità: non applicabile (CLI).
- Privacy: il rapporto non contiene segreti completi; l'impronta non dipende dal
  segreto.
- Qualità: coverage 100%, SonarCloud A/A/A con hotspot A, zero avvisi
  (`-Xlint:all -Werror`), nessuna libreria di terzi, JDK all'ultima LTS.

## Limiti noti

- Regole a riga singola: niente segreti spezzati su più righe (salvo
  l'intestazione della chiave privata), niente entropia, niente base64.
- La SAST è solo di pattern, senza flusso dei dati: possibili falsi positivi e
  negativi.
- La storia è letta con `git log -p`: le righe di commit di merge senza
  modifiche proprie non compaiono; file binari ignorati; nessuna baseline (si
  usa `sentinella:ignore`).
- Codifiche diverse da UTF-8 sono lette come UTF-8 con sostituzione.

## Roadmap

1. Misurare la coverage in CI con uno strumento accettato (vedi decisioni
   aperte) e portarla al 100% (oggi 92,8% di righe).
2. Baseline e soppressioni per impronta; entropia; regole multi-riga.
3. `sentinella-motore`: parser per Java, Python, PowerShell, shell, JSON, TOML,
   YAML e flusso dei dati.
4. `sentinella-componenti`: inventario, SBOM firmata, database vulnerabilità da
   NVD.
5. `sentinella-crypto`, `sentinella-fuzz`, `sentinella-segnalazioni` (CRA 24/72
   h).
6. Integrazioni: blocco pre-commit in Trama, risultati in Vaglio, controllo
   obbligatorio in Cantiere, prove per Bastione.

## Fuori ambito

- Correzione automatica dei segreti trovati e rotazione delle credenziali.
- Scansione di rete o di servizi esterni.
- Librerie di terzi nel nucleo.

## Decisioni aperte per il proprietario

- Se misurare la coverage in CI con JaCoCo, come fanno cantiere e bastione
  (strumento scaricato in CI, non nel codice), dato che la regola «solo JDK»
  vale per il codice.
- Se importare un report di coverage in Sonar.
- Ordine delle integrazioni con Trama, Vaglio, Cantiere e Bastione.

## Come verificare

```bash
./build.sh test
./build.sh build
java -jar out/sentinella.jar scan --history
java -jar out/sentinella.jar rules
```

Su Windows: `build.ps1`.
