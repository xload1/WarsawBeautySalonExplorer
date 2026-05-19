package com.example.wbse.salon.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record SalonUpdateRequest(
        @Size(max = 255)
        String name,

        @Size(max = 500)
        String address,

        @Size(max = 120)
        String district,

        @Size(max = 60)
        String phone,

        @Size(max = 500)
        String website,

        List<String> services,

        @Size(max = 80)
        String priceRange,

        @DecimalMin("0.0")
        @DecimalMax("5.0")
        BigDecimal rating,

        @Min(0)
        Integer reviewCount
) {
}
