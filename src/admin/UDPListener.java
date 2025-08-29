package admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.net.*;
import shared.Config;

public class UDPListener extends JFrame {
    private JTextArea notificationArea;
    private DatagramSocket socket;
    private final int PORT = Config.UDP_PORT;
    private JTextField rate2W, rate4W;

    public UDPListener() {
        setTitle("Admin Dashboard - Live Notifications");
        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new GridLayout(5, 2));
        rate2W = new JTextField();
        rate4W = new JTextField();
        JButton updateRatesBtn = new JButton("Update Rates");
        JButton viewRecordsBtn = new JButton("View All Records");
        JButton parkingSpotsBtn = new JButton("Parking Spots");

        topPanel.add(new JLabel("Rate for 2-Wheelers (₹/hr):"));
        topPanel.add(rate2W);
        topPanel.add(new JLabel("Rate for 4-Wheelers (₹/hr):"));
        topPanel.add(rate4W);
        topPanel.add(updateRatesBtn);
        topPanel.add(viewRecordsBtn);
        topPanel.add(new JLabel(""));
        topPanel.add(parkingSpotsBtn);

        add(topPanel, BorderLayout.NORTH);

        notificationArea = new JTextArea();
        notificationArea.setEditable(false);
        add(new JScrollPane(notificationArea), BorderLayout.CENTER);

        setVisible(true);
        startListening();
        registerWithServer();

        updateRatesBtn.addActionListener(e -> updateRates());
        viewRecordsBtn.addActionListener(e -> new RecordViewer());
        parkingSpotsBtn.addActionListener(e -> new ParkingViewer());
    }

    private void registerWithServer() {
        new Thread(() -> {
            try (
                    Socket socket = new Socket(Config.SERVER_HOST, Config.TCP_PORT);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
            ) {
                out.println("REGISTER_ADMIN");
            } catch (Exception e) {
                notificationArea.append("\nFailed to register with server: " + e.getMessage());
            }
        }).start();
    }

    private void updateRates() {
        try {
            int rate2 = Integer.parseInt(rate2W.getText().trim());
            int rate4 = Integer.parseInt(rate4W.getText().trim());

            try (
                    Socket socket = new Socket(Config.SERVER_HOST, Config.TCP_PORT);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            ) {
                out.println("UPDATE_RATES " + rate2 + " " + rate4);
                String response = in.readLine();
                notificationArea.append("\n" + response);
            }
        } catch (Exception ex) {
            notificationArea.append("\nInvalid rate values.");
        }
    }

    private void startListening() {
        new Thread(() -> {
            try {
                socket = new DatagramSocket(PORT);
                byte[] buffer = new byte[1024];
                while (true) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);
                    String message = new String(packet.getData(), 0, packet.getLength());
                    notificationArea.append("\n" + message);
                }
            } catch (Exception e) {
                notificationArea.append("\nERROR: " + e.getMessage());
            }
        }).start();
    }
}