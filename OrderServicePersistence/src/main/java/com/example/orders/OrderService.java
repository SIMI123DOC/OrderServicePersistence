package com.example.orders;

import java.sql.*;

public class OrderService {
    public record PlaceOrderResult(Long orderId, String result, String message) {
        public boolean successful() { return "SUCCESS".equals(result); }
    }

    // Each invocation obtains and closes its own JDBC connection.
    public PlaceOrderResult placeOrder(String customer, int productId, int quantity) throws SQLException {
        String sql = "{CALL sp_place_order(?,?,?,?,?,?)}";
        try (Connection c = DB.getConnection(); CallableStatement cs = c.prepareCall(sql)) {
            cs.setString(1, customer);
            cs.setInt(2, productId);
            cs.setInt(3, quantity);
            cs.registerOutParameter(4, Types.BIGINT);
            cs.registerOutParameter(5, Types.VARCHAR);
            cs.registerOutParameter(6, Types.VARCHAR);
            cs.execute();
            long id = cs.getLong(4);
            Long orderId = cs.wasNull() ? null : id;
            return new PlaceOrderResult(orderId, cs.getString(5), cs.getString(6));
        }
    }
}
