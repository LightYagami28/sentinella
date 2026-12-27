# Avvisi sui componenti di terzi

Sentinella non incorpora librerie di terzi: il codice usa solo la libreria standard del JDK
(OpenJDK, licenza GPLv2 con Classpath Exception; Temurin 25 per lo sviluppo e per la CI).
Nessun pacchetto Maven, Gradle, npm o simili: non c'è nulla da inventariare oltre al JDK.

## Strumenti di CI (non distribuiti con il programma)

Elenco ricavato da `.gitlab-ci.yml`:

| Componente | Uso | Licenza |
|---|---|---|
| eclipse-temurin 25 JDK | compilazione e test nella pipeline | GPLv2 con Classpath Exception |
| Semgrep | analisi SAST nella pipeline | LGPL-2.1 |

Le immagini sono fissate per digest SHA nel file della pipeline.
