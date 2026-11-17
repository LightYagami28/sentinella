# NOTICE — Note Legali e Diritti

## 1. Proprietà Intellettuale
- **Titolare del software**: Alessandro Maule (Light Yagami).
- **Licenza**: Software proprietario. Tutti i diritti riservati (vedi LICENSE).
- Scanner SAST e rilevatore di segreti proprietario, con analisi regex e scansione della cronologia git scritta in Java nativo (JDK 25 LTS).

## 2. Regole di Rilevamento e Formati
- **Regole incorporate**: Le firme e i pattern contenuti in `rules/default.rules` sono stati formulati internamente per prevenire leak di chiavi, token e funzioni pericolose.
- **Formati supportati**: Esportazione conforme a SARIF 2.1.0 (OASIS Standard) per interoperabilità con dashboard di sicurezza.
