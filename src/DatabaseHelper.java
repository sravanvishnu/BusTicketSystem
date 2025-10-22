import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper {
    // Database file path
    private static final String DB_URL = "jdbc:sqlite:bus_ticket_system.db";

    // Method to establish a database connection
    public static Connection connect() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return conn;
    }

    // Method to create the necessary tables if they don't exist
    public static void initializeDatabase() {
        String sqlUsers = "CREATE TABLE IF NOT EXISTS users (\n"
                + "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + "    username TEXT NOT NULL UNIQUE,\n"
                + "    password TEXT NOT NULL\n"
                + ");";

        String sqlRoutes = "CREATE TABLE IF NOT EXISTS routes (\n"
                + "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + "    source TEXT NOT NULL,\n"
                + "    destination TEXT NOT NULL,\n"
                + "    fare_day REAL NOT NULL,\n"
                + "    fare_night REAL NOT NULL\n"
                + ");";

        String sqlBookings = "CREATE TABLE IF NOT EXISTS bookings (\n"
                + "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + "    passenger_name TEXT NOT NULL,\n"
                + "    age INTEGER NOT NULL,\n"
                + "    category TEXT NOT NULL,\n"
                + "    route_id INTEGER NOT NULL,\n"
                + "    travel_type TEXT NOT NULL, \n"
                + "    seat_number INTEGER NOT NULL, \n"
                + "    final_fare REAL NOT NULL, \n"
                + "    FOREIGN KEY (route_id) REFERENCES routes(id)\n"
                + ");";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            // Create tables
            stmt.execute(sqlUsers);
            stmt.execute(sqlRoutes);
            stmt.execute(sqlBookings);
            System.out.println("Database and tables initialized successfully.");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    // --- Methods for Managing Routes ---

    /**
     * Inserts a new route into the database.
     */
    public static void insertRoute(String source, String destination, double fareDay, double fareNight) {
        String sql = "INSERT INTO routes(source, destination, fare_day, fare_night) VALUES(?,?,?,?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, source);
            pstmt.setString(2, destination);
            pstmt.setDouble(3, fareDay);
            pstmt.setDouble(4, fareNight);
            pstmt.executeUpdate();
            System.out.println("Route added: " + source + " to " + destination);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Fetches all routes from the database.
     * We'll use this to populate dropdowns and tables.
     */
    public static List<String[]> getAllRoutes() {
        List<String[]> routes = new ArrayList<>();
        String sql = "SELECT id, source, destination, fare_day, fare_night FROM routes";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                routes.add(new String[]{
                        rs.getString("id"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        String.valueOf(rs.getDouble("fare_day")),
                        String.valueOf(rs.getDouble("fare_night"))
                });
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return routes;
    }

    /**
     * Gets a specific route by its source and destination.
     * We'll need this to calculate fares during booking.
     */
    public static double[] getRouteFares(String source, String destination) {
        String sql = "SELECT fare_day, fare_night, id FROM routes WHERE source = ? AND destination = ?";
        
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, source);
            pstmt.setString(2, destination);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                // Returns [fare_day, fare_night, route_id]
                return new double[]{
                    rs.getDouble("fare_day"), 
                    rs.getDouble("fare_night"),
                    rs.getDouble("id")
                };
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return null; // No route found
    }

    // --- Methods for Booking ---

    /**
     * Gets the next available seat number for a given route and travel type.
     * This is a simple implementation that just counts existing bookings.
     */
    private static int getNextSeatNumber(int routeId, String travelType) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE route_id = ? AND travel_type = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, routeId);
            pstmt.setString(2, travelType);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) + 1; // Returns (current count + 1)
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return 1; // Default to 1 if error or no bookings
    }


    /**
     * Inserts a new booking into the database.
     */
    public static boolean insertBooking(String name, int age, String category, int routeId, String travelType, double finalFare) {
        // Get the next seat number
        int seatNumber = getNextSeatNumber(routeId, travelType);
        
        String sql = "INSERT INTO bookings(passenger_name, age, category, route_id, travel_type, seat_number, final_fare) VALUES(?,?,?,?,?,?,?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setInt(2, age);
            pstmt.setString(3, category);
            pstmt.setInt(4, routeId);
            pstmt.setString(5, travelType);
            pstmt.setInt(6, seatNumber);
            pstmt.setDouble(7, finalFare);
            pstmt.executeUpdate();
            
            System.out.println("Booking successful for " + name + ", Seat: " + seatNumber);
            return true;
        } catch (SQLException e) {
            System.out.println("Booking failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Fetches all bookings with route details for display.
     */
    public static List<String[]> getAllBookings() {
        List<String[]> bookings = new ArrayList<>();
        // SQL query to join bookings and routes tables
        String sql = "SELECT b.id, b.passenger_name, b.age, b.category, " +
                     "r.source, r.destination, b.travel_type, b.seat_number, b.final_fare " +
                     "FROM bookings b " +
                     "JOIN routes r ON b.route_id = r.id " +
                     "ORDER BY b.id DESC"; // Show newest bookings first

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                bookings.add(new String[]{
                        rs.getString("id"),
                        rs.getString("passenger_name"),
                        rs.getString("age"),
                        rs.getString("category"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getString("travel_type"),
                        rs.getString("seat_number"),
                        String.format("%.2f", rs.getDouble("final_fare")) // Format fare to 2 decimal places
                });
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return bookings;
    }
}
