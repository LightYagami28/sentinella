# SPEC - Sentinella 0.1.0

## Scopo
Sicurezza del codice proprietaria di Light. Questo primo nucleo copre: scanner di segreti su file e storia git, regole versionate, rapporti JSON/SARIF, codice d'uscita bloccante e una prima regola SAST semplice.

## Funzionalita presenti
- `sentinella scan`: scansiona la cartella (`--path`), opzionalmente tutta la storia (`--history`).
- `sentinella rules`: elenca le regole.
- Formati: `text`, `json`, `sarif` (2.1.0); `--output FILE`.
- Blocco: `--fail-on low|medium|high|none` (default `low`).
- Marcatore `sentinella:ignore` nella riga per escluderla (sia nei file sia nelle righe della storia).

## Architettura
Vedi `docs/architettura.md`. Un solo pacchetto Java, solo JDK, nessuna rete.

## Formato delle regole (`sentinella-rules`)
File di testo UTF-8. `#` commento. Prima una riga `version X.Y.Z`, poi blocchi:
```
rule ID
kind secret|sast
severity low|medium|high
title Testo
ext *            (oppure estensioni separate da virgola, es. java,py)
pattern <espressione regolare java.util.regex, applicata a ogni riga>
```
Obbligatori: `kind`, `severity`, `title`, `pattern`. `ext` ha default `*`. Id duplicati, severity errata e regex non valide fanno fallire il caricamento (codice 2). Le regole incluse stanno in `rules/default.rules` e vengono impacchettate nel jar; `--rules FILE` le sostituisce.

Regole 1.0.0: SEC001 chiave AWS, SEC002 token GitHub, SEC003 chiave privata, SEC004 token Slack, SEC005 chiave Stripe live, SEC006 credenziale assegnata in chiaro, SAST001 hash debole MD5/SHA-1 in Java, SAST002 eval/exec in Python.

## Modello dati: rilevamento
`rule`, `kind`, `severity`, `title`, `path` (relativo, con `/`), `line`, `commit` (null per i file), `excerpt` (segreto oscurato: primi 4 caratteri + `***`; per SAST il testo trovato), `fingerprint` (SHA-256 troncato a 16 esadecimali di regola|percorso|riga|commit; non dipende dal segreto).

JSON: `{"tool","version","rulesetVersion","findings":[...]}`. SARIF: una run, `tool.driver.rules` con tutte le regole, un `result` per rilevamento con `partialFingerprints["sentinella/v1"]` e, per la storia, `properties.commit`.

## Codici d'uscita
0 nessun rilevamento a/sopra soglia; 1 almeno un rilevamento a/sopra soglia (blocca); 2 errore d'uso o di esecuzione (opzione errata, regole non valide, git assente con `--history`).

## Interfacce
Solo CLI (`--help`). Esecuzione: `java -jar out/sentinella.jar scan ...`.

## Stack
JDK 25.0.5 LTS (Temurin), solo libreria standard; build con `javac`/`jar`. Unico programma esterno: `git` (solo con `--history`). CI: GitHub Actions, azioni fissate per SHA (checkout v7.0.1, setup-java v6.1.0).

## Sicurezza
Segreti oscurati nei rapporti; nessuna rete; processi esterni solo `git log`; file > 1 MB e binari (byte NUL nei primi 8000) saltati; symlink non seguiti; cartelle `.git` e `node_modules` saltate. Vedi `SECURITY.md`.

## Limiti noti
- Regole a riga singola: niente segreti spezzati su piu righe (salvo l'intestazione della chiave privata), niente analisi di entropia, niente decodifica base64.
- La SAST e solo di pattern, senza analisi del flusso dei dati: possibili falsi positivi e negativi.
- La storia e letta via `git log -p`: le righe aggiunte da commit di merge senza modifiche proprie non compaiono; file binari ignorati; nessuna baseline dei rilevamenti gia noti (si usa `sentinella:ignore`).
- Codifiche diverse da UTF-8 sono lette come UTF-8 con sostituzione.
- Non ancora presenti: SCA/SBOM, controlli crittografici, fuzzing, flusso CRA, integrazione con Trama/Vaglio/Cantiere/Bastione, vault Obsidian.

## Roadmap verso il README
1. Baseline e soppressioni per fingerprint; entropia; regole multi-riga.
2. `sentinella-motore`: parser per Java, Python, PowerShell, shell, JSON/TOML/YAML e analisi del flusso dei dati.
3. `sentinella-componenti`: inventario, SBOM firmata, database vulnerabilita da NVD.
4. `sentinella-crypto`, `sentinella-fuzz`, `sentinella-segnalazioni` (CRA 24/72 h).
5. Integrazioni: blocco pre-commit in Trama, risultati in Vaglio, controllo obbligatorio in Cantiere, prove per Bastione.
