---
repo: LightYagami28/sentinella
tags: [roadmap]
---
# Roadmap

## Obiettivo
Sistema proprietario di sicurezza del codice di Light, che sostituisce Snyk, la scansione dei segreti e CodeQL, senza librerie di terzi.

Stato: 0.1.0 (primo nucleo funzionante). La fonte di dettaglio è la sezione «Roadmap» di [SPEC.md](SPEC.md), riletta e confrontata con il codice il 2026-11-21; questo file ne è la vista corta.

## Fatto recente
- `scanFile(root, file)` e opzione CLI `--file`: scansione di un singolo file con validazione della radice e del percorso, pronta per il blocco pre-commit in Trama.
- Scanner di segreti su file e storia git, regole versionate, rapporti JSON e SARIF, codice d'uscita bloccante e due regole SAST semplici (hash debole in Java, eval/exec in Python).

## In corso
- Nessuna PR aperta.
- Copertura al 100%: oggi 92,8% delle righe secondo SPEC.md, misurata in locale con JaCoCo.

## Prossimi passi
1. Portare la copertura al 100%.
2. Baseline e soppressioni per impronta; entropia; regole su più righe.
3. `sentinella-motore`: parser per Java, Python, PowerShell, shell, JSON, TOML, YAML e flusso dei dati.
4. `sentinella-componenti`: inventario, SBOM firmata, database delle vulnerabilità da NVD.
5. `sentinella-crypto`, `sentinella-fuzz`, `sentinella-segnalazioni` (flusso CRA 24/72 h).
6. Integrazioni: controllo su singolo file al pre-commit in Trama, risultati in Vaglio, controllo obbligatorio in Cantiere, prove per Bastione.

## Problemi noti
- Lo scanner usa regole a riga singola: la SAST è solo di pattern, senza flusso dei dati (SPEC.md, «Limiti noti»).

## Blocchi
- Decisione di Light sul linguaggio delle Officine: la Roadmap Officine indica Go 1.27, il codice è Java.
- JDK 25 (Temurin 25.0.5 LTS) richiesto per build e test.
- CI su un solo sistema (Linux, GitLab): Windows e macOS si verificano in locale.

## Non previsto
Vedi la sezione «Fuori ambito» di [SPEC.md](SPEC.md). Le decisioni ancora aperte sono nella sezione «Decisioni aperte per il proprietario» dello stesso file.

## Come proporre una voce
Apri una discussione nella categoria Ideas ([Discussions](https://github.com/LightYagami28/sentinella/discussions)); le voci accettate ricevono l'etichetta `roadmap`.

## Verifica 2026-11-21
Rianalisi completata: `./build.ps1 test` con JDK 25 e `-Xlint:all -Werror` (19 test superati, 0 falliti, 0 warning). Nessuna soppressione presente nei sorgenti.
