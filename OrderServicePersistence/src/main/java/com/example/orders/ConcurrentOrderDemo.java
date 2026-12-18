package com.example.orders;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ConcurrentOrderDemo {
    private final OrderService service = new OrderService();

    public void runFixedPool() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(5);
        try {
            runTwenty(executor, "POOL");
        } finally {
            executor.shutdown();
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) executor.shutdownNow();
        }
    }

    public void runVirtualThreads() throws InterruptedException {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            runTwenty(executor, "VIRTUAL");
        }
    }

    private void runTwenty(ExecutorService executor, String label) throws InterruptedException {
        List<Future<OrderService.PlaceOrderResult>> futures = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            final int n = i;
            futures.add(executor.submit(() -> service.placeOrder(label + "-Customer-" + n, 1, 1)));
        }
        for (Future<OrderService.PlaceOrderResult> future : futures) {
            try {
                OrderService.PlaceOrderResult r = future.get();
                System.out.printf("[%s] result=%s orderId=%s message=%s%n",
                    label, r.result(), r.orderId(), r.message());
            } catch (ExecutionException e) {
                System.err.println("Task failed: " + e.getCause());
            }
        }
    }
}
