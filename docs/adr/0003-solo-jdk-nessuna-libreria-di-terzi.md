# ADR 0003: Solo JDK, nessuna libreria di terzi

- Stato: accettata
- Data: 2026-10-31

## Contesto
Uno scanner di sicurezza con dipendenze amplia la superficie che deve proteggere.

## Decisione
JSON e SARIF scritti a mano, nessuna rete, `git` solo per `--history`.

## Conseguenze
Il codice per i formati è nostro e va tenuto allineato a SARIF 2.1.0.
