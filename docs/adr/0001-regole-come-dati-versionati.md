# ADR 0001: Regole come dati versionati

- Stato: accettata
- Data: 2026-10-31

## Contesto
Le regole cambiano più spesso del programma e devono essere ispezionabili.

## Decisione
Le regole stanno in `rules/default.rules` (nel jar come `/default.rules`); `--rules FILE` le sostituisce.

## Conseguenze
Si aggiorna una regola senza ricompilare; ogni regola è validata al caricamento (id duplicato, gravità, pattern).
