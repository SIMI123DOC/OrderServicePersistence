package com.example.orders;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderSummary(long orderId, String customerName, String productName,
                           int quantity, BigDecimal totalAmount, String status,
                           LocalDateTime createdAt) {}
