package server;

import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
    private final Socket socket;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String request;
            while ((request = in.readLine()) != null) {
                String[] parts = request.split(" ");
                String command = parts[0];

                switch (command) {
                    case "PARK":
                        String license = parts[1];
                        String arrTime = parts[2];
                        String type = parts[3];
                        String response = DBHelper.parkVehicle(license, arrTime, type);
                        out.println(response);
                        NotificationBroadcaster.broadcast("Vehicle Parked: " + license + " (" + type + ")");
                        break;

                    case "BILL":
                        int custId = Integer.parseInt(parts[1]);
                        String bill = DBHelper.printBill(custId);
                        out.println(bill);
                        NotificationBroadcaster.broadcast("Bill Paid for Customer: " + custId);
                        break;

                    case "UPDATE_RATES":
                        int rate2 = Integer.parseInt(parts[1]);
                        int rate4 = Integer.parseInt(parts[2]);
                        String result = DBHelper.updateRates(rate2, rate4);
                        out.println(result);
                        NotificationBroadcaster.broadcast("Updated Rates: 2W = ₹" + rate2 + ", 4W = ₹" + rate4);
                        break;

                    case "GET_RECORDS":
                        String filterJson = request.substring("GET_RECORDS ".length());
                        String records = DBHelper.getFilteredRecords(filterJson);
                        out.println(records);
                        break;

                    case "GET_CUSTOMERS":
                        String filter = parts[1];
                        String customerData = DBHelper.getCustomers(filter);
                        out.println(customerData);
                        break;

                    case "REGISTER_ADMIN":
                        ServerMain.adminClients.add(socket.getInetAddress());
                        break;

                    default:
                        out.println("ERROR: Unknown command");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}