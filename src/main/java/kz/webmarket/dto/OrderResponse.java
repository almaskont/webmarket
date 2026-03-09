package kz.webmarket.dto;

import kz.webmarket.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long userId,
        LocalDateTime createdAt,
        OrderStatus status,
        BigDecimal totalAmount,
        List<OrderItemResponse> items
) {}
