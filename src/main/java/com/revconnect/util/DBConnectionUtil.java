package com.revconnect.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.InputStream;

public class DBConnectionUtil {

    private static final String PROPERTIES_FILE = "application.properties";

    private static String url;
    private static String username;
    private static String password;

    static {
        try (InputStream input =
                     DBConnectionUtil.class
                             .getClassLoader()
                             .getResourceAsStream(PROPERTIES_FILE)) {

            Properties properties = new Properties();
            properties.load(input);

            url = properties.getProperty("db.url");
            username = properties.getProperty("db.username");
            password = properties.getProperty("db.password");

            Class.forName("oracle.jdbc.driver.OracleDriver");

        } catch (Exception e) {
            throw new RuntimeException("Failed to load database configuration", e);
        }
    }

    // 🔴 THIS METHOD MUST EXIST
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(url, username, password);
        conn.setAutoCommit(true);   // 🔥 THIS IS THE FIX
        return conn;
    }
}
