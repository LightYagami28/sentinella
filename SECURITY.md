# Sicurezza

Sentinella e un prodotto proprietario di Light. Per segnalare una vulnerabilita scrivi al titolare (Light) in privato; non aprire issue pubbliche e non includere segreti reali nella segnalazione.

Principi del codice:
- nessuna libreria di terzi, solo JDK; nessuna rete in esecuzione;
- i segreti trovati non vengono mai scritti per intero nei rapporti (solo i primi 4 caratteri) e il fingerprint non dipende dal valore del segreto;
- nei test i segreti sono finti e costruiti a runtime;
- l'unico processo esterno avviato e `git log` in sola lettura (opzione `--history`).

Limiti noti: vedi `SPEC.md`, sezione Limiti.
