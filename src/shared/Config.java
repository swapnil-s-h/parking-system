package shared;

public class Config {
    // TCP Server (used by clients)
    public static final String SERVER_HOST = "localhost";
    public static final int TCP_PORT = 5000;

    // UDP Broadcast (used by server & admin dashboard)
    public static final int UDP_PORT = 6000;

    // MySQL Database (used by server)
    public static final String DB_URL = "jdbc:mysql://localhost:3306/parking_system_cs";
    public static final String DB_USER = "root";
    public static final String DB_PASSWORD = "Swapnil@#104";

}
