# Roadmap

Stato: Sentinella è alla versione 0.1.0 (primo nucleo funzionante). La fonte di dettaglio è la sezione «Roadmap» di [SPEC.md](SPEC.md), riletta e confrontata con il codice il 2026-11-21; questo file ne è la vista corta.

Oggi lo scanner usa regole a riga singola: la SAST è solo di pattern, senza flusso dei dati (SPEC.md, «Limiti noti»).

## Completato

- `scanFile(root, file)` e opzione CLI `--file`: scansione di un singolo file con validazione della radice e del percorso, pronta per il blocco pre-commit in Trama.

## Prossimi passi, in ordine di priorità

1. Portare la copertura al 100% (oggi 92,8% delle righe secondo SPEC.md, misurata in locale con JaCoCo).
2. Baseline e soppressioni per impronta; entropia; regole su più righe.
3. `sentinella-motore`: parser per Java, Python, PowerShell, shell, JSON, TOML, YAML e flusso dei dati.
4. `sentinella-componenti`: inventario, SBOM firmata, database delle vulnerabilità da NVD.
5. `sentinella-crypto`, `sentinella-fuzz`, `sentinella-segnalazioni` (flusso CRA 24/72 h).
6. Integrazioni: collegamento del già disponibile controllo su singolo file al pre-commit in Trama, risultati in Vaglio, controllo obbligatorio in Cantiere, prove per Bastione.

## Non previsto

Vedi la sezione «Fuori ambito» di [SPEC.md](SPEC.md). Le decisioni ancora aperte sono nella sezione «Decisioni aperte per il proprietario» dello stesso file.

## Come proporre una voce

Apri una discussione nella categoria Ideas ([Discussions](https://github.com/LightYagami28/sentinella/discussions)); le voci accettate ricevono l'etichetta `roadmap`.

## Verifica 2026-11-21

Rianalisi completata: `./build.ps1 test` con JDK 25 e `-Xlint:all -Werror`
(19 test superati, 0 falliti, 0 warning). Nessuna soppressione presente nei sorgenti.