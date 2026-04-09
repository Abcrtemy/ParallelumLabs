package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class Lab5Main {

    public static final int THREADS = 6;
    public static final int COUNT   = 2;

    public static void main(String[] args) {
        System.out.println("=== Стандартный семафор ===");
        runTask(new Semaphore(COUNT));

        System.out.println("\n=== Своя реализация семафора (Lock) ===");
        runTask(new MySemaphore(COUNT));

        System.out.println("\n=== Своя реализация семафора (CAS) ===");
        runTask(new MyCASSemaphore(COUNT));
    }

    private static void runTask(Semaphore semaphore) {
        ExecutorService es = Executors.newFixedThreadPool(THREADS);
        List<Callable<String>> tasks = new ArrayList<>();

        for (int i = 0; i < THREADS; i++) {
            tasks.add(() -> {
                String name = Thread.currentThread().getName();
                System.out.printf("  [%s] ожидает разрешения (доступно: %d)%n",
                        name, semaphore.availablePermits());

                semaphore.acquire();
                try {
                    System.out.printf("  [%s] >>> вошёл в критическую секцию%n", name);
                    // Имитация работы внутри критической секции
                    Thread.sleep(300);
                    System.out.printf("  [%s] <<< покинул критическую секцию%n", name);
                } finally {
                    semaphore.release();
                }

                return "Thread " + name + " done";
            });
        }

        try {
            List<Future<String>> results = es.invokeAll(tasks);
            for (Future<String> result : results) {
                result.get();
            }
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            e.printStackTrace();
        }

        es.shutdown();
    }
}
