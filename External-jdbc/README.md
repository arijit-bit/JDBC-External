# JDBC Examples

This project contains comprehensive JDBC (Java Database Connectivity) examples demonstrating various database operations.

## Files Overview

1. **jdbc.java** - Basic CRUD operations (Create, Read, Update, Delete)
2. **DatabaseConfig.java** - Database configuration and connection utilities
3. **AdvancedJDBC.java** - Advanced features (transactions, batch processing, stored procedures)
4. **ConnectionPool.java** - Simple connection pool implementation

## Prerequisites

### 1. Database Setup
Choose your database and install it:
- **MySQL**: [Download MySQL](https://dev.mysql.com/downloads/)
- **PostgreSQL**: [Download PostgreSQL](https://www.postgresql.org/download/)
- **Oracle**: [Download Oracle Database](https://www.oracle.com/database/technologies/)
- **SQL Server**: [Download SQL Server](https://www.microsoft.com/en-us/sql-server/sql-server-downloads)

### 2. JDBC Driver
Download the appropriate JDBC driver for your database:

**MySQL:**
```xml
<!-- Maven -->
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <version>8.0.33</version>
</dependency>
```

**PostgreSQL:**
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <version>42.6.0</version>
</dependency>
```

**Oracle:**
```xml
<dependency>
    <groupId>com.oracle.database.jdbc</groupId>
    <artifactId>ojdbc8</artifactId>
    <version>21.9.0.0</version>
</dependency>
```

**SQL Server:**
```xml
<dependency>
    <groupId>com.microsoft.sqlserver</groupId>
    <artifactId>mssql-jdbc</artifactId>
    <version>12.2.0.jre11</version>
</dependency>
```

### 3. Create Database
```sql
-- For MySQL
CREATE DATABASE testdb;
USE testdb;

-- For PostgreSQL
CREATE DATABASE testdb;
```

## Configuration

Update the database connection details in each file:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/testdb";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "password";
```

## Running the Examples

### 1. Basic CRUD Operations
```bash
javac jdbc.java
java jdbc
```

This will:
- Create a `users` table
- Insert sample records
- Read all records
- Update a record
- Delete a record

### 2. Advanced Operations
```bash
javac AdvancedJDBC.java
java AdvancedJDBC
```

This demonstrates:
- Transaction management
- Batch processing
- Stored procedures
- ResultSet metadata
- Scrollable ResultSets

### 3. Connection Pool
```bash
javac ConnectionPool.java
java ConnectionPool
```

This shows:
- Creating a connection pool
- Getting connections from the pool
- Releasing connections back to the pool

## Code Examples

### Basic Connection
```java
Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
```

### PreparedStatement (Recommended)
```java
String sql = "INSERT INTO users (name, email) VALUES (?, ?)";
PreparedStatement pstmt = conn.prepareStatement(sql);
pstmt.setString(1, "John Doe");
pstmt.setString(2, "john@example.com");
pstmt.executeUpdate();
```

### Transaction Management
```java
conn.setAutoCommit(false);
try {
    // Perform multiple operations
    stmt1.executeUpdate();
    stmt2.executeUpdate();
    conn.commit();
} catch (SQLException e) {
    conn.rollback();
}
```

### Batch Processing
```java
PreparedStatement pstmt = conn.prepareStatement(sql);
for (int i = 0; i < 1000; i++) {
    pstmt.setString(1, "User " + i);
    pstmt.addBatch();
}
int[] results = pstmt.executeBatch();
```

## Best Practices

1. **Use PreparedStatement** - Prevents SQL injection and improves performance
2. **Use try-with-resources** - Automatically closes resources
3. **Connection Pooling** - Use HikariCP, Apache DBCP, or C3P0 in production
4. **Transaction Management** - Use transactions for multiple related operations
5. **Batch Processing** - Use batches for bulk operations
6. **Close Resources** - Always close Connection, Statement, and ResultSet
7. **Handle Exceptions** - Properly handle SQLException
8. **Avoid String Concatenation** - Use PreparedStatement instead

## Common Issues

### Driver Not Found
```
java.lang.ClassNotFoundException: com.mysql.cj.jdbc.Driver
```
**Solution**: Add JDBC driver to classpath

### Connection Refused
```
java.sql.SQLException: Connection refused
```
**Solution**: Ensure database is running and credentials are correct

### SQL Syntax Error
```
com.mysql.jdbc.exceptions.jdbc4.MySQLSyntaxErrorException
```
**Solution**: Check SQL syntax for your specific database

## Production Recommendations

For production applications, use:
- **Connection Pool**: HikariCP (fastest)
- **ORM Framework**: Hibernate, JPA, MyBatis
- **Database Migration**: Flyway, Liquibase
- **Monitoring**: JMX, metrics, logging

## Resources

- [JDBC API Documentation](https://docs.oracle.com/javase/8/docs/technotes/guides/jdbc/)
- [MySQL JDBC Tutorial](https://dev.mysql.com/doc/connector-j/8.0/en/)
- [PostgreSQL JDBC Documentation](https://jdbc.postgresql.org/documentation/)
- [HikariCP](https://github.com/brettwooldridge/HikariCP) - Production-grade connection pool
