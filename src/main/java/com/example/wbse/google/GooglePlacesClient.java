package com.example.wbse.google;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class GooglePlacesClient {

    private static final String TEXT_SEARCH_URL = "https://places.googleapis.com/v1/places:searchText";

    private static final String FIELD_MASK = String.join(",",
            "places.id",
            "places.displayName.text",
            "places.formattedAddress",
            "places.nationalPhoneNumber",
            "places.websiteUri",
            "places.rating",
            "places.userRatingCount",
            "places.priceLevel",
            "places.types",
            "places.googleMapsUri",
            "nextPageToken"
    );

    private final GooglePlacesProperties properties;

    private final RestClient restClient = RestClient.builder().build();

    public GooglePlacesTextSearchResponse search(String query, String pageToken) {
        TextSearchRequest request = new TextSearchRequest(
                query,
                normalizePageSize(properties.pageSize()),
                blankToNull(pageToken),
                "pl",
                "PL"
        );

        return restClient.post()
                .uri(TEXT_SEARCH_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Goog-Api-Key", properties.apiKey())
                .header("X-Goog-FieldMask", FIELD_MASK)
                .body(request)
                .retrieve()
                .body(GooglePlacesTextSearchResponse.class);
    }

    private int normalizePageSize(int pageSize) {
        if (pageSize < 1) {
            return 20;
        }

        return Math.min(pageSize, 20);
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private record TextSearchRequest(
            String textQuery,
            int pageSize,
            String pageToken,
            String languageCode,
            String regionCode
    ) {
    }
}
