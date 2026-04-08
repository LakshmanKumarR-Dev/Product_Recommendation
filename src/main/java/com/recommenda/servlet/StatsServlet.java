package com.recommenda.servlet;

import com.recommenda.dao.ProductDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * StatsServlet — Returns aggregate statistics for the admin dashboard.
 *
 * Route:
 *   GET /api/stats
 *
 * Response JSON:
 * {
 *   "totalProducts": 42,
 *   "avgPrice": 1250.75,
 *   "avgRating": 4.2,
 *   "totalCategories": 6,
 *   "topCategory": "Electronics",
 *   "highestRated": { "id": 3, "name": "...", "rating": 4.9 }
 * }
 */
@WebServlet("/api/stats")
public class StatsServlet extends HttpServlet {

    private ProductDAO productDAO;

    @Override
    public void init() throws ServletException {
        productDAO = new ProductDAO();
        System.out.println("[Recommenda] StatsServlet initialized.");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");

        try {
            String statsJson = productDAO.getStatsJson();
            resp.getWriter().print(statsJson);
        } catch (SQLException e) {
            System.err.println("[Recommenda] DB Error (Stats): " + e.getMessage());
            resp.setStatus(500);
            resp.getWriter().print("{\"error\":\"Failed to load statistics\"}");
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
}
