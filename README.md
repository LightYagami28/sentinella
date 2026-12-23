# Sentinella
![Linguaggio](https://img.shields.io/badge/Linguaggio-Java-b07219) ![Licenza](https://img.shields.io/badge/Licenza-Proprietaria-red) ![Versione](https://img.shields.io/badge/Versione-0.1.0-blue)

Sistema proprietario di **sicurezza del codice** di Light: sostituisce Snyk, la
scansione dei segreti e CodeQL. Codice tutto nostro, senza librerie di terzi, per
Windows, Linux e macOS. Prodotto indipendente al servizio di tutti i progetti.

**Stato: 0.1.0, primo nucleo funzionante.** Funziona oggi: scanner di segreti su file
e storia git, regole versionate, rapporti JSON e SARIF, codice d'uscita bloccante, due
regole SAST semplici (hash debole in Java, eval/exec in Python). La sezione "Visione"
e ancora progetto: vedi `SPEC.md` (limiti e roadmap).

## Requisiti
JDK 25 (verificato con Temurin 25.0.5 LTS). `git` solo per `--history`. Nessuna dipendenza esterna.

## Compilare e provare
```
./build.sh test      # Windows: ./build.ps1 test
./build.sh build     # crea out/sentinella.jar
```

Verificato il 2026-12-23 con JDK 25.0.5.1: `./build.ps1 test` → 19 test, 0 falliti. La CI è in `.gitlab-ci.yml` (GitLab): build, test e Semgrep SAST.

## Uso
```
java -jar out/sentinella.jar scan                      # cartella corrente
java -jar out/sentinella.jar scan --path . --history   # anche tutti i commit
java -jar out/sentinella.jar scan --format sarif --output rapporto.sarif
java -jar out/sentinella.jar scan --fail-on high       # blocca solo gravita alta
java -jar out/sentinella.jar rules                     # elenca le regole
java -jar out/sentinella.jar --help
```
Codici d'uscita: `0` pulito, `1` rilevamenti bloccanti, `2` errore. I segreti trovati compaiono nei rapporti solo oscurati. Per escludere una riga scrivi `sentinella:ignore` nella riga.

## Configurazione
Nessuna variabile d'ambiente. Le regole stanno in `rules/default.rules` (formato in `SPEC.md`) e si possono sostituire con `--rules FILE`.

## Documentazione
[Indice documentazione](docs/README.md). `SPEC.md` (specifica, formati, limiti, roadmap), `docs/architettura.md`, `docs/sviluppo.md`, `SECURITY.md`, `CONTRIBUTING.md`, `CHANGELOG.md`.

## Visione (dal README originale, non ancora realizzata salvo dove indicato)
- **SAST** con analizzatori nostri per Java, Python, GLSL, PowerShell, shell, JSON/TOML/YAML; analisi del flusso dei dati con regole versionate.
- **Segreti** in codice, storia, note e documenti (anche nel vault Obsidian), con blocco prima del commit in Trama. *(nucleo presente)*
- **Componenti e vulnerabilita (SCA)** e database da NVD; **SBOM** firmata a ogni rilascio.
- **Crittografia**: controlli sulle librerie nostre; **fuzzing** continuo dei parser; controlli su server e configurazioni; **flusso CRA** 24/72 ore.
- Collegamenti: Trama (blocco), Vaglio (revisione), Cantiere (pipeline), Bastione (prove NIS2/CRA).

## Altri documenti
[ROADMAP.md](ROADMAP.md), [FAQ.md](FAQ.md), [ARCHITECTURE.md](ARCHITECTURE.md), [TROUBLESHOOTING.md](TROUBLESHOOTING.md), [GLOSSARY.md](GLOSSARY.md), [docs/adr/](docs/adr/README.md), [SUPPORT.md](SUPPORT.md), [AUTHORS.md](AUTHORS.md), [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). Con `make` (vedi `Makefile`) si richiamano gli stessi script di build e test.

## Licenza
Proprietaria, tutti i diritti riservati a Light (Alessandro Maule). Vedi `LICENSE`.

## Crediti

- Alessandro Maule (Light), [@LightYagami28](https://github.com/LightYagami28): ideazione, progetto e codice di Sentinella.

Vedi [AUTHORS.md](AUTHORS.md), [ACKNOWLEDGMENTS.md](ACKNOWLEDGMENTS.md) e [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
