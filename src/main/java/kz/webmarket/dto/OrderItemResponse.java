package kz.webmarket.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long productId,
        String productNameSnapshot,
        BigDecimal priceAtPurchase,
        Integer quantity,
        BigDecimal lineTotal
) {}
