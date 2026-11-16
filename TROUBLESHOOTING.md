# Risoluzione dei problemi

I messaggi sono quelli stampati dal programma (Sentinella); cerca il testo nel sorgente con `grep -rn "<testo>" src/main/java`.

## Prima di tutto
- `java -version` deve riportare 25 (provato con Temurin 25.0.5).
- `./build.sh` (Linux, macOS, Git Bash) o `./build.ps1` (Windows PowerShell) dalla radice del repository: compila con `-Xlint:all -Werror`, quindi anche un avviso blocca la build.

### `comando sconosciuto: ...  /  opzione sconosciuta: ...`
I comandi sono `scan` e `rules`; le opzioni sono in `--help`.

### `manca il valore dell'opzione ...`
Opzione data senza argomento.

### `formato non valido: ...  /  soglia non valida: ...`
`--format` ammette `text`, `json`, `sarif`; `--fail-on` ammette `low`, `medium`, `high`, `none`.

### `cartella inesistente: ...`
Il valore di `--path` non esiste.

### `riga N: formato non valido  /  manca la riga 'version'  /  id duplicato  /  severity non valida  /  pattern non valido: ...`
Errore nel file di regole: il messaggio indica il blocco `rule`. Formato in SPEC.md; il confronto con `rules/default.rules` aiuta.

### `git log fallito: ...`
`--history` fuori da un repository git, oppure `git` non nel `PATH`.

### `Esce con 1 e non capisco perché`
Esiste almeno un rilevamento sopra la soglia; leggi il rapporto, oppure prova `--fail-on none` per vederlo senza bloccare.
