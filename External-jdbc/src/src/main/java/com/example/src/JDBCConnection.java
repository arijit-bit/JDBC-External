package com.example.src;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class JDBCConnection {
    public static void main(String[] args) {

        // MySQL connection details
        String url = "jdbc:mysql://localhost:3306/your_database_name";
        String user = "root";
        String password = "your_mysql_password";

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");


            Connection con = DriverManager.getConnection(url, user, password);

            System.out.println("Connected Successfully to MySQL!");

            con.close();
        }
        catch (ClassNotFoundException e) {
            System.out.println("MySQL Driver not found!");
            e.printStackTrace();
        }
        catch (SQLException e) {
            System.out.println("Connection Failed!");
            e.printStackTrace();
        }
    }
}
