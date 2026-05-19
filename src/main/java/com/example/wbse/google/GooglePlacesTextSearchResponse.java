package com.example.wbse.google;

import java.math.BigDecimal;
import java.util.List;

public record GooglePlacesTextSearchResponse(
        List<GooglePlace> places,
        String nextPageToken
) {

    public record GooglePlace(
            String id,
            DisplayName displayName,
            String formattedAddress,
            String nationalPhoneNumber,
            String websiteUri,
            BigDecimal rating,
            Integer userRatingCount,
            String priceLevel,
            List<String> types,
            String googleMapsUri
    ) {
    }

    public record DisplayName(
            String text,
            String languageCode
    ) {
    }
}
