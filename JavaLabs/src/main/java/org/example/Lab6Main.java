package org.example;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Lab6Main {

    private static final int CLIENT_COUNT = 3;
    private static final String CLASSPATH = System.getProperty("java.class.path");

    public static void main(String[] args) throws IOException, InterruptedException {
        System.out.println("=== ЛР 6: Java IPC (Sockets) ===");
        System.out.println("Classpath: " + CLASSPATH);

        Process server = new ProcessBuilder(
                "java", "-cp", CLASSPATH, "org.example.Lab6Server"
        )
                .inheritIO()
                .start();

        System.out.println("[Main] Сервер запущен (PID " + server.pid() + "), ждём 1 сек...");
        Thread.sleep(1000); // даём серверу время подняться

        List<Process> clientProcesses = new ArrayList<>();
        for (int i = 1; i <= CLIENT_COUNT; i++) {
            String clientId = "Client-" + i;
            Process client = new ProcessBuilder(
                    "java", "-cp", CLASSPATH, "org.example.Lab6Client", clientId
            )
                    .inheritIO()
                    .start();
            System.out.println("[Main] " + clientId + " запущен (PID " + client.pid() + ")");
            clientProcesses.add(client);
            Thread.sleep(300);
        }

        System.out.println("[Main] Все процессы запущены.");
        System.out.println("[Main] Введите сообщение в консоль сервера — оно придёт всем клиентам.");
        System.out.println("[Main] Нажмите Ctrl+C для завершения.");

        server.waitFor();

        for (Process client : clientProcesses) {
            client.destroyForcibly();
        }
    }
}
