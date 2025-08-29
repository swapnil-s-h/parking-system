package client;

import java.io.*;
import java.net.*;

public class TCPClient {
    private String host;
    private int port;

    public TCPClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String sendCommand(String command) {
        try (
                Socket socket = new Socket(host, port);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        ) {
            out.println(command);
            return in.readLine();
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }
}