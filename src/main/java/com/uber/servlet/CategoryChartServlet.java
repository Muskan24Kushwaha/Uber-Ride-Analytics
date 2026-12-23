
package com.uber.servlet;

import com.uber.util.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/categoryData")
public class CategoryChartServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        String sql =
            "SELECT category, COUNT(*) AS total " +
            "FROM uber_rides ";

        boolean filterApplied =
            startDate != null && !startDate.isEmpty()
            && endDate != null && !endDate.isEmpty();

        if (filterApplied) {
            sql += "WHERE ride_date >= ? " +
                   "AND ride_date < DATE_ADD(?, INTERVAL 1 DAY) ";
        }

        sql += "GROUP BY category";

        int business = 0;
        int personal = 0;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (filterApplied) {
                ps.setDate(1, java.sql.Date.valueOf(startDate));
                ps.setDate(2, java.sql.Date.valueOf(endDate));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String category = rs.getString("category");
                    int total = rs.getInt("total");

                    if ("Business".equalsIgnoreCase(category)) {
                        business = total;
                    } else if ("Personal".equalsIgnoreCase(category)) {
                        personal = total;
                    }
                }
            }

            response.getWriter().write(
                "{\"labels\":[\"Business\",\"Personal\"]," +
                "\"values\":[" + business + "," + personal + "]}"
            );

        } catch (Exception e) {
            throw new ServletException("Unable to load category data", e);
        }
    }
}
