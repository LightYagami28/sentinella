# Contribuire

Progetto proprietario: contribuiscono solo persone autorizzate dal titolare.

- Lavora su un ramo, apri una PR, attendi la CI verde (`./build.sh test` in locale).
- Solo JDK standard, nessuna dipendenza esterna, nessun framework di test.
- Ogni file sorgente ha l'intestazione di copyright.
- Nei test niente stringhe che somigliano a token reali: costruiscile a runtime.
- Una nuova regola va in `rules/default.rules` con almeno un test; cambia `version` se modifichi le regole.
- Commit firmati, messaggi brevi in italiano.
