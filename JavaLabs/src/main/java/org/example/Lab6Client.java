package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

public class Lab6Client {

    private static final String HOST = "localhost";
    private static final int PORT = 9999;

    public static void main(String[] args) throws IOException, InterruptedException {
        String clientId = args.length > 0 ? args[0] : "Client-?";

        System.out.println("[" + clientId + "] Подключаюсь к серверу " + HOST + ":" + PORT);
        Socket socket = new Socket(HOST, PORT);
        System.out.println("[" + clientId + "] Подключён!");

        Thread reader = new Thread(() -> {
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String line;
                while ((line = in.readLine()) != null) {
                    System.out.println("[" + clientId + "] Получено: " + line);
                }
            } catch (IOException e) {
                System.out.println("[" + clientId + "] Соединение с сервером закрыто.");
            }
        });
        reader.setDaemon(true);
        reader.start();

        reader.join();
        socket.close();
    }
}
