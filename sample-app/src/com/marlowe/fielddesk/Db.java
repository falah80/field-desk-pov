package com.marlowe.fielddesk;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Db {
    private Db() {
    }

    public static Connection open() throws SQLException {
        Properties properties = new Properties();
        try (InputStream in = Db.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new SQLException("db.properties is not on the classpath. Copy the example and rebuild.");
            }
            properties.load(in);
        } catch (IOException exception) {
            throw new SQLException("Cannot read db.properties", exception);
        }
        return DriverManager.getConnection(
                properties.getProperty("jdbc.url"),
                properties.getProperty("jdbc.user"),
                properties.getProperty("jdbc.password"));
    }
}
