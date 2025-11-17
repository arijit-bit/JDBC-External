import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    // Database configuration constants
    private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/testdb";
    private static final String POSTGRES_URL = "jdbc:postgresql://localhost:5432/testdb";
    private static final String ORACLE_URL = "jdbc:oracle:thin:@localhost:1521:testdb";
    private static final String SQLSERVER_URL = "jdbc:sqlserver://localhost:1433;databaseName=testdb";
    
    private static final String USERNAME = "root";
    private static final String PASSWORD = "password";
    
    // Connection pool settings
    private static final int MAX_CONNECTIONS = 10;
    private static final int CONNECTION_TIMEOUT = 30000; // 30 seconds
    
    /**
     * Get MySQL database connection
     */
    public static Connection getMySQLConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }
        return DriverManager.getConnection(MYSQL_URL, USERNAME, PASSWORD);
    }
    
    /**
     * Get PostgreSQL database connection
     */
    public static Connection getPostgreSQLConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC Driver not found", e);
        }
        return DriverManager.getConnection(POSTGRES_URL, USERNAME, PASSWORD);
    }
    
    /**
     * Get Oracle database connection
     */
    public static Connection getOracleConnection() throws SQLException {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Oracle JDBC Driver not found", e);
        }
        return DriverManager.getConnection(ORACLE_URL, USERNAME, PASSWORD);
    }
    
    /**
     * Get SQL Server database connection
     */
    public static Connection getSQLServerConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQL Server JDBC Driver not found", e);
        }
        return DriverManager.getConnection(SQLSERVER_URL, USERNAME, PASSWORD);
    }
    
    /**
     * Test database connection
     */
    public static boolean testConnection(Connection conn) {
        try {
            return conn != null && !conn.isClosed() && conn.isValid(5);
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Close database connection safely
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("Connection closed successfully.");
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}
