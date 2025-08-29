# Parking System (Computer Networks Course Project)

**Team:** Shreya Dhaytonde, Tejas Desale, Tejas Deshmukh, Swapnil Hajare, Shreya Damkondwar

**Course:** Computer Networks

---

## Project Overview

This is a client–server Parking Management System implemented in Java as a course project for Computer Networks. The system provides a GUI-based client for parking operations and a multi-threaded TCP server that persists data in a MySQL database. The server also broadcasts real-time notifications to registered admin dashboards via UDP.


## Key Features

- Park a vehicle (assign available spot)
- Generate bill for a customer and record payment
- Update parking rates (2-wheeler / 4-wheeler)
- Retrieve filtered records and customer lists
- Admin registration for UDP notifications (real-time events)
- GUI client (Swing) with controls to perform operations
- JSON used for some responses / filters
- Multi-threaded server handling multiple clients concurrently
- Persistent storage using MySQL (JDBC)


## Technologies & Libraries Used

- Java (JDK 8+ recommended)
- Java Swing (GUI components: JFrame, JTable, JComboBox, etc.)
- Sockets (TCP for client-server RPC; UDP for broadcasts)
- JDBC (MySQL Connector/J)
- org.json (JSON handling)
- JCalendar (date chooser in GUI)
- MySQL (relational database)

**Third-party JARs included:**
- `mysql-connector-java-8.0.29.jar`  (or other MySQL Connector/J)
- `mysql-connector-j-9.2.0.jar` (alternate connector - you only need one)
- `jcalendar-1.4.jar`
- `json-20140107.jar`


## Architecture (high level)

- `ServerMain` — TCP server entrypoint, listens on a configured TCP port.
- `ClientHandler` — per-client runnable that parses commands and invokes DB helper.
- `NotificationBroadcaster` — sends UDP packets to registered admin clients.
- `DBHelper` — centralized database access layer (JDBC calls, JSON building).
- `TCPClient` / `ClientUI` — GUI-side client that interacts with the server over TCP and can register for UDP notifications.
- `shared.Config` — centralized configuration (ports, DB URL, credentials).


## Pre-requisites

- Java JDK 8 or higher installed and `JAVA_HOME` configured.
- MySQL Server installed and running.
- An IDE (recommended): IntelliJ IDEA or Eclipse (any Java IDE will work).
- The listed JAR files (put them into a `lib/` folder in the project or add to your IDE project classpath).


## How to Run (IDE)

1. Create a new Java project (or import the existing project) in your IDE (IntelliJ / Eclipse).
2. Add the JAR files to the project classpath (Project Settings -> Libraries).
3. Ensure `shared/Config.java` has the correct DB credentials and host/ports for your setup.
4. Run `server.ServerMain` (this starts the TCP server on port 5000).
5. Run one or more instances of the GUI client: `client.ClientUI` (or run `client.TCPClient` depending on your run configuration).