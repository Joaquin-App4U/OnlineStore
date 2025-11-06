package onlinestore.persistence;

import java.sql.*;
import java.util.Properties;

public final class DB {
    private static String url     = "jdbc:mysql://localhost:3306/online_store?useSSL=false&serverTimezone=UTC";
    private static String user    = "root";
    private static String pass    = "root";

    private DB() {}

    public static void configure(String jdbcUrl, String username, String password) {
        url = jdbcUrl; user = username; pass = password;
    }

    public static Connection getConnection() throws SQLException {
        // Puedes migrar a un DataSource/Pooled más adelante
        Properties props = new Properties();
        props.setProperty("user", user);
        props.setProperty("password", pass);
        props.setProperty("characterEncoding", "utf8");
        props.setProperty("useUnicode", "true");
        return DriverManager.getConnection(url, props);
    }
}
