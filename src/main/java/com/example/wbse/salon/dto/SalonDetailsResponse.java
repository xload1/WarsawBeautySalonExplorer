package com.example.wbse.salon.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record SalonDetailsResponse(
        UUID id,
        String name,
        String address,
        String district,
        String phone,
        String website,
        List<String> services,
        String priceRange,
        BigDecimal rating,
        Integer reviewCount,
        String googlePlaceId,
        String googleMapsUri,
        Long version
) {
}
