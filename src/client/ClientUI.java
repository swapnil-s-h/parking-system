package client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ClientUI extends JFrame {
    private JTextField licenseField, arrTimeField, custIdField;
    private JTextArea outputArea;
    private TCPClient client;
    private JComboBox<String> typeBox;

    public ClientUI() {
        client = new TCPClient("localhost", 5000);

        setTitle("Parking System - Client");
        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // License Field
        JPanel licensePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        licensePanel.add(new JLabel("License No:"));
        licenseField = new JTextField(20);
        licensePanel.add(licenseField);
        mainPanel.add(licensePanel);

        // Vehicle Type and Arrival Time
        JPanel typeTimePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        typeTimePanel.add(new JLabel("Vehicle Type:"));
        typeBox = new JComboBox<>(new String[] {"2-wheeler", "4-wheeler"});
        typeTimePanel.add(typeBox);
        typeTimePanel.add(Box.createHorizontalStrut(20)); // spacer
        typeTimePanel.add(new JLabel("Arrival Time (HH:MM:SS):"));
        arrTimeField = new JTextField(10);
        typeTimePanel.add(arrTimeField);
        mainPanel.add(typeTimePanel);

        // Customer ID
        JPanel custPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        custPanel.add(new JLabel("Customer ID (for billing):"));
        custIdField = new JTextField(20);
        custPanel.add(custIdField);
        mainPanel.add(custPanel);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton parkBtn = new JButton("Park Vehicle");
        JButton billBtn = new JButton("Print Bill");
        buttonPanel.add(parkBtn);
        buttonPanel.add(billBtn);
        mainPanel.add(buttonPanel);

        // Output Area
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(outputArea);

        add(mainPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Actions
        parkBtn.addActionListener(e -> doPark());
        billBtn.addActionListener(e -> doBill());

        setVisible(true);
    }

    private void doPark() {
        String license = licenseField.getText().trim();
        String arrTime = arrTimeField.getText().trim();
        if (!license.isEmpty() && !arrTime.isEmpty()) {
            String type = (String) typeBox.getSelectedItem();
            String response = client.sendCommand("PARK " + license + " " + arrTime + " " + type);
            outputArea.append("\n" + response);
        } else {
            outputArea.append("\nEnter license and arrival time.");
        }
    }

    private void doBill() {
        String custId = custIdField.getText().trim();
        if (!custId.isEmpty()) {
            String response = client.sendCommand("BILL " + custId);
            outputArea.append("\n" + response);
        } else {
            outputArea.append("\nEnter customer ID.");
        }
    }
}
