import java.sql.*;

public class AdvancedJDBC {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/testdb";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "password";
    
    public static void main(String[] args) {
        AdvancedJDBC example = new AdvancedJDBC();
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            System.out.println("Connected to database!");
            
            // Demonstrate transaction management
            example.transactionExample(conn);
            
            // Demonstrate batch processing
            example.batchInsertExample(conn);
            
            // Demonstrate stored procedure call
            example.callStoredProcedure(conn);
            
            // Demonstrate result set metadata
            example.resultSetMetadataExample(conn);
            
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Transaction management example - ensures atomicity
     */
    public void transactionExample(Connection conn) throws SQLException {
        System.out.println("\n=== Transaction Example ===");
        
        // Disable auto-commit to start transaction
        conn.setAutoCommit(false);
        
        try {
            String insertSQL = "INSERT INTO users (name, email, age) VALUES (?, ?, ?)";
            
            try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
                // First insert
                pstmt.setString(1, "Transaction User 1");
                pstmt.setString(2, "trans1@example.com");
                pstmt.setInt(3, 28);
                pstmt.executeUpdate();
                
                // Second insert
                pstmt.setString(1, "Transaction User 2");
                pstmt.setString(2, "trans2@example.com");
                pstmt.setInt(3, 32);
                pstmt.executeUpdate();
                
                // Commit transaction if all operations succeed
                conn.commit();
                System.out.println("Transaction committed successfully.");
            }
        } catch (SQLException e) {
            // Rollback transaction if any operation fails
            conn.rollback();
            System.err.println("Transaction rolled back due to error: " + e.getMessage());
            throw e;
        } finally {
            // Re-enable auto-commit
            conn.setAutoCommit(true);
        }
    }
    
    /**
     * Batch processing example - efficiently insert multiple records
     */
    public void batchInsertExample(Connection conn) throws SQLException {
        System.out.println("\n=== Batch Insert Example ===");
        
        String sql = "INSERT INTO users (name, email, age) VALUES (?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Add multiple batches
            for (int i = 1; i <= 5; i++) {
                pstmt.setString(1, "Batch User " + i);
                pstmt.setString(2, "batchuser" + i + "@example.com");
                pstmt.setInt(3, 20 + i);
                pstmt.addBatch();
            }
            
            // Execute all batches at once
            int[] results = pstmt.executeBatch();
            System.out.println("Batch insert completed. Records inserted: " + results.length);
        }
    }
    
    /**
     * Callable statement example - call stored procedures
     */
    public void callStoredProcedure(Connection conn) throws SQLException {
        System.out.println("\n=== Stored Procedure Example ===");
        
        // First create a simple stored procedure
        String createProcedure = 
            "CREATE PROCEDURE IF NOT EXISTS getUserCount() " +
            "BEGIN " +
            "  SELECT COUNT(*) as total FROM users; " +
            "END";
        
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(createProcedure);
            System.out.println("Stored procedure created.");
        }
        
        // Call the stored procedure
        try (CallableStatement cstmt = conn.prepareCall("{CALL getUserCount()}")) {
            ResultSet rs = cstmt.executeQuery();
            if (rs.next()) {
                System.out.println("Total users count: " + rs.getInt("total"));
            }
        } catch (SQLException e) {
            System.err.println("Error calling stored procedure: " + e.getMessage());
        }
    }
    
    /**
     * Result set metadata example - get information about query results
     */
    public void resultSetMetadataExample(Connection conn) throws SQLException {
        System.out.println("\n=== ResultSet Metadata Example ===");
        
        String sql = "SELECT * FROM users LIMIT 1";
        
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            // Get metadata
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            System.out.println("Table has " + columnCount + " columns:");
            System.out.println("-".repeat(80));
            
            for (int i = 1; i <= columnCount; i++) {
                String columnName = metaData.getColumnName(i);
                String columnType = metaData.getColumnTypeName(i);
                int columnSize = metaData.getColumnDisplaySize(i);
                boolean isNullable = metaData.isNullable(i) == ResultSetMetaData.columnNullable;
                
                System.out.printf("Column %d: %s (%s, size: %d, nullable: %s)%n", 
                    i, columnName, columnType, columnSize, isNullable);
            }
        }
    }
    
    /**
     * Scrollable and updatable ResultSet example
     */
    public void scrollableResultSetExample(Connection conn) throws SQLException {
        System.out.println("\n=== Scrollable ResultSet Example ===");
        
        String sql = "SELECT id, name, email FROM users";
        
        // Create scrollable and updatable result set
        try (Statement stmt = conn.createStatement(
                ResultSet.TYPE_SCROLL_INSENSITIVE, 
                ResultSet.CONCUR_UPDATABLE);
             ResultSet rs = stmt.executeQuery(sql)) {
            
            // Move to last row
            if (rs.last()) {
                System.out.println("Last user: " + rs.getString("name"));
            }
            
            // Move to first row
            if (rs.first()) {
                System.out.println("First user: " + rs.getString("name"));
            }
            
            // Move to specific row
            if (rs.absolute(2)) {
                System.out.println("Second user: " + rs.getString("name"));
            }
            
            // Navigate relative positions
            rs.relative(-1); // Move back one row
            System.out.println("Previous user: " + rs.getString("name"));
        }
    }
}
