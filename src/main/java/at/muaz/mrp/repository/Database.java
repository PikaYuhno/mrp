package at.muaz.mrp.repository;

import java.sql.*;

public class Database {
    private final String url, user, pass;

    public Database(String url, String user, String pass) {
        this.url = url;
        this.user = user;
        this.pass = pass;
    }

    public Connection get() throws SQLException {
        return DriverManager.getConnection(url, user, pass);
    }
}