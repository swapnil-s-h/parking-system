package admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.net.Socket;
import org.json.JSONArray;
import shared.Config;

public class ParkingViewer extends JFrame {
    private JTable customerTable;
    private JComboBox<String> statusFilter;

    public ParkingViewer() {
        setTitle("Parking Spots Viewer");
        setSize(800, 500);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout());
        statusFilter = new JComboBox<>(new String[] {"All Vehicles", "Currently Parked", "Departed Vehicles"});
        JButton fetchBtn = new JButton("Fetch Data");

        topPanel.add(new JLabel("Filter by Status:"));
        topPanel.add(statusFilter);
        topPanel.add(fetchBtn);

        customerTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(customerTable);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        fetchBtn.addActionListener(e -> fetchCustomerData());
        setVisible(true);
    }

    private void fetchCustomerData() {
        try {
            String status = statusFilter.getSelectedItem().toString();
            String filterKey = "all";
            if (status.equals("Currently Parked")) filterKey = "active";
            if (status.equals("Departed Vehicles")) filterKey = "inactive";

            try (
                    Socket socket = new Socket(Config.SERVER_HOST, Config.TCP_PORT);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            ) {
                out.println("GET_CUSTOMERS " + filterKey);
                String response = in.readLine();
                JSONArray data = new JSONArray(response);

                String[] columns = {"Customer ID", "License Number", "Vehicle Type", "Spot Assigned", "Arrival Date", "Arrival Time", "Parking Status"};
                String[][] rows = new String[data.length()][columns.length];

                for (int i = 0; i < data.length(); i++) {
                    JSONArray row = data.getJSONArray(i);
                    for (int j = 0; j < columns.length; j++) {
//                        rows[i][j] = row.getString(j);
                        rows[i][j] = row.get(j).toString();
                    }
                }

                customerTable.setModel(new DefaultTableModel(rows, columns));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error fetching data: " + ex.getMessage());
        }
    }
}