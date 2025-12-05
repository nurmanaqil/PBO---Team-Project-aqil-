package controller;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import model.Booking;
import model.BookingStatus;
import model.User;
import model.UserRole;

/**
 * DatabaseManager - Handles all SQLite database operations
 * 
 * Features:
 * - Auto-creates database and tables on first run
 * - Inserts default users and rooms
 * - CRUD operations for bookings
 * - User authentication
 * - Query methods with proper indexing
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:booking_fatisda.db";
    private static Connection conn;

    /**
     * Initialize database connection and create tables if needed
     */
    public static void initialize() {
        try {
            conn = DriverManager.getConnection(DB_URL);
            createTables();
            insertDefaultData();
            System.out.println("✅ Database initialized successfully");
        } catch (SQLException e) {
            System.err.println("❌ Database initialization failed!");
            e.printStackTrace();
        }
    }

    /**
     * Create tables if they don't exist
     */
    private static void createTables() throws SQLException {
        String createUsers = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                fullname TEXT NOT NULL,
                role TEXT NOT NULL
            )
        """;

        String createRooms = """
            CREATE TABLE IF NOT EXISTS rooms (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL
            )
        """;

        String createBookings = """
            CREATE TABLE IF NOT EXISTS bookings (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                room_id TEXT NOT NULL,
                date TEXT NOT NULL,
                start_time TEXT NOT NULL,
                end_time TEXT NOT NULL,
                purpose TEXT NOT NULL,
                borrower TEXT NOT NULL,
                status TEXT NOT NULL,
                FOREIGN KEY (room_id) REFERENCES rooms(id)
            )
        """;

        String createIndex = """
            CREATE INDEX IF NOT EXISTS idx_bookings_room_date 
            ON bookings(room_id, date)
        """;

        Statement stmt = conn.createStatement();
        stmt.execute(createUsers);
        stmt.execute(createRooms);
        stmt.execute(createBookings);
        stmt.execute(createIndex);
        
        System.out.println("✅ Tables created/verified");
    }

    /**
     * Insert default users and rooms if database is empty
     */
    private static void insertDefaultData() throws SQLException {
        // Check if users exist
        String checkUser = "SELECT COUNT(*) FROM users";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(checkUser);
        
        if (rs.next() && rs.getInt(1) == 0) {
            String insertUsers = """
                INSERT INTO users (username, password, fullname, role) VALUES
                ('admin', 'admin123', 'Administrator', 'ADMIN'),
                ('mhs', 'mhs123', 'Mahasiswa Demo', 'MAHASISWA')
            """;
            stmt.execute(insertUsers);
            System.out.println("✅ Default users inserted");
        }

        // Check if rooms exist
        String checkRooms = "SELECT COUNT(*) FROM rooms";
        rs = stmt.executeQuery(checkRooms);
        
        if (rs.next() && rs.getInt(1) == 0) {
            String insertRooms = """
                INSERT INTO rooms (id, name) VALUES
                ('R_B4_11', 'R. B4. 11'),
                ('R_B4_10', 'R. B4. 10'),
                ('R_B4_08', 'R. B4. 08'),
                ('R_B4_04', 'R. B4. 04'),
                ('R_B4_06', 'R. B4. 06'),
                ('R_B4_12', 'R. B4. 12'),
                ('R_B4_05', 'R. B4. 05'),
                ('LAB_TIK_1', 'Lab. TIK 1'),
                ('LAB_TIK_2', 'Lab. TIK 2'),
                ('LAB_TIK_3', 'Lab. TIK 3'),
                ('LAB_TIK_4', 'Lab. TIK 4')
            """;
            stmt.execute(insertRooms);
            System.out.println("✅ Default rooms inserted (11 rooms)");
        } else {
            // Ensure Lab TIK 2 and 4 exist (for existing databases)
            String checkLabTik2 = "SELECT COUNT(*) FROM rooms WHERE id = 'LAB_TIK_2'";
            rs = stmt.executeQuery(checkLabTik2);
            if (rs.next() && rs.getInt(1) == 0) {
                String insertMissing = """
                    INSERT OR IGNORE INTO rooms (id, name) VALUES
                    ('LAB_TIK_2', 'Lab. TIK 2'),
                    ('LAB_TIK_4', 'Lab. TIK 4')
                """;
                stmt.execute(insertMissing);
                System.out.println("✅ Added missing Lab TIK 2 and 4");
            }
        }
    }

    /**
     * Authenticate user credentials
     * 
     * @param username User's username
     * @param password User's password (plaintext)
     * @return User object if valid, null if invalid
     */
    public static User authenticateUser(String username, String password) {
        try {
            String query = "SELECT * FROM users WHERE username = ? AND password = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("fullname"),
                    UserRole.valueOf(rs.getString("role"))
                );
            }
        } catch (SQLException e) {
            System.err.println("❌ Authentication error");
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Create a new booking
     * 
     * @param roomId Room ID
     * @param date Booking date
     * @param startTime Start time
     * @param endTime End time
     * @param purpose Purpose of booking
     * @param borrower Name of borrower
     * @return Generated booking ID, or -1 if failed
     */
    public static int createBooking(String roomId, LocalDate date, LocalTime startTime, 
                                    LocalTime endTime, String purpose, String borrower) {
        return createBookingWithStatus(roomId, date, startTime, endTime, purpose, borrower, BookingStatus.PENDING);
    }
    
    /**
     * Create a new booking with APPROVED status (for admin direct input)
     * 
     * @param roomId Room ID
     * @param date Booking date
     * @param startTime Start time
     * @param endTime End time
     * @param purpose Purpose of booking
     * @param borrower Name of borrower
     * @return Generated booking ID, or -1 if failed
     */
    public static int createBookingAsApproved(String roomId, LocalDate date, LocalTime startTime, 
                                             LocalTime endTime, String purpose, String borrower) {
        return createBookingWithStatus(roomId, date, startTime, endTime, purpose, borrower, BookingStatus.APPROVED);
    }
    
    /**
     * Internal method to create booking with specific status
     */
    private static int createBookingWithStatus(String roomId, LocalDate date, LocalTime startTime, 
                                               LocalTime endTime, String purpose, String borrower, 
                                               BookingStatus status) {
        try {
            String query = """
                INSERT INTO bookings (room_id, date, start_time, end_time, purpose, borrower, status)
                VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
            PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, roomId);
            pstmt.setString(2, date.toString()); // ISO format: yyyy-MM-dd
            pstmt.setString(3, startTime.toString()); // HH:mm
            pstmt.setString(4, endTime.toString());
            pstmt.setString(5, purpose);
            pstmt.setString(6, borrower);
            pstmt.setString(7, status.toString());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int bookingId = rs.getInt(1);
                    System.out.println("✅ Booking created: ID=" + bookingId + ", Status=" + status);
                    return bookingId;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Failed to create booking");
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Get all bookings for a specific date and time range
     * Only returns bookings that overlap with the given time range
     * 
     * @param date Target date
     * @param startTime Start time
     * @param endTime End time
     * @return List of overlapping bookings
     */
    public static List<Booking> getBookingsByDateAndTime(LocalDate date, LocalTime startTime, LocalTime endTime) {
        List<Booking> bookings = new ArrayList<>();
        try {
            String query = "SELECT * FROM bookings WHERE date = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, date.toString());
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Booking booking = new Booking(
                    rs.getInt("id"),
                    rs.getString("room_id"),
                    LocalDate.parse(rs.getString("date")),
                    LocalTime.parse(rs.getString("start_time")),
                    LocalTime.parse(rs.getString("end_time")),
                    rs.getString("purpose"),
                    rs.getString("borrower"),
                    BookingStatus.valueOf(rs.getString("status"))
                );
                
                // Filter by time overlap
                if (booking.overlaps(date, startTime, endTime)) {
                    bookings.add(booking);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Failed to get bookings");
            e.printStackTrace();
        }
        return bookings;
    }

    /**
     * Get all bookings for a specific room and date
     * 
     * @param roomId Room ID
     * @param date Target date
     * @return List of bookings for the room on that date
     */
    public static List<Booking> getBookingsByRoomAndDate(String roomId, LocalDate date) {
        List<Booking> bookings = new ArrayList<>();
        try {
            String query = "SELECT * FROM bookings WHERE room_id = ? AND date = ? ORDER BY start_time";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, roomId);
            pstmt.setString(2, date.toString());
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                bookings.add(new Booking(
                    rs.getInt("id"),
                    rs.getString("room_id"),
                    LocalDate.parse(rs.getString("date")),
                    LocalTime.parse(rs.getString("start_time")),
                    LocalTime.parse(rs.getString("end_time")),
                    rs.getString("purpose"),
                    rs.getString("borrower"),
                    BookingStatus.valueOf(rs.getString("status"))
                ));
            }
        } catch (SQLException e) {
            System.err.println("❌ Failed to get bookings by room and date");
            e.printStackTrace();
        }
        return bookings;
    }

    /**
     * Get all pending bookings (for admin approval)
     * 
     * @return List of pending bookings ordered by date and time
     */
    public static List<Booking> getPendingBookings() {
        List<Booking> bookings = new ArrayList<>();
        try {
            String query = "SELECT * FROM bookings WHERE status = ? ORDER BY date, start_time";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, BookingStatus.PENDING.toString());
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                bookings.add(new Booking(
                    rs.getInt("id"),
                    rs.getString("room_id"),
                    LocalDate.parse(rs.getString("date")),
                    LocalTime.parse(rs.getString("start_time")),
                    LocalTime.parse(rs.getString("end_time")),
                    rs.getString("purpose"),
                    rs.getString("borrower"),
                    BookingStatus.valueOf(rs.getString("status"))
                ));
            }
            System.out.println("✅ Found " + bookings.size() + " pending bookings");
        } catch (SQLException e) {
            System.err.println("❌ Failed to get pending bookings");
            e.printStackTrace();
        }
        return bookings;
    }

    /**
     * Update booking status (approve/reject)
     * 
     * @param bookingId Booking ID to update
     * @param status New status (APPROVED or REJECTED)
     */
    public static void updateBookingStatus(int bookingId, BookingStatus status) {
        try {
            String query = "UPDATE bookings SET status = ? WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, status.toString());
            pstmt.setInt(2, bookingId);
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("✅ Booking " + bookingId + " status updated to " + status);
            }
        } catch (SQLException e) {
            System.err.println("❌ Failed to update booking status");
            e.printStackTrace();
        }
    }

    /**
     * Get room display name by ID
     * 
     * @param roomId Room ID
     * @return Room display name, or roomId if not found
     */
    public static String getRoomName(String roomId) {
        try {
            String query = "SELECT name FROM rooms WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, roomId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (SQLException e) {
            System.err.println("❌ Failed to get room name");
            e.printStackTrace();
        }
        return roomId; // Fallback to ID if name not found
    }

    /**
     * Get all bookings (for debugging/admin view)
     * 
     * @return List of all bookings
     */
    public static List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        try {
            String query = "SELECT * FROM bookings ORDER BY date DESC, start_time DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                bookings.add(new Booking(
                    rs.getInt("id"),
                    rs.getString("room_id"),
                    LocalDate.parse(rs.getString("date")),
                    LocalTime.parse(rs.getString("start_time")),
                    LocalTime.parse(rs.getString("end_time")),
                    rs.getString("purpose"),
                    rs.getString("borrower"),
                    BookingStatus.valueOf(rs.getString("status"))
                ));
            }
        } catch (SQLException e) {
            System.err.println("❌ Failed to get all bookings");
            e.printStackTrace();
        }
        return bookings;
    }

    /**
     * Delete a booking (for admin)
     * 
     * @param bookingId Booking ID to delete
     * @return true if deleted, false if failed
     */
    public static boolean deleteBooking(int bookingId) {
        try {
            String query = "DELETE FROM bookings WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, bookingId);
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("✅ Booking " + bookingId + " deleted");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Failed to delete booking");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Close database connection
     * Call this when application exits
     */
    public static void close() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("✅ Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("❌ Failed to close database connection");
            e.printStackTrace();
        }
    }

    /**
     * Get database connection (for advanced usage)
     * 
     * @return Active database connection
     */
    public static Connection getConnection() {
        return conn;
    }

    /**
     * Check if database is connected
     * 
     * @return true if connected, false otherwise
     */
    public static boolean isConnected() {
        try {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}