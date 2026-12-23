# Changelog

Tutte le modifiche rilevanti sono qui, nel formato di [Keep a Changelog](https://keepachangelog.com/it-IT/1.1.0/).

## [Non rilasciato]

### Aggiunto
- Analisi SonarQube Cloud in CI con copertura JaCoCo 0.8.16 (checksum verificato).
- File di progetto: ROADMAP, FAQ, ARCHITECTURE, TROUBLESHOOTING, GLOSSARY, ADR, AUTHORS, ACKNOWLEDGMENTS, CITATION.cff, THIRD_PARTY_NOTICES, VERSION, Makefile, dev container, modelli per le Discussions, etichette e loro sincronizzazione.

### Modificato
- README allineato: rimossi badge e riferimento ai workflow di GitHub Actions (CI in `.gitlab-ci.yml`), esito verificato dei test, sezione Crediti.
- SPEC aggiornata e verificabile contro il codice; copertura misurata in locale (2026-11-11).
- Dependabot: controllo settimanale, massimo 5 PR aperte, cooldown di 7 giorni.

### Corretto
- Confronti senza dipendenza dalla lingua; risorsa delle regole parametrica; lettura del log git separata e collaudabile.
- Test estesi a regole, scanner, storia git, rapporti e riga di comando.

## 0.1.0 - primo nucleo
- Scanner di segreti su file e su tutta la storia git (tutti i rami).
- Regole versionate in `rules/default.rules` (6 regole segreti, 2 regole SAST).
- Rapporti text, JSON e SARIF 2.1.0; i segreti sono sempre oscurati nei rapporti.
- Codice d'uscita bloccante con soglia `--fail-on`.
- Test con harness proprio, build con `javac`/`jar` (`build.sh`, `build.ps1`), CI su Linux, Windows e macOS.
