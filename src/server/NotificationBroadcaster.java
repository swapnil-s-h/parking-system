package server;

import java.net.*;
import shared.Config;

public class NotificationBroadcaster {
    private static DatagramSocket udpSocket;

    public static void init() {
        try {
            udpSocket = new DatagramSocket();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void broadcast(String message) {
        try {
            byte[] data = message.getBytes();
            synchronized (ServerMain.adminClients) {
                for (InetAddress addr : ServerMain.adminClients) {
                    DatagramPacket packet = new DatagramPacket(data, data.length, addr, Config.UDP_PORT);
                    udpSocket.send(packet);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
