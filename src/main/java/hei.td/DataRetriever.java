package hei.td;

import java.math.BigDecimal;
import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class DataRetriever {
    private final DBConnection dbConnection = new DBConnection();

    public List<Category> getAllCategories() {
        List<Category> result = new ArrayList<>();
        String sql = "SELECT id, name FROM category ORDER BY id";

        try (Connection conn = dbConnection.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Category c = new Category();
                c.setId(rs.getInt("id"));
                c.setName(rs.getString("name"));
                result.add(c);
            }

        } catch (SQLException e) {
            System.err.println("Erreur getAllCategories: " + e.getMessage());
        }
        return result;
    }

    public List<Product> getProductList(int page, int size) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        int offset = (page - 1) * size;

        String sql = """
            SELECT p.id, p.name, p.price, p.creation_datetime,
                   c.id AS cat_id, c.name AS cat_name
            FROM product p
            LEFT JOIN product_category pc ON pc.product_id = p.id
            LEFT JOIN category c ON c.id = pc.category_id
            ORDER BY p.id LIMIT ? OFFSET ?
            """;

        List<Product> products = new ArrayList<>();

        try (Connection conn = dbConnection.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, size);
            ps.setInt(2, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Erreur getProductList: " + e.getMessage());
        }

        return products;
    }

    public List<Product> getProductsByCriteria(String productName, String categoryName, Instant creationMin, Instant creationMax) {

        StringBuilder sql = new StringBuilder("""
            SELECT p.id, p.name, p.price, p.creation_datetime,
                   c.id AS cat_id, c.name AS cat_name
            FROM product p
            LEFT JOIN product_category pc ON pc.product_id = p.id
            LEFT JOIN category c ON c.id = pc.category_id
            """);

        List<Object> params = new ArrayList<>();
        boolean whereAdded = false;

        if (productName != null) {
            sql.append(whereAdded ? " AND " : " WHERE ");
            sql.append("p.name ILIKE ?");
            params.add("%" + productName + "%");
            whereAdded = true;
        }

        if (categoryName != null) {
            sql.append(whereAdded ? " AND " : " WHERE ");
            sql.append("c.name ILIKE ?");
            params.add("%" + categoryName + "%");
            whereAdded = true;
        }

        if (creationMin != null) {
            sql.append(whereAdded ? " AND " : " WHERE ");
            sql.append("p.creation_datetime >= ?");
            params.add(Timestamp.from(creationMin));
            whereAdded = true;
        }

        if (creationMax != null) {
            sql.append(whereAdded ? " AND " : " WHERE ");
            sql.append("p.creation_datetime <= ?");
            params.add(Timestamp.from(creationMax));
            whereAdded = true;
        }

        sql.append(" ORDER BY p.id");

        List<Product> products = new ArrayList<>();

        try (Connection conn = dbConnection.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Erreur getProductsByCriteria: " + e.getMessage());
        }

        return products;
    }

    public List<Product> getProductsByCriteria(String productName, String categoryName, Instant creationMin,
                                               Instant creationMax, int page, int size) {

        if (page < 1) page = 1;
        if (size < 1) size = 10;
        int offset = (page - 1) * size;

        StringBuilder sql = new StringBuilder("""
            SELECT p.id, p.name, p.price, p.creation_datetime,
                   c.id AS cat_id, c.name AS cat_name
            FROM product p
            LEFT JOIN product_category pc ON pc.product_id = p.id
            LEFT JOIN category c ON c.id = pc.category_id
            """);

        List<Object> params = new ArrayList<>();
        boolean whereAdded = false;

        if (productName != null) {
            sql.append(whereAdded ? " AND " : " WHERE ");
            sql.append("p.name ILIKE ?");
            params.add("%" + productName + "%");
            whereAdded = true;
        }

        if (categoryName != null) {
            sql.append(whereAdded ? " AND " : " WHERE ");
            sql.append("c.name ILIKE ?");
            params.add("%" + categoryName + "%");
            whereAdded = true;
        }

        if (creationMin != null) {
            sql.append(whereAdded ? " AND " : " WHERE ");
            sql.append("p.creation_datetime >= ?");
            params.add(Timestamp.from(creationMin));
            whereAdded = true;
        }

        if (creationMax != null) {
            sql.append(whereAdded ? " AND " : " WHERE ");
            sql.append("p.creation_datetime <= ?");
            params.add(Timestamp.from(creationMax));
            whereAdded = true;
        }

        sql.append(" ORDER BY p.id LIMIT ? OFFSET ?");

        List<Product> products = new ArrayList<>();

        try (Connection conn = dbConnection.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int idx = 1;
            for (Object param : params) {
                ps.setObject(idx++, param);
            }
            ps.setInt(idx++, size);
            ps.setInt(idx, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Erreur getProductsByCriteria(paginated): " + e.getMessage());
        }

        return products;
    }
    private Product mapProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setPrice(rs.getBigDecimal("price"));

        Timestamp ts = rs.getTimestamp("creation_datetime");
        if (ts != null) {
            p.setCreationDatetime(ts.toInstant());
        }
        int catId = rs.getInt("cat_id");
        if (!rs.wasNull()) {
            p.setCategory(new Category(catId, rs.getString("cat_name")));
        }

        return p;
    }
}
