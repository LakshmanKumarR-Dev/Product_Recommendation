package com.recommenda.dao;

import com.recommenda.model.Product;
import com.recommenda.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ProductDAO — Data Access Object for Product CRUD + filtering.
 *
 * All SQL is parameterized to prevent SQL Injection.
 */
public class ProductDAO {

    // ── CREATE ─────────────────────────────────────────────────────────

    /**
     * Inserts a new product and returns its generated ID.
     */
    public int addProduct(Product p) throws SQLException {
        String sql = "INSERT INTO products (name, category, price, rating, description, image_url) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getName());
            ps.setString(2, p.getCategory());
            ps.setDouble(3, p.getPrice());
            ps.setDouble(4, p.getRating());
            ps.setString(5, p.getDescription());
            ps.setString(6, p.getImageUrl());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
            return -1;
        }
    }

    // ── READ ALL ───────────────────────────────────────────────────────

    /**
     * Returns all products with optional filtering and sorting.
     *
     * @param category  filter by category (null = all)
     * @param minPrice  minimum price (0 = no minimum)
     * @param maxPrice  maximum price (0 = no maximum)
     * @param minRating minimum rating (0 = no minimum)
     * @param search    search term for name/description (null = all)
     * @param sortBy    "name" | "price_asc" | "price_desc" | "rating" | null
     * @param limit     max results (0 = unlimited)
     */
    public List<Product> getProducts(String category, double minPrice, double maxPrice,
                                     double minRating, String search,
                                     String sortBy, int limit) throws SQLException {

        StringBuilder sql = new StringBuilder("SELECT * FROM products WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (category != null && !category.isBlank()) {
            sql.append(" AND category = ?");
            params.add(category);
        }
        if (minPrice > 0) {
            sql.append(" AND price >= ?");
            params.add(minPrice);
        }
        if (maxPrice > 0) {
            sql.append(" AND price <= ?");
            params.add(maxPrice);
        }
        if (minRating > 0) {
            sql.append(" AND rating >= ?");
            params.add(minRating);
        }
        if (search != null && !search.isBlank()) {
            sql.append(" AND (name LIKE ? OR description LIKE ?)");
            params.add("%" + search + "%");
            params.add("%" + search + "%");
        }

        // Sorting (whitelist to prevent injection)
        switch (sortBy != null ? sortBy : "") {
            case "price_asc":  sql.append(" ORDER BY price ASC");   break;
            case "price_desc": sql.append(" ORDER BY price DESC");  break;
            case "rating":     sql.append(" ORDER BY rating DESC"); break;
            default:           sql.append(" ORDER BY name ASC");    break;
        }

        if (limit > 0) sql.append(" LIMIT ").append(limit);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof String)  ps.setString(i + 1, (String) param);
                if (param instanceof Double)  ps.setDouble(i + 1, (Double) param);
            }

            return extractList(ps.executeQuery());
        }
    }

    // ── READ ONE ───────────────────────────────────────────────────────

    /**
     * Returns a single product by ID, or null if not found.
     */
    public Product getProductById(int id) throws SQLException {
        String sql = "SELECT * FROM products WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            List<Product> results = extractList(ps.executeQuery());
            return results.isEmpty() ? null : results.get(0);
        }
    }

    // ── UPDATE ─────────────────────────────────────────────────────────

    /**
     * Updates an existing product. Returns true if a row was updated.
     */
    public boolean updateProduct(Product p) throws SQLException {
        String sql = "UPDATE products SET name=?, category=?, price=?, rating=?, "
                   + "description=?, image_url=? WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getName());
            ps.setString(2, p.getCategory());
            ps.setDouble(3, p.getPrice());
            ps.setDouble(4, p.getRating());
            ps.setString(5, p.getDescription());
            ps.setString(6, p.getImageUrl());
            ps.setInt(7, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // ── DELETE ─────────────────────────────────────────────────────────

    /**
     * Deletes a product by ID. Returns true if deleted.
     */
    public boolean deleteProduct(int id) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ── RECOMMENDATIONS ────────────────────────────────────────────────

    /**
     * Returns recommended products based on category and budget tier.
     *
     * Budget: "low" = <500, "mid" = 500–2000, "high" = >2000 (in ₹)
     */
    public List<Product> getRecommendations(String category, String budget, int limit) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT * FROM products WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (category != null && !category.isBlank()) {
            sql.append(" AND category = ?");
            params.add(category);
        }
        if (budget != null) {
            switch (budget) {
                case "low":  sql.append(" AND price < 500");        break;
                case "mid":  sql.append(" AND price BETWEEN 500 AND 2000"); break;
                case "high": sql.append(" AND price > 2000");       break;
            }
        }

        // Recommend highest-rated products
        sql.append(" ORDER BY rating DESC, price ASC");
        if (limit > 0) sql.append(" LIMIT ").append(limit);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, (String) params.get(i));
            }
            return extractList(ps.executeQuery());
        }
    }

    // ── STATS ──────────────────────────────────────────────────────────

    /**
     * Returns aggregate statistics from the products table.
     * Returns a simple String array: [total, avgPrice, avgRating, totalCategories]
     */
    public String getStatsJson() throws SQLException {
        String sql = "SELECT "
            + "COUNT(*) AS total, "
            + "ROUND(AVG(price), 2) AS avg_price, "
            + "ROUND(AVG(rating), 2) AS avg_rating, "
            + "COUNT(DISTINCT category) AS total_cats "
            + "FROM products";

        String topCatSql = "SELECT category FROM products GROUP BY category ORDER BY COUNT(*) DESC LIMIT 1";
        String topProdSql = "SELECT id, name, rating FROM products ORDER BY rating DESC LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Main stats
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            int total = 0; double avgPrice = 0, avgRating = 0; int totalCats = 0;
            if (rs.next()) {
                total = rs.getInt("total");
                avgPrice = rs.getDouble("avg_price");
                avgRating = rs.getDouble("avg_rating");
                totalCats = rs.getInt("total_cats");
            }

            // Top category
            String topCat = null;
            PreparedStatement ps2 = conn.prepareStatement(topCatSql);
            ResultSet rs2 = ps2.executeQuery();
            if (rs2.next()) topCat = rs2.getString("category");

            // Highest rated product
            String highestRatedJson = "null";
            PreparedStatement ps3 = conn.prepareStatement(topProdSql);
            ResultSet rs3 = ps3.executeQuery();
            if (rs3.next()) {
                highestRatedJson = "{\"id\":" + rs3.getInt("id")
                    + ",\"name\":\"" + escapeJson(rs3.getString("name")) + "\""
                    + ",\"rating\":" + rs3.getDouble("rating") + "}";
            }

            return "{"
                + "\"totalProducts\":" + total + ","
                + "\"avgPrice\":" + avgPrice + ","
                + "\"avgRating\":" + avgRating + ","
                + "\"totalCategories\":" + totalCats + ","
                + "\"topCategory\":" + (topCat != null ? "\"" + escapeJson(topCat) + "\"" : "null") + ","
                + "\"highestRated\":" + highestRatedJson
                + "}";
        }
    }

    // ── HELPERS ────────────────────────────────────────────────────────

    private List<Product> extractList(ResultSet rs) throws SQLException {
        List<Product> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getDouble("price"),
                rs.getDouble("rating"),
                rs.getString("description"),
                rs.getString("image_url")
            ));
        }
        return list;
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
