package com.example.orders;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {
    public long create(String customer, int productId, int quantity,
                       java.math.BigDecimal total, String status) throws SQLException {
        String sql = "INSERT INTO orders(customer_name, product_id, quantity, total_amount, status) VALUES(?,?,?,?,?)";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, customer);
            ps.setInt(2, productId);
            ps.setInt(3, quantity);
            ps.setBigDecimal(4, total);
            ps.setString(5, status);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
            throw new SQLException("Insert succeeded but no generated order id was returned");
        }
    }

    public Order findById(long id) throws SQLException {
        String sql = "SELECT order_id, customer_name, product_id, quantity, total_amount, status, created_at FROM orders WHERE order_id=?";
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapOrder(rs) : null;
            }
        }
    }

    public boolean updateStatus(long id, String status) throws SQLException {
        String sql = "UPDATE orders SET status=? WHERE order_id=?";
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(long id) throws SQLException {
        String sql = "DELETE FROM orders WHERE order_id=?";
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Order> list() throws SQLException {
        String sql = "SELECT order_id, customer_name, product_id, quantity, total_amount, status, created_at FROM orders ORDER BY order_id";
        List<Order> orders = new ArrayList<>();
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) orders.add(mapOrder(rs));
        }
        return orders;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Timestamp timestamp = rs.getTimestamp("created_at");
        return new Order(rs.getLong("order_id"), rs.getString("customer_name"),
            rs.getInt("product_id"), rs.getInt("quantity"), rs.getBigDecimal("total_amount"),
            rs.getString("status"), timestamp == null ? null : timestamp.toLocalDateTime());
    }
}
