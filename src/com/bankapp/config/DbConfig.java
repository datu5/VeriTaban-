package com.bankapp.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DbConfig {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = DbConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("db.properties okunamadi", e);
        }

        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("PostgreSQL JDBC surucusu bulunamadi", e);
        }
    }

    private DbConfig() {}

    public static Connection getConnection() throws SQLException {
        String url = PROPS.getProperty("db.url", "jdbc:postgresql://localhost:5432/mbank_db");
        String user = PROPS.getProperty("db.user", "postgres");
        String password = PROPS.getProperty("db.password", "");
        return DriverManager.getConnection(url, user, password);
    }
}