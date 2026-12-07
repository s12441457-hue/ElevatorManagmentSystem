package com.mycompany.elevatormanagmentsystem.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
        "jdbc:postgresql://localhost:5432/Elevator_System_DB";
    private static final String USER = "postgres";
    private static final String PASSWORD = "1122334455";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
