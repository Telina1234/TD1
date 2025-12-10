
package hei.td;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private final String url;
    private final String user;
    private final String password;

    public DBConnection() {
        this.url = System.getenv().getOrDefault("JDBC_URL", System.getProperty("jdbc.url", "jdbc:postgresql://localhost:5432/mydb"));
        this.user = System.getenv().getOrDefault("JDBC_USER", System.getProperty("jdbc.user", "user"));
        this.password = System.getenv().getOrDefault("JDBC_PASSWORD", System.getProperty("jdbc.password", "password"));
    }

    public Connection getDBConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
