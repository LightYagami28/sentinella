# Changelog

## 0.1.0 - primo nucleo
- Scanner di segreti su file e su tutta la storia git (tutti i rami).
- Regole versionate in `rules/default.rules` (6 regole segreti, 2 regole SAST).
- Rapporti text, JSON e SARIF 2.1.0; i segreti sono sempre oscurati nei rapporti.
- Codice d'uscita bloccante con soglia `--fail-on`.
- Test con harness proprio, build con `javac`/`jar` (`build.sh`, `build.ps1`), CI su Linux, Windows e macOS.
