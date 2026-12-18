package com.example.orders;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) throws Exception {
        OrderDao dao = new OrderDao();
        OrderService service = new OrderService();

        System.out.println("=== DAO CRUD ===");
        long id = dao.create("Demo Customer", 1, 1, new BigDecimal("850.00"), "CREATED");
        System.out.println("Created: " + dao.findById(id));
        dao.updateStatus(id, "CONFIRMED");
        System.out.println("Updated: " + dao.findById(id));
        System.out.println("Total orders: " + dao.list().size());

        System.out.println("\\n=== Stored procedure: successful order ===");
        System.out.println(service.placeOrder("Procedure Customer", 2, 2));

        System.out.println("\\n=== Stored procedure: insufficient stock / rollback ===");
        System.out.println(service.placeOrder("Rollback Customer", 1, 999999));

        System.out.println("\\n=== SQL injection demonstration ===");
        InjectionDemo.demonstrate();

        System.out.println("\\n=== View mapped to Java records ===");
        new OrderSummaryDao().listSummaries().forEach(System.out::println);

        System.out.println("\\n=== 20 concurrent orders: fixed thread pool ===");
        ConcurrentOrderDemo concurrent = new ConcurrentOrderDemo();
        concurrent.runFixedPool();

        System.out.println("\\n=== 20 concurrent orders: virtual threads ===");
        concurrent.runVirtualThreads();

        // Delete the first DAO demonstration row after all demonstrations.
        System.out.println("\\nDeleted demo row: " + dao.delete(id));
    }
}
