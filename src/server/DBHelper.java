package server;

import java.sql.*;
import java.time.*;
import org.json.JSONObject;
import org.json.JSONArray;
import shared.Config;

public class DBHelper {
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(Config.DB_URL, Config.DB_USER, Config.DB_PASSWORD);
    }

    public static String parkVehicle(String license, String arrTime, String vehicleType) throws SQLException {
        try (Connection con = connect()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT Spot_ID FROM spot WHERE Is_Available = TRUE LIMIT 1");

            if (!rs.next()) return "No available spots!";

            int spotId = rs.getInt("Spot_ID");
            String currentDate = java.time.LocalDate.now().toString();

            st.executeUpdate("INSERT INTO customer (License_No, Spot_Assigned, Arr_Date, Arr_Time, Vehicle_Type) VALUES ('"
                            + license + "', " + spotId + ", '" + currentDate + "', '" + arrTime + "', '" + vehicleType + "')",
                    Statement.RETURN_GENERATED_KEYS);

            ResultSet key = st.getGeneratedKeys();
            int custId = key.next() ? key.getInt(1) : -1;

            st.executeUpdate("UPDATE spot SET Is_Available = FALSE WHERE Spot_ID = " + spotId);

            return "PARKED: Spot " + spotId + ", Cust_ID " + custId;
        }
    }

    public static String getCustomers(String filter) {
        StringBuilder query = new StringBuilder("SELECT Cust_ID, License_No, Vehicle_Type, Spot_Assigned, Arr_Date, Arr_Time, Is_Active FROM customer");
        if (filter.equals("active")) {
            query.append(" WHERE Is_Active = TRUE");
        } else if (filter.equals("inactive")) {
            query.append(" WHERE Is_Active = FALSE");
        }

        JSONArray records = new JSONArray();

        try (Connection con = connect(); Statement st = con.createStatement()) {
            ResultSet rs = st.executeQuery(query.toString());
            while (rs.next()) {
                JSONArray row = new JSONArray();
                row.put(rs.getInt("Cust_ID"));
                row.put(rs.getString("License_No"));
                row.put(rs.getString("Vehicle_Type"));
                row.put(rs.getInt("Spot_Assigned"));
                row.put(rs.getDate("Arr_Date").toString());
                row.put(rs.getTime("Arr_Time").toString());
                row.put(rs.getBoolean("Is_Active") ? "Currently Parked" : "Departed");
                records.put(row);
            }
        } catch (Exception e) {
            return "[]";
        }

        return records.toString();
    }


    public static String printBill(int custId) throws SQLException {
        try (Connection con = connect()) {
            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery("SELECT Arr_Time, Spot_Assigned, Vehicle_Type FROM customer WHERE Cust_ID = " + custId + " AND Is_Active = TRUE");
            if (!rs.next()) return "Invalid or already billed customer.";

            LocalTime arrTime = LocalTime.parse(rs.getString("Arr_Time"));
            int spotId = rs.getInt("Spot_Assigned");
            String vehicleType = rs.getString("Vehicle_Type");

            LocalTime depTime = LocalTime.now();
            long minutes = Duration.between(arrTime, depTime).toMinutes();
            int hours = (int)Math.ceil(minutes / 60.0);

            ResultSet rs2 = st.executeQuery("SELECT Rate_2W, Rate_4W FROM settings WHERE ID = 1");
            rs2.next();
            int rate = vehicleType.equals("2-wheeler") ? rs2.getInt("Rate_2W") : rs2.getInt("Rate_4W");

            int total = rate * hours;
            String payDate = java.time.LocalDate.now().toString();

            st.executeUpdate("INSERT INTO payment (Cust_ID, Dep_Time, Pay_Date, Amount) VALUES (" + custId + ", '"
                    + depTime + "', '" + payDate + "', " + total + ")");

            st.executeUpdate("UPDATE customer SET Is_Active = FALSE WHERE Cust_ID = " + custId);
            st.executeUpdate("UPDATE spot SET Is_Available = TRUE WHERE Spot_ID = " + spotId);

            return "BILLED: Amount = Rs. " + total + ", Spot = " + spotId;
        }
    }

    public static String updateRates(int rate2W, int rate4W) {
        try (Connection con = connect()) {
            PreparedStatement ps = con.prepareStatement("UPDATE settings SET Rate_2W = ?, Rate_4W = ? WHERE ID = 1");
            ps.setInt(1, rate2W);
            ps.setInt(2, rate4W);
            int updated = ps.executeUpdate();
            return updated > 0 ? "Rates updated successfully." : "Failed to update rates.";
        } catch (SQLException e) {
            return "Error: " + e.getMessage();
        }
    }

    public static String getFilteredRecords(String filterJson) {
        StringBuilder query = new StringBuilder("SELECT c.Cust_ID, c.License_No, c.Vehicle_Type, c.Spot_Assigned, CONCAT(c.Arr_Date, ' ', c.Arr_Time) AS ArrTime, CONCAT(p.Pay_Date, ' ', p.Dep_Time) AS DepTime, p.Amount FROM customer c JOIN payment p ON c.Cust_ID = p.Cust_ID WHERE 1=1");
        JSONArray records = new JSONArray();

        try (Connection con = connect()) {
            JSONObject filter = new JSONObject(filterJson);

            String type = filter.optString("vehicleType", "All");
            String fromArrTime = filter.optString("fromArr", "");
            String toArrTime = filter.optString("toArr", "");
            String fromDepTime = filter.optString("fromDep", "");
            String toDepTime = filter.optString("toDep", "");

            String fromArrDate = filter.optString("fromArrDate", "");
            String toArrDate = filter.optString("toArrDate", "");
            String fromDepDate = filter.optString("fromDepDate", "");
            String toDepDate = filter.optString("toDepDate", "");

            if (!type.equals("All")) query.append(" AND c.Vehicle_Type = '" + type + "'");
            if (!fromArrDate.isEmpty()) query.append(" AND c.Arr_Date >= '" + fromArrDate + "'");
            if (!toArrDate.isEmpty()) query.append(" AND c.Arr_Date <= '" + toArrDate + "'");
            if (!fromArrTime.isEmpty()) query.append(" AND c.Arr_Time >= '" + fromArrTime + "'");
            if (!toArrTime.isEmpty()) query.append(" AND c.Arr_Time <= '" + toArrTime + "'");
            if (!fromDepDate.isEmpty()) query.append(" AND p.Pay_Date >= '" + fromDepDate + "'");
            if (!toDepDate.isEmpty()) query.append(" AND p.Pay_Date <= '" + toDepDate + "'");
            if (!fromDepTime.isEmpty()) query.append(" AND p.Dep_Time >= '" + fromDepTime + "'");
            if (!toDepTime.isEmpty()) query.append(" AND p.Dep_Time <= '" + toDepTime + "'");

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query.toString());

            while (rs.next()) {
                JSONArray row = new JSONArray();
                row.put(rs.getInt("Cust_ID"));
                row.put(rs.getString("License_No"));
                row.put(rs.getString("Vehicle_Type"));
                row.put(rs.getInt("Spot_Assigned"));
                row.put(rs.getString("ArrTime"));
                row.put(rs.getString("DepTime"));
                row.put(rs.getInt("Amount"));
                records.put(row);
            }
        } catch (Exception e) {
            return "[]";
        }

        return records.toString();
    }

}
