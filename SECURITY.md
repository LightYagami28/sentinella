# Sicurezza

Sentinella e un prodotto proprietario di Light. Per segnalare una vulnerabilita scrivi al titolare (Light) in privato; non aprire issue pubbliche e non includere segreti reali nella segnalazione.

Principi del codice:
- nessuna libreria di terzi, solo JDK; nessuna rete in esecuzione;
- i segreti trovati non vengono mai scritti per intero nei rapporti (solo i primi 4 caratteri) e il fingerprint non dipende dal valore del segreto;
- nei test i segreti sono finti e costruiti a runtime;
- l'unico processo esterno avviato e `git log` in sola lettura (opzione `--history`).

Limiti noti: vedi `SPEC.md`, sezione Limiti.

## Checklist applicate (2026-11-21)

Data: 2026-11-21. Protocollo: `Sistema riscrittura completa` (riscrittura completa ma non integrale, API e comportamento preservati; HTTPS obbligatorio; OWASP Top 10 2025; NIST CSF 2.0 / SSDF SP 800-218; PR atomiche). Stack: Java 25 LTS, solo JDK, scanner SAST locale senza rete e senza dipendenze di terzi.

### Checklist esaminate

| Checklist | Esito |
|---|---|
| `Checklist sicurezza Java e Kotlin.md` | applicata — dettaglio sotto |
| `Checklist sicurezza database.md` | non applicabile: nessun DBMS, SQL o credenziali DB |
| `Checklist sicurezza codice siti web.md` | non applicabile: nessun server HTTP, endpoint, cookie, CORS o CSRF; il SARIF usa solo lo schema JSON standard |
| `Checklist sicurezza codice C#.md`, `... codice Go.md`, `... libreria PHP.md`, `... Python.md`, `... TypeScript e JavaScript.md`, `... Rust.md`, `... Lua.md`, `... C e C++.md` | non applicabile: nessun codice in queste lingue |
| `Checklist sicurezza PowerShell.md` | applicabile a `build.ps1`: `$ErrorActionPreference = 'Stop'`, argomenti separati, nessun `Invoke-Expression`, nessun segreto |
| `Checklist sicurezza Shell e Bash.md` | applicabile a `build.sh`: `set -Eeuo pipefail`, percorso risolto, argomenti separati, nessun `eval`/`source` |
| `Checklist sicurezza CI CD e container.md` | non applicabile al codice: workflow CI rimossi dai repo privati su richiesta, nessun container; Sentinella è il controllo di scansione locale |
| `security_rules_max.txt` | applicata — regole A–G |

### Dettaglio — Java e Kotlin

**1. Build e dipendenze.** JDK 25 LTS con `--release 25`; zero dipendenze di terzi, quindi lockfile/SBOM/dependency-check non applicabili. SAST: `javac -Xlint:all -Werror` e le regole del prodotto (`default.rules`, incl. SAST001 per hash debole). SpotBugs/Checkstyle non applicabili (zero librerie). Nessuna soppressione.

**2. Validazione e injection.** Opzioni CLI con valori obbligatori e allowlist (`format`, `fail-on`), root normalizzata e verificata (`validaRoot`), file singolo richiesto sotto la radice (`scanFile`), limite 1 MB e rilevamento binari, parsing delle regole con campi obbligatori e pattern compilati con gestione `PatternSyntaxException`. I pattern sono definite dal prodotto, non interpolate da input utente in query. SQL parametrizzato, colonne dinamiche e deserializzazione: non applicabili — nessun DB e nessun `ObjectInputStream`.

**3. Autenticazione e autorizzazione.** Spring Security, ruoli, BCrypt, MFA, sessioni, CSRF/CORS: non applicabili — CLI locale monoutente. Il file di regole è configurazione fidata dell'operatore; un pattern non valido fa fallire la scansione (fail-closed).

**4. Crittografia, log e risorse.** SHA-256 per il fingerprint dei rilevamenti; MD5/SHA-1 compaiono solo come *pattern di regola* da rilevare (`rules/default.rules`) e come stringhe finto-segreto nei test, mai come algoritmo usato. Il segreto è troncato a 4 caratteri nell'excerpt (`Scanner.excerpt`) e il fingerprint non dipende dal suo valore; escaping JSON/SARIF per contesto (`Report.q`). Unico processo esterno: `git log` in sola lettura con `ProcessBuilder` e argomenti separati; nessun `Runtime.exec`. Log tecnici a livello `FINE`; nessun segreto nei log. `try-with-resources` per stream.

**5. JVM e container.** JDK 25 LTS; JMX/debug non attivi. Container non applicabile (CLI locale). Test: 19 prove, inclusi casi negativi, opzioni mancanti e formati; zero test saltati.

### Regole trasversali obbligatorie

- **HTTPS:** nessun URL di rete nel codice; lo schema SARIF è un URI di identificazione (`json.schemastore.org`), non una richiesta. Zero `http://` nei sorgenti.
- **OWASP Top 10 2025:** A01/A02/A03/A07 non applicabili (locale, zero dipendenze, zero auth); A04 coperto da SHA-256; A05 coperto da validazione input e escaping output; A06 coperto da limiti di dimensione e root check; A08 coperto da integrità del fingerprint; A09 coperto da redazione dei segreti nei rapporti; A10 coperto da errori generici e codici d'uscita.
- **OWASP LLM Top 10 2025:** non applicabile — nessun LLM/GenAI/RAG.
- **NIST CSF 2.0 / SSDF:** secure-by-design (nessuna rete, nessun segreto nei rapporti), limiti in `SPEC.md`, build riproducibile.
- **ZERO errori, warning, soppressioni:** build con `-Xlint:all -Werror`; il marcatore `sentinella:ignore` è una funzionalità del prodotto per escludere righe scansionate, non una soppressione di warning di compilazione.
- **Commit atomici:** firmati GPG come Light Yagami, senza tracce di AI; workflow non aggiunti.

### Approfondimento avanzato

Voci di processo documentate in `SPEC.md`; non introducono codice aggiuntivo. La gestione segreti del prodotto è il suo scopo stesso (redazione nei rapporti e nei test).

### Verifica (2026-11-21)

Comando: `powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1 test` (javac 25.0.5, `--release 25 -Xlint:all -Werror`).
Esito: `19 test, 0 falliti`; `EXIT=0`. Warning: 0. Soppressioni: 0.
Comando aggiuntivo: `bash -n build.sh` → `BASH_N_EXIT=0`. `bash build.sh test` non verificato in questo ambiente (bash WSL: solo `javac.exe`); verifica ufficiale via `build.ps1`.
