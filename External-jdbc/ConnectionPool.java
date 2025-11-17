import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple connection pool implementation
 * For production, use frameworks like HikariCP or Apache DBCP
 */
public class ConnectionPool {
    private String url;
    private String user;
    private String password;
    private List<Connection> connectionPool;
    private List<Connection> usedConnections = new ArrayList<>();
    private static int INITIAL_POOL_SIZE = 5;
    private static int MAX_POOL_SIZE = 10;
    
    /**
     * Create a connection pool
     */
    public static ConnectionPool create(String url, String user, String password) throws SQLException {
        List<Connection> pool = new ArrayList<>(INITIAL_POOL_SIZE);
        for (int i = 0; i < INITIAL_POOL_SIZE; i++) {
            pool.add(createConnection(url, user, password));
        }
        return new ConnectionPool(url, user, password, pool);
    }
    
    private ConnectionPool(String url, String user, String password, List<Connection> connectionPool) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.connectionPool = connectionPool;
    }
    
    /**
     * Get a connection from the pool
     */
    public synchronized Connection getConnection() throws SQLException {
        if (connectionPool.isEmpty()) {
            if (usedConnections.size() < MAX_POOL_SIZE) {
                connectionPool.add(createConnection(url, user, password));
            } else {
                throw new SQLException("Maximum pool size reached, no available connections!");
            }
        }
        
        Connection connection = connectionPool.remove(connectionPool.size() - 1);
        
        // Check if connection is still valid
        if (!connection.isValid(3)) {
            connection = createConnection(url, user, password);
        }
        
        usedConnections.add(connection);
        return connection;
    }
    
    /**
     * Release a connection back to the pool
     */
    public synchronized boolean releaseConnection(Connection connection) {
        connectionPool.add(connection);
        return usedConnections.remove(connection);
    }
    
    /**
     * Create a new database connection
     */
    private static Connection createConnection(String url, String user, String password) throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
    
    /**
     * Get the size of the connection pool
     */
    public int getSize() {
        return connectionPool.size() + usedConnections.size();
    }
    
    /**
     * Get available connections count
     */
    public int getAvailableConnections() {
        return connectionPool.size();
    }
    
    /**
     * Shutdown the connection pool
     */
    public void shutdown() throws SQLException {
        usedConnections.forEach(this::releaseConnection);
        for (Connection c : connectionPool) {
            c.close();
        }
        connectionPool.clear();
    }
    
    /**
     * Example usage
     */
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/testdb";
        String user = "root";
        String password = "password";
        
        try {
            // Create connection pool
            ConnectionPool pool = ConnectionPool.create(url, user, password);
            System.out.println("Connection pool created with size: " + pool.getSize());
            
            // Get connections from pool
            Connection conn1 = pool.getConnection();
            Connection conn2 = pool.getConnection();
            System.out.println("Available connections: " + pool.getAvailableConnections());
            
            // Use connections for database operations
            // ... perform database operations ...
            
            // Release connections back to pool
            pool.releaseConnection(conn1);
            pool.releaseConnection(conn2);
            System.out.println("Available connections after release: " + pool.getAvailableConnections());
            
            // Shutdown pool
            pool.shutdown();
            System.out.println("Connection pool shutdown.");
            
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
