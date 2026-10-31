# Sviluppo

Requisiti: JDK 25 (`java -version`), git. Nessun Gradle/Maven.

```
./build.sh test     # compila ed esegue i test (out/test)
./build.sh build    # crea out/sentinella.jar
./build.sh clean
```
Su Windows: `./build.ps1 test|build|clean`.

Test: `src/test/java/sentinella/Harness.java` e un mini harness nostro; `Tests.java` contiene i test. I segreti finti si costruiscono a runtime (concatenazione), mai come stringa intera nel sorgente. I test della storia creano un repository git temporaneo con hook disattivati solo in quel repository.

Aggiungere una regola: modifica `rules/default.rules` (formato in `SPEC.md`), aggiungi un test in `Tests.java`, aggiorna `version` e `CHANGELOG.md`.
