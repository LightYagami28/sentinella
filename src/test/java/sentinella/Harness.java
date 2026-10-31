// Copyright (c) 2026 Light (Alessandro Maule). Tutti i diritti riservati. Software proprietario.
package sentinella;

import java.util.ArrayList;
import java.util.List;

/** Mini harness di test: nessuna libreria esterna. Un test e un Runnable che lancia AssertionError se fallisce. */
public final class Harness {
    private final List<String> failures = new ArrayList<>();
    private int run;

    public void test(String name, ThrowingRunnable body) {
        run++;
        try {
            body.run();
            System.out.println("ok   " + name);
        } catch (Throwable t) {
            failures.add(name);
            System.out.println("FAIL " + name + ": " + t);
        }
    }

    /** Stampa il riepilogo e restituisce il codice d'uscita. */
    public int finish() {
        System.out.println(run + " test, " + failures.size() + " falliti");
        return failures.isEmpty() ? 0 : 1;
    }

    public static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    public static void eq(Object expected, Object actual, String msg) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError(msg + ": atteso <" + expected + "> trovato <" + actual + ">");
        }
    }

    @FunctionalInterface
    public interface ThrowingRunnable {
        void run() throws Exception;
    }
}
