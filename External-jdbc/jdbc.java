import java.sql.*;

public class jdbc {
    // Database credentials - Update these with your database details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/testdb";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "password";

    public static void main(String[] args) {
        jdbc example = new jdbc();
        
        // Test database operations
        try (Connection conn = example.getConnection()) {
            System.out.println("Database connected successfully!");
            
            // Create table
            example.createTable(conn);
            
            // Insert records
            example.insertRecord(conn, "John Doe", "john@example.com", 30);
            example.insertRecord(conn, "Jane Smith", "jane@example.com", 25);
            
            // Read all records
            example.readAllRecords(conn);
            
            // Update a record
            example.updateRecord(conn, 1, "John Updated", "johnupdated@example.com", 31);
            
            // Read all records again
            example.readAllRecords(conn);
            
            // Delete a record
            example.deleteRecord(conn, 2);
            
            // Read all records after deletion
            example.readAllRecords(conn);
            
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Get database connection
    public Connection getConnection() throws SQLException {
        try {
            // Load JDBC driver (optional for JDBC 4.0+)
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("JDBC Driver not found: " + e.getMessage());
        }
        
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    // CREATE - Create table
    public void createTable(Connection conn) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                     "id INT AUTO_INCREMENT PRIMARY KEY, " +
                     "name VARCHAR(100) NOT NULL, " +
                     "email VARCHAR(100) UNIQUE NOT NULL, " +
                     "age INT, " +
                     "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("Table 'users' created successfully.");
        }
    }

    // CREATE - Insert record using PreparedStatement (prevents SQL injection)
    public void insertRecord(Connection conn, String name, String email, int age) throws SQLException {
        String sql = "INSERT INTO users (name, email, age) VALUES (?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setInt(3, age);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    System.out.println("Record inserted successfully with ID: " + generatedKeys.getInt(1));
                }
            }
        }
    }

    // READ - Read all records
    public void readAllRecords(Connection conn) throws SQLException {
        String sql = "SELECT id, name, email, age, created_at FROM users";
        
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            System.out.println("\n--- Users List ---");
            System.out.printf("%-5s %-20s %-30s %-5s %-20s%n", "ID", "Name", "Email", "Age", "Created At");
            System.out.println("=".repeat(80));
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                int age = rs.getInt("age");
                Timestamp createdAt = rs.getTimestamp("created_at");
                
                System.out.printf("%-5d %-20s %-30s %-5d %-20s%n", id, name, email, age, createdAt);
            }
            System.out.println();
        }
    }

    // UPDATE - Update a record
    public void updateRecord(Connection conn, int id, String name, String email, int age) throws SQLException {
        String sql = "UPDATE users SET name = ?, email = ?, age = ? WHERE id = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setInt(3, age);
            pstmt.setInt(4, id);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("Record with ID " + id + " updated successfully.");
            } else {
                System.out.println("No record found with ID " + id);
            }
        }
    }

    // DELETE - Delete a record
    public void deleteRecord(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("Record with ID " + id + " deleted successfully.");
            } else {
                System.out.println("No record found with ID " + id);
            }
        }
    }
}
