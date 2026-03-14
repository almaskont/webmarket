package kz.webmarket.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SavedItemResponse(
        Long id,
        Long productId,
        String productName,
        BigDecimal productPrice,
        String productImageUrl,
        LocalDateTime savedAt
) {}
