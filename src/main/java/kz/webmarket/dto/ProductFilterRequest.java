package kz.webmarket.dto;

import java.math.BigDecimal;

public record ProductFilterRequest(
        String name,
        String category,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        boolean inStockOnly,
        String sortBy,
        String sortDir,
        int page,
        int size
) {}
