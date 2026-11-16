# Domande frequenti

### Cosa trova oggi?
Segreti (6 regole, `SEC001`-`SEC006`) e due regole SAST semplici (`SAST001` hash debole in Java, `SAST002` eval/exec in Python), nei file e, con `--history`, in tutta la storia git. `java -jar out/sentinella.jar rules` le elenca.

### Sostituisce già Snyk, CodeQL e gli scanner di segreti?
No: è un nucleo con regole a riga singola, senza entropia, base64 o flusso dei dati. La visione completa è in ROADMAP.md.

### I segreti compaiono nei rapporti?
No, solo oscurati.

### Come ignoro un falso positivo?
Scrivi `sentinella:ignore` nella riga. Una baseline per impronta è in roadmap.

### Come lo uso in CI?
`scan --format sarif --output rapporto.sarif` e il codice d'uscita: 0 pulito, 1 rilevamenti bloccanti, 2 errore. La soglia si cambia con `--fail-on low|medium|high|none`.

### Posso aggiungere regole mie?
Sì: copia `rules/default.rules` (formato in SPEC.md) e usa `--rules FILE`.

### Serve git?
Solo per `--history`.

Non trovi la risposta? Vedi [TROUBLESHOOTING.md](TROUBLESHOOTING.md) per gli errori e le [Discussions](https://github.com/LightYagami28/sentinella/discussions) per il resto.
