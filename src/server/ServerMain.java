package server;

import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import shared.Config;

public class ServerMain {
    public static final int TCP_PORT = Config.TCP_PORT;
    public static final List<InetAddress> adminClients = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(TCP_PORT)) {
            System.out.println("Server started on port " + TCP_PORT);
            ExecutorService pool = Executors.newCachedThreadPool();
            NotificationBroadcaster.init();

            while (true) {
                Socket clientSocket = serverSocket.accept();
                pool.execute(new ClientHandler(clientSocket));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}