package com.example.wbse.salon.dto;

import java.math.BigDecimal;

public record SalonSearchCriteria(
        String search,
        String district,
        String service,
        BigDecimal minRating
) {
}
