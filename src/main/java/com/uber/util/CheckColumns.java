
package com.uber.util;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;

public class CheckColumns {

    public static void main(String[] args) {

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT * FROM uber_rides LIMIT 1"
             )) {

            ResultSetMetaData meta = rs.getMetaData();

            System.out.println("===== DATABASE COLUMNS =====");

            for (int i = 1; i <= meta.getColumnCount(); i++) {
                System.out.println(meta.getColumnName(i));
            }

            System.out.println("============================");

        } catch (Exception e) {
            System.out.println("Error while fetching columns:");
            e.printStackTrace();
        }
    }
}
