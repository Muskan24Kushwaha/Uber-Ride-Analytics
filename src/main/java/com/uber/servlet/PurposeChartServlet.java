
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

@WebServlet("/purposeData")
public class PurposeChartServlet extends HttpServlet {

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

        String cleanPurpose =
                "COALESCE(NULLIF(TRIM(REPLACE(REPLACE(REPLACE(purpose, " +
                "'\\r', ''), '\\n', ''), '\\t', '')), ''), 'Not Specified')";

        String sql =
                "SELECT " + cleanPurpose + " AS purpose, " +
                "COUNT(*) AS total FROM uber_rides ";

        if (filterApplied) {
            sql += "WHERE ride_date >= ? " +
                   "AND ride_date < DATE_ADD(?, INTERVAL 1 DAY) ";
        }

        sql += "GROUP BY " + cleanPurpose + " " +
               "ORDER BY total DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (filterApplied) {
                ps.setDate(1, java.sql.Date.valueOf(startDate));
                ps.setDate(2, java.sql.Date.valueOf(endDate));
            }

            try (ResultSet rs = ps.executeQuery()) {

                StringBuilder labels = new StringBuilder("[");
                StringBuilder values = new StringBuilder("[");

                boolean first = true;

                while (rs.next()) {

                    if (!first) {
                        labels.append(",");
                        values.append(",");
                    }

                    String purpose = rs.getString("purpose");

                    labels.append("\"")
                          .append(escapeJson(purpose))
                          .append("\"");

                    values.append(rs.getInt("total"));

                    first = false;
                }

                labels.append("]");
                values.append("]");

                response.getWriter().write(
                        "{\"labels\":" + labels +
                        ",\"values\":" + values + "}");
            }

        } catch (Exception e) {
            throw new ServletException(
                    "Unable to load ride purpose data", e);
        }
    }

    private String escapeJson(String value) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < value.length(); i++) {

            char ch = value.charAt(i);

            switch (ch) {

                case '"':
                    result.append("\\\"");
                    break;

                case '\\':
                    result.append("\\\\");
                    break;

                case '\n':
                    result.append("\\n");
                    break;

                case '\r':
                    result.append("\\r");
                    break;

                case '\t':
                    result.append("\\t");
                    break;

                default:
                    if (ch < 0x20) {
                        result.append(String.format("\\u%04x", (int) ch));
                    } else {
                        result.append(ch);
                    }
            }
        }

        return result.toString();
    }
}
