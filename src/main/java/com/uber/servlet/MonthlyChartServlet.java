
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

@WebServlet("/monthlyData")
public class MonthlyChartServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        boolean filterApplied =
                startDate != null && !startDate.isEmpty()
                && endDate != null && !endDate.isEmpty();

        String sql =
                "SELECT DATE_FORMAT(ride_date, '%Y-%m') AS month, " +
                "COUNT(*) AS total FROM uber_rides ";

        if (filterApplied) {
            sql += "WHERE ride_date >= ? " +
                   "AND ride_date < DATE_ADD(?, INTERVAL 1 DAY) ";
        }

        sql += "GROUP BY DATE_FORMAT(ride_date, '%Y-%m') " +
               "ORDER BY month";

        StringBuilder labels = new StringBuilder("[");
        StringBuilder values = new StringBuilder("[");
        boolean first = true;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (filterApplied) {
                ps.setDate(1, java.sql.Date.valueOf(startDate));
                ps.setDate(2, java.sql.Date.valueOf(endDate));
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    if (!first) {
                        labels.append(",");
                        values.append(",");
                    }

                    labels.append("\"")
                          .append(rs.getString("month"))
                          .append("\"");

                    values.append(rs.getInt("total"));

                    first = false;
                }
            }

            labels.append("]");
            values.append("]");

            response.getWriter().write(
                    "{\"labels\":" + labels +
                    ",\"values\":" + values + "}");

        } catch (Exception e) {
            throw new ServletException(
                    "Unable to load monthly chart data", e);
        }
    }
}