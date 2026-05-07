package org.example;

import java.io.*;
import java.net.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class Lab6Server {

    private static final int PORT = 9999;
    private static final CopyOnWriteArrayList<PrintWriter> clients = new CopyOnWriteArrayList<>();

    public static void main(String[] args) throws IOException {
        System.out.println("[Server] Запуск на порту " + PORT);

        ServerSocket serverSocket = new ServerSocket(PORT);

        Thread broadcaster = new Thread(() -> {
            BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
            String line;
            try {
                while ((line = console.readLine()) != null) {
                    String message = "[Server broadcast] " + line;
                    System.out.println("[Server] Рассылаю " + clients.size() + " клиентам: " + line);
                    for (PrintWriter client : clients) {
                        client.println(message);
                    }
                }
            } catch (IOException e) {
                System.out.println("[Server] Ошибка чтения stdin: " + e.getMessage());
            }
        });
        broadcaster.setDaemon(true);
        broadcaster.start();

        while (true) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("[Server] Подключился клиент: " + clientSocket.getRemoteSocketAddress());

            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            clients.add(out);
            out.println("[Server] Добро пожаловать! Вы клиент #" + clients.size());

            Thread clientHandler = new Thread(() -> {
                try {
                    BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println("[Server] От " + clientSocket.getRemoteSocketAddress() + ": " + msg);
                    }
                } catch (IOException e) {
                    System.out.println("[Server] Клиент отключился: " + clientSocket.getRemoteSocketAddress());
                } finally {
                    clients.remove(out);
                    System.out.println("[Server] Клиентов осталось: " + clients.size());
                    try { clientSocket.close(); } catch (IOException ignored) {}
                }
            });
            clientHandler.setDaemon(true);
            clientHandler.start();
        }
    }
}
