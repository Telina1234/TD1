package hei.td;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;

public class App {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/product_management_db";
        String user = "product_manager_user";
        String password = "123456";

        String sql = "SELECT id, name, price, creation_datetime FROM product ORDER BY id LIMIT 10";

        System.out.println("Connexion à la base: " + url);

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("id | name | price | creation_datetime");
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                BigDecimal price = rs.getBigDecimal("price");
                Timestamp ts = rs.getTimestamp("creation_datetime");
                LocalDateTime created = ts != null ? ts.toLocalDateTime() : null;

                System.out.printf("%d | %s | %s | %s%n", id, name, price, created);
            }

        } catch (SQLException e) {
            System.err.println("Erreur JDBC :");
            e.printStackTrace();
        }
    }
}
