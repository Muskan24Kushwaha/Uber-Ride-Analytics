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
import java.sql.Date;
import java.time.LocalDate;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        request.setAttribute("startDate",
                startDate == null ? "" : startDate);

        request.setAttribute("endDate",
                endDate == null ? "" : endDate);

        boolean filterApplied =
                startDate != null && !startDate.isEmpty()
                && endDate != null && !endDate.isEmpty();

        // Validate date selection
        if ((startDate != null && !startDate.isEmpty())
                != (endDate != null && !endDate.isEmpty())) {

            request.setAttribute("errorMessage",
                    "Please select both start date and end date.");

            request.getRequestDispatcher("/dashboard.jsp")
                   .forward(request, response);
            return;
        }

        if (filterApplied) {
            try {
                LocalDate start = LocalDate.parse(startDate);
                LocalDate end = LocalDate.parse(endDate);

                if (end.isBefore(start)) {
                    request.setAttribute("errorMessage",
                            "End date cannot be earlier than start date.");

                    request.getRequestDispatcher("/dashboard.jsp")
                           .forward(request, response);
                    return;
                }
            } catch (Exception e) {
                request.setAttribute("errorMessage",
                        "Invalid date format. Please select valid dates.");

                request.getRequestDispatcher("/dashboard.jsp")
                       .forward(request, response);
                return;
            }
        }

        try (Connection con = DBConnection.getConnection()) {

            // 1. Fetch available database date range
            String dateRangeQuery =
                    "SELECT MIN(ride_date), MAX(ride_date) FROM uber_rides";

            try (
                PreparedStatement ps =
                        con.prepareStatement(dateRangeQuery);
                ResultSet rs = ps.executeQuery()
            ) {
                if (rs.next()) {
                    Date minDate = rs.getDate(1);
                    Date maxDate = rs.getDate(2);

                    request.setAttribute(
                            "minDate",
                            minDate == null ? "No data" : minDate.toString());

                    request.setAttribute(
                            "maxDate",
                            maxDate == null ? "No data" : maxDate.toString());
                }
            }

            // 2. Fetch dashboard KPIs
            String sql =
                "SELECT COUNT(*), AVG(miles), " +
                "SUM(CASE WHEN category = 'Business' THEN 1 ELSE 0 END), " +
                "SUM(CASE WHEN category = 'Personal' THEN 1 ELSE 0 END) " +
                "FROM uber_rides";

            if (filterApplied) {
                sql += " WHERE ride_date >= ? " +
                       "AND ride_date < DATE_ADD(?, INTERVAL 1 DAY)";
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                if (filterApplied) {
                    ps.setDate(1, Date.valueOf(startDate));
                    ps.setDate(2, Date.valueOf(endDate));
                }

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {

                        request.setAttribute(
                                "totalRides", rs.getInt(1));

                        double averageMiles = rs.getDouble(2);

                        request.setAttribute(
                                "averageMiles",
                                String.format("%.2f", averageMiles));

                        request.setAttribute(
                                "businessRides", rs.getInt(3));

                        request.setAttribute(
                                "personalRides", rs.getInt(4));
                    }
                }
            }

            // 3. Open dashboard
            request.getRequestDispatcher("/dashboard.jsp")
                   .forward(request, response);

        } catch (Exception e) {
            throw new ServletException(
                    "Unable to load Uber dashboard", e);
        }
    }
}
