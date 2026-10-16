# Sentinella

Sistema proprietario di **sicurezza del codice** di Light: sostituisce Snyk, la
scansione dei segreti e CodeQL. Codice tutto nostro, senza librerie di terzi, per
Windows, Linux e macOS. Prodotto indipendente al servizio di tutti i progetti.

Stato: progetto. Nessun codice ancora.

## Cosa fa
- **Analisi statica di sicurezza (SAST)** con analizzatori nostri per Java, Python,
  GLSL, PowerShell, shell, JSON/TOML/YAML di configurazione: iniezioni, percorsi non
  sicuri, deserializzazione, uso scorretto della crittografia, concorrenza, risorse
  non chiuse, errori ignorati.
- **Analisi del flusso dei dati** (dall'input non fidato fino ai punti pericolosi),
  con regole versionate insieme al codice.
- **Segreti**: chiavi, token, password e chiavi private in codice, storia, note e
  documenti (anche nel vault Obsidian), con blocco prima del commit in Trama.
- **Componenti e vulnerabilità (SCA)**: inventario di ciò che resta esterno
  (Minecraft, JDK, sistema operativo, dati) e confronto con un database di
  vulnerabilità nostro alimentato dal NVD (dati pubblici USA).
- **SBOM** generata a ogni rilascio e firmata.
- **Crittografia**: controlli specifici sulle librerie nostre (vettori NIST CAVP,
  tempo costante, uso corretto di nonce e chiavi).
- **Fuzzing continuo** dei parser (JSON, GeoTIFF, GRIB2, shapefile, rete, pacchetti
  del gioco) e del trasformatore di bytecode.
- **Segreti e configurazioni dei server** (Proxmox, servizi): controlli periodici.
- **Flusso CRA**: dalla scoperta di una vulnerabilità sfruttata alla segnalazione
  entro 24/72 ore, con modelli pronti e registro.

## Collegamenti
- **Trama**: blocca le modifiche con segreti o vulnerabilità gravi prima che entrino.
- **Vaglio**: i risultati compaiono nella revisione; le modifiche sensibili vengono
  marcate per la revisione attenta.
- **Cantiere**: gira in ogni pipeline come controllo obbligatorio.
- **Bastione**: fornisce le prove per la conformità NIS2/CRA.

## Moduli previsti
`sentinella-motore` (analisi del codice e grafo del flusso), `sentinella-regole`,
`sentinella-segreti`, `sentinella-componenti` (SCA, SBOM, database vulnerabilità),
`sentinella-crypto`, `sentinella-fuzz`, `sentinella-segnalazioni` (CRA),
`sentinella-cli`, `sentinella-web`.

Licenza: proprietaria, tutti i diritti riservati a Light.
