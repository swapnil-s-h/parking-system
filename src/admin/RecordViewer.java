package admin;

// File: admin/RecordViewer.java
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.toedter.calendar.JDateChooser;
import java.awt.*;
import java.io.*;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.json.JSONArray;
import org.json.JSONObject;
import shared.Config;

public class RecordViewer extends JFrame {
    private JTable recordTable;
    private JComboBox<String> typeFilter;
    private JSpinner fromArrTime, toArrTime, fromDepTime, toDepTime;
    private JDateChooser fromArrDate, toArrDate, fromDepDate, toDepDate;
    private JButton filterBtn;
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");

    public RecordViewer() {
        setTitle("Parking Records Viewer");
        setSize(900, 600);
        setLayout(new BorderLayout());

        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new BoxLayout(filterPanel, BoxLayout.Y_AXIS));
        filterPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        typeFilter = new JComboBox<>(new String[] {"All", "2-wheeler", "4-wheeler"});

        fromArrDate = new JDateChooser();
        toArrDate = new JDateChooser();
        fromDepDate = new JDateChooser();
        toDepDate = new JDateChooser();

        fromArrTime = createTimeSpinner();
        toArrTime = createTimeSpinner();
        fromDepTime = createTimeSpinner();
        toDepTime = createTimeSpinner();

        // Row 1: Vehicle Type
        filterPanel.add(createRow("Vehicle Type:", typeFilter));

        // Row 2: Arrival Date Range
        filterPanel.add(createRow("Arrival Date From:", fromArrDate, "To:", toArrDate));

        // Row 3: Arrival Time Range
        filterPanel.add(createRow("Arrival Time From:", fromArrTime, "To:", toArrTime));

        // Row 4: Departure Date Range
        filterPanel.add(createRow("Departure Date From:", fromDepDate, "To:", toDepDate));

        // Row 5: Departure Time Range
        filterPanel.add(createRow("Departure Time From:", fromDepTime, "To:", toDepTime));

        // Filter button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        filterBtn = new JButton("Filter Records");
        buttonPanel.add(filterBtn);

        add(filterPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);

        recordTable = new JTable();
        add(new JScrollPane(recordTable), BorderLayout.CENTER);

        filterBtn.addActionListener(e -> fetchRecords());

        setVisible(true);
    }

    private JPanel createRow(String label1, Component comp1, String label2, Component comp2) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(new JLabel(label1));
        panel.add(comp1);
        panel.add(Box.createHorizontalStrut(15));
        panel.add(new JLabel(label2));
        panel.add(comp2);
        return panel;
    }

    private JPanel createRow(String label, Component comp) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(new JLabel(label));
        panel.add(comp);
        return panel;
    }

    private JSpinner createTimeSpinner() {
        JSpinner spinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(spinner, "HH:mm:ss");
        spinner.setEditor(timeEditor);
        spinner.setValue(new Date()); // default to current time
        return spinner;
    }

    private void fetchRecords() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

            JSONObject filter = new JSONObject();
            filter.put("vehicleType", typeFilter.getSelectedItem());

            filter.put("fromArrDate", fromArrDate.getDate() != null ? sdf.format(fromArrDate.getDate()) : "");
            filter.put("toArrDate", toArrDate.getDate() != null ? sdf.format(toArrDate.getDate()) : "");
            filter.put("fromArr", timeFormat.format((Date) fromArrTime.getValue()));
            filter.put("toArr", timeFormat.format((Date) toArrTime.getValue()));

            filter.put("fromDepDate", fromDepDate.getDate() != null ? sdf.format(fromDepDate.getDate()) : "");
            filter.put("toDepDate", toDepDate.getDate() != null ? sdf.format(toDepDate.getDate()) : "");
            filter.put("fromDep", timeFormat.format((Date) fromDepTime.getValue()));
            filter.put("toDep", timeFormat.format((Date) toDepTime.getValue()));

            try (
                    Socket socket = new Socket(Config.SERVER_HOST, Config.TCP_PORT);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            ) {
                out.println("GET_RECORDS " + filter.toString());
                String json = in.readLine();
                JSONArray data = new JSONArray(json);

                String[] columns = {"Customer ID", "License No.", "Vehicle Type", "Spot", "Arrival", "Departure", "Amount"};
                String[][] rows = new String[data.length()][7];

                for (int i = 0; i < data.length(); i++) {
                    JSONArray row = data.getJSONArray(i);
                    for (int j = 0; j < 7; j++) {
                        rows[i][j] = row.get(j).toString();
                    }
                }

                recordTable.setModel(new DefaultTableModel(rows, columns));
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to fetch records: " + ex.getMessage());
        }
    }
}
