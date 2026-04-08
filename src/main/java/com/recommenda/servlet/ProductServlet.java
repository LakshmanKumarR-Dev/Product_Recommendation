package com.recommenda.servlet;

import com.recommenda.dao.ProductDAO;
import com.recommenda.model.Product;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

/**
 * ProductServlet — REST API Servlet for Product CRUD.
 *
 * Routes:
 *   GET    /api/products               → list all (with optional filters)
 *   GET    /api/products/{id}          → get by ID
 *   POST   /api/products               → create product
 *   PUT    /api/products/{id}          → update product
 *   DELETE /api/products/{id}          → delete product
 *
 * Query params for GET /api/products:
 *   category, minPrice, maxPrice, minRating, search, sort, limit
 */
@WebServlet("/api/products/*")
public class ProductServlet extends HttpServlet {

    private ProductDAO productDAO;

    @Override
    public void init() throws ServletException {
        productDAO = new ProductDAO();
        System.out.println("[Recommenda] ProductServlet initialized.");
    }

    // ── GET ───────────────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String pathInfo = req.getPathInfo(); // e.g. null, "/", "/42"

        try {
            if (pathInfo != null && pathInfo.length() > 1) {
                // GET /api/products/{id}
                int id = parseId(pathInfo);
                if (id < 0) { sendError(resp, 400, "Invalid product ID"); return; }

                Product p = productDAO.getProductById(id);
                if (p == null) { sendError(resp, 404, "Product not found"); return; }
                out.print(p.toJson());

            } else {
                // GET /api/products?category=...&minPrice=...&sort=...
                String category = req.getParameter("category");
                String search   = req.getParameter("search");
                String sortBy   = req.getParameter("sort");

                double minPrice  = parseDouble(req.getParameter("minPrice"),  0);
                double maxPrice  = parseDouble(req.getParameter("maxPrice"),  0);
                double minRating = parseDouble(req.getParameter("minRating"), 0);
                int    limit     = parseInt(req.getParameter("limit"), 0);

                List<Product> products = productDAO.getProducts(
                    category, minPrice, maxPrice, minRating, search, sortBy, limit);

                out.print(toJsonArray(products));
            }
        } catch (SQLException e) {
            System.err.println("[Recommenda] DB Error (GET): " + e.getMessage());
            sendError(resp, 500, "Database error: " + e.getMessage());
        }
    }

    // ── POST ──────────────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");

        String body = readBody(req);
        Product p = parseProductFromJson(body);

        if (p == null || p.getName() == null || p.getName().isBlank()
                      || p.getCategory() == null || p.getCategory().isBlank()
                      || p.getPrice() <= 0) {
            sendError(resp, 400, "Invalid product data. Name, category, and price are required.");
            return;
        }

        try {
            int newId = productDAO.addProduct(p);
            resp.setStatus(201);
            resp.getWriter().print("{\"id\":" + newId + ",\"message\":\"Product created successfully\"}");
        } catch (SQLException e) {
            System.err.println("[Recommenda] DB Error (POST): " + e.getMessage());
            sendError(resp, 500, "Database error: " + e.getMessage());
        }
    }

    // ── PUT ───────────────────────────────────────────────────────────

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");

        String pathInfo = req.getPathInfo();
        int id = parseId(pathInfo);
        if (id < 0) { sendError(resp, 400, "Invalid product ID"); return; }

        String body = readBody(req);
        Product p = parseProductFromJson(body);

        if (p == null || p.getName() == null || p.getName().isBlank()) {
            sendError(resp, 400, "Invalid product data.");
            return;
        }
        p.setId(id);

        try {
            boolean updated = productDAO.updateProduct(p);
            if (!updated) { sendError(resp, 404, "Product not found"); return; }
            resp.getWriter().print("{\"message\":\"Product updated successfully\"}");
        } catch (SQLException e) {
            System.err.println("[Recommenda] DB Error (PUT): " + e.getMessage());
            sendError(resp, 500, "Database error: " + e.getMessage());
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");

        String pathInfo = req.getPathInfo();
        int id = parseId(pathInfo);
        if (id < 0) { sendError(resp, 400, "Invalid product ID"); return; }

        try {
            boolean deleted = productDAO.deleteProduct(id);
            if (!deleted) { sendError(resp, 404, "Product not found"); return; }
            resp.getWriter().print("{\"message\":\"Product deleted successfully\"}");
        } catch (SQLException e) {
            System.err.println("[Recommenda] DB Error (DELETE): " + e.getMessage());
            sendError(resp, 500, "Database error: " + e.getMessage());
        }
    }

    // ── OPTIONS (CORS preflight) ───────────────────────────────────────

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setStatus(204);
    }

    // ── UTILITY ───────────────────────────────────────────────────────

    private void setCorsHeaders(HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }

    private void sendError(HttpServletResponse resp, int status, String msg) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().print("{\"error\":\"" + escapeJson(msg) + "\"}");
    }

    private String readBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }

    /**
     * Minimal JSON parser for Product objects.
     * Reads fields from a flat JSON object string.
     */
    private Product parseProductFromJson(String json) {
        if (json == null || json.isBlank()) return null;
        try {
            Product p = new Product();
            p.setName(extractJsonString(json, "name"));
            p.setCategory(extractJsonString(json, "category"));
            p.setDescription(extractJsonString(json, "description"));
            p.setImageUrl(extractJsonString(json, "imageUrl"));
            p.setPrice(extractJsonDouble(json, "price"));
            p.setRating(extractJsonDouble(json, "rating"));
            return p;
        } catch (Exception e) {
            System.err.println("[Recommenda] JSON parse error: " + e.getMessage());
            return null;
        }
    }

    private String extractJsonString(String json, String key) {
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx < 0) return null;
        int colon = json.indexOf(':', idx + pattern.length());
        if (colon < 0) return null;
        int start = json.indexOf('"', colon + 1);
        if (start < 0) return null;
        int end = start + 1;
        while (end < json.length()) {
            if (json.charAt(end) == '"' && json.charAt(end - 1) != '\\') break;
            end++;
        }
        return json.substring(start + 1, end)
                   .replace("\\\"", "\"")
                   .replace("\\n", "\n")
                   .replace("\\\\", "\\");
    }

    private double extractJsonDouble(String json, String key) {
        String pattern = "\"" + key + "\":";
        int idx = json.indexOf(pattern);
        if (idx < 0) return 0;
        int start = idx + pattern.length();
        while (start < json.length() && json.charAt(start) == ' ') start++;
        int end = start;
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '.')) end++;
        if (start >= end) return 0;
        return Double.parseDouble(json.substring(start, end));
    }

    private String toJsonArray(List<Product> products) {
        if (products == null || products.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < products.size(); i++) {
            sb.append(products.get(i).toJson());
            if (i < products.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    private int parseId(String pathInfo) {
        if (pathInfo == null || pathInfo.length() <= 1) return -1;
        try { return Integer.parseInt(pathInfo.substring(1)); }
        catch (NumberFormatException e) { return -1; }
    }

    private int parseInt(String s, int def) {
        if (s == null || s.isBlank()) return def;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return def; }
    }

    private double parseDouble(String s, double def) {
        if (s == null || s.isBlank()) return def;
        try { return Double.parseDouble(s.trim()); } catch (NumberFormatException e) { return def; }
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
