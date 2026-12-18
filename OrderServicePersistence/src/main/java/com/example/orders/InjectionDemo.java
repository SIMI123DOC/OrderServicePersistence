package com.example.orders;

import java.sql.*;

public class InjectionDemo {
    public static void demonstrate() throws SQLException {
        String maliciousInput = "1 OR 1=1";

        // VULNERABLE: untrusted input becomes part of SQL syntax.
        String unsafeSql = "SELECT order_id, customer_name FROM orders WHERE order_id = " + maliciousInput;
        try (Connection c = DB.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(unsafeSql)) {
            int count = 0;
            while (rs.next()) count++;
            System.out.println("[INJECTION] Concatenated Statement returned " + count + " rows.");
        }

        // SAFE: the entire input is treated as a value, not executable SQL.
        String safeSql = "SELECT order_id, customer_name FROM orders WHERE order_id = ?";
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(safeSql)) {
            // This is intentionally non-numeric attacker input; conversion is rejected.
            try {
                ps.setLong(1, Long.parseLong(maliciousInput));
                try (ResultSet rs = ps.executeQuery()) {
                    int count = 0;
                    while (rs.next()) count++;
                    System.out.println("[SAFE] PreparedStatement returned " + count + " rows.");
                }
            } catch (NumberFormatException ex) {
                System.out.println("[SAFE] Malicious value rejected as a non-numeric order id; SQL structure unchanged.");
            }
        }
    }
}
