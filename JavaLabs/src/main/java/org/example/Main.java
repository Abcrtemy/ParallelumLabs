package org.example;

import java.util.*;
import java.util.concurrent.*;

public class Main {

    public static final int THREADS    = 50;
    public static final int ITERATIONS = 100_000;
    public static final double NSEC    = 1_000_000_000.0;
    public static final int MAP_SIZE   = 3;
    public static final int SAMPLES    = 5;

    public static void main(String[] args) {
        System.out.println("=== Thread-safety demonstration ===");
        System.out.printf("  %-22s  %s%n", "Collection", "expected   actual    lost");
        System.out.println("  " + "-".repeat(60));
        // HashMap — unsafe: raw get+put has a race
        showSafe(new HashMap<>(),                               "HashMap           ");
        // The three below use atomic compound operations — no updates lost
        showSafe(new Hashtable<>(),                            "Hashtable         ");
        showSafe(Collections.synchronizedMap(new HashMap<>()), "SynchronizedMap   ");
        showSafe(new ConcurrentHashMap<>(),                    "ConcurrentHashMap ");

        System.out.println("\n=== Performance comparison ===");
        double hashMapTime   = bench(new HashMap<>(),                              "HashMap           ") / NSEC;
        double hashTableTime = bench(new Hashtable<>(),                            "Hashtable         ") / NSEC;
        double syncMapTime   = bench(Collections.synchronizedMap(new HashMap<>()), "SynchronizedMap   ") / NSEC;
        double cHashMapTime  = bench(new ConcurrentHashMap<>(),                    "ConcurrentHashMap ") / NSEC;

        System.out.println("\n=== Execution times (last sample) ===");
        System.out.printf("  HashMap:           %.3f s%n", hashMapTime);
        System.out.printf("  Hashtable:         %.3f s%n", hashTableTime);
        System.out.printf("  SynchronizedMap:   %.3f s%n", syncMapTime);
        System.out.printf("  ConcurrentHashMap: %.3f s%n", cHashMapTime);
    }

//    private static void showRace(Map<String, Integer> map, String label) {
//        map.put("counter", 0);
//        int expected = THREADS * ITERATIONS;
//
//        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
//        List<Callable<Void>> tasks = new ArrayList<>();
//        for (int i = 0; i < THREADS; i++) {
//            tasks.add(() -> {
//                for (int j = 0; j < ITERATIONS; j++) {
//                    Integer v = map.get("counter");           // read
//                    map.put("counter", (v == null ? 0 : v) + 1); // write — gap here!
//                }
//                return null;
//            });
//        }
//
//        runAll(pool, tasks);
//        printResult(label, expected, map.getOrDefault("counter", 0));
//    }

    private static void showSafe(Map<String, Integer> map, String label) {
        map.put("counter", 0);
        int expected = THREADS * ITERATIONS;

        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            tasks.add(() -> {
                for (int j = 0; j < ITERATIONS; j++) {
                    map.merge("counter", 1, Integer::sum);
                }
                return null;
            });
        }

        runAll(pool, tasks);
        printResult(label, expected, map.getOrDefault("counter", 0));
    }

    private static void printResult(String label, int expected, int actual) {
        String status = (actual == expected) ? "OK  " : "RACE";
        System.out.printf("  %-22s [%s]  expected=%6d  actual=%6d  lost=%d%n",
                label, status, expected, actual, expected - actual);
    }

    private static long bench(Map<String, Integer> map, String label) {
        for (int i = 0; i < MAP_SIZE; i++) map.put("key" + i, i);

        System.out.printf("  Benchmarking %s", label);
        long duration = 0;

        for (int sample = 0; sample < SAMPLES; sample++) {
            ExecutorService pool = Executors.newFixedThreadPool(THREADS);
            List<Callable<Void>> tasks = new ArrayList<>();

            for (int t = 0; t < THREADS; t++) {
                final int tid = t;
                tasks.add(() -> {
                    Random rng = new Random();
                    for (int iter = 0; iter < ITERATIONS; iter++) {
                        String key = "key" + rng.nextInt(MAP_SIZE);
                        if (iter % 2 == 0) {
                            map.get(key);
                        } else {
                            map.put(key, tid * ITERATIONS + iter);
                        }
                    }
                    return null;
                });
            }

            long start = System.nanoTime();
            runAll(pool, tasks);
            duration = System.nanoTime() - start;
            System.out.print(".");
        }

        System.out.println(" done.");
        return duration;
    }

    private static void runAll(ExecutorService pool, List<Callable<Void>> tasks) {
        try {
            List<Future<Void>> futures = pool.invokeAll(tasks);
            for (Future<Void> f : futures) f.get();
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } finally {
            pool.shutdown();
        }
    }
}
