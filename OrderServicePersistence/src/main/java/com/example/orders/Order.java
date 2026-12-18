package com.example.orders;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Order(long orderId, String customerName, int productId,
                    int quantity, BigDecimal totalAmount, String status,
                    LocalDateTime createdAt) {}
