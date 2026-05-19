package com.example.wbse.salon.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record SalonListItemResponse(
        UUID id,
        String name,
        String district,
        BigDecimal rating,
        Integer reviewCount,
        String priceRange
) {
}
