package com.example.orders;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderSummaryDao {
    public List<OrderSummary> listSummaries() throws SQLException {
        String sql = "SELECT order_id, customer_name, product_name, quantity, total_amount, status, created_at FROM vw_order_summary ORDER BY order_id";
        List<OrderSummary> result = new ArrayList<>();
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("created_at");
                result.add(new OrderSummary(rs.getLong("order_id"), rs.getString("customer_name"),
                    rs.getString("product_name"), rs.getInt("quantity"), rs.getBigDecimal("total_amount"),
                    rs.getString("status"), ts == null ? null : ts.toLocalDateTime()));
            }
        }
        return result;
    }
}
