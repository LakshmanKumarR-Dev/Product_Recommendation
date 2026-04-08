package com.recommenda.servlet;

import com.recommenda.dao.ProductDAO;
import com.recommenda.model.Product;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

/**
 * RecommendationServlet — Returns product recommendations.
 *
 * Routes:
 *   GET /api/recommendations?category=Electronics&budget=mid&limit=6
 *
 * Parameters:
 *   category — e.g. Electronics, Fashion, Books
 *   budget   — "low" (<₹500) | "mid" (₹500–2000) | "high" (>₹2000)
 *   limit    — max results (default: 6)
 */
@WebServlet("/api/recommendations")
public class RecommendationServlet extends HttpServlet {

    private ProductDAO productDAO;

    @Override
    public void init() throws ServletException {
        productDAO = new ProductDAO();
        System.out.println("[Recommenda] RecommendationServlet initialized.");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String category = req.getParameter("category");
        String budget   = req.getParameter("budget");
        int    limit    = parseInt(req.getParameter("limit"), 6);

        // Validate budget parameter
        if (budget != null && !budget.matches("low|mid|high")) budget = null;

        try {
            List<Product> recommendations = productDAO.getRecommendations(category, budget, limit);
            out.print(toJsonArray(recommendations));
        } catch (SQLException e) {
            System.err.println("[Recommenda] DB Error (Recommendations): " + e.getMessage());
            resp.setStatus(500);
            out.print("{\"error\":\"Failed to fetch recommendations\"}");
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setStatus(204);
    }

    private void setCorsHeaders(HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET,OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");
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

    private int parseInt(String s, int def) {
        if (s == null || s.isBlank()) return def;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return def; }
    }
}
