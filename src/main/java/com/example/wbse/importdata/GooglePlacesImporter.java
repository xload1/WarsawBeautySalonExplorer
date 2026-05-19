package com.example.wbse.importdata;

import com.example.wbse.google.GooglePlacesClient;
import com.example.wbse.google.GooglePlacesProperties;
import com.example.wbse.google.GooglePlacesTextSearchResponse;
import com.example.wbse.salon.Salon;
import com.example.wbse.salon.SalonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class GooglePlacesImporter implements ApplicationRunner {

    private static final List<String> WARSAW_DISTRICTS = List.of(
            "Śródmieście",
            "Mokotów",
            "Wola",
            "Ochota",
            "Żoliborz",
            "Praga-Północ",
            "Praga-Południe",
            "Ursynów",
            "Bielany",
            "Targówek",
            "Bemowo",
            "Białołęka",
            "Wawer",
            "Wilanów",
            "Ursus",
            "Włochy",
            "Rembertów",
            "Wesoła"
    );

    private static final List<String> SALON_QUERIES = List.of(
            "beauty salon",
            "hair salon",
            "nail salon",
            "barber shop",
            "kosmetyczka",
            "salon fryzjerski",
            "salon kosmetyczny",
            "manicure"
    );

    private final GooglePlacesProperties properties;
    private final GooglePlacesClient googlePlacesClient;
    private final SalonRepository salonRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.enabled()) {
            log.info("Google Places import is disabled");
            return;
        }

        if (properties.apiKey() == null || properties.apiKey().isBlank()) {
            log.warn("Google Places API key is missing. Set GOOGLE_MAPS_API_KEY to import real salon data");
            return;
        }

        if (salonRepository.count() >= properties.targetCount()) {
            log.info("Salon database already contains enough records");
            return;
        }

        importSalons();
    }

    private void importSalons() {
        int targetPerDistrict = Math.max(1, properties.targetCount() / WARSAW_DISTRICTS.size());

        for (String salonQuery : SALON_QUERIES) {
            for (String district : WARSAW_DISTRICTS) {
                if (salonRepository.count() >= properties.targetCount()) {
                    return;
                }

                String query = salonQuery + " " + district + " Warsaw Poland";
                importQuery(query, district, salonQuery, targetPerDistrict);
            }
        }
    }

    private void importQuery(String query, String fallbackDistrict, String queryType, int targetPerDistrict) {
        String pageToken = null;
        int page = 0;

        do {
            if (countByDistrict(fallbackDistrict) >= targetPerDistrict
                    && salonRepository.count() < properties.targetCount() - WARSAW_DISTRICTS.size()) {
                return;
            }

            GooglePlacesTextSearchResponse response = googlePlacesClient.search(query, pageToken);

            if (response == null || response.places() == null) {
                return;
            }

            for (GooglePlacesTextSearchResponse.GooglePlace place : response.places()) {
                if (salonRepository.count() >= properties.targetCount()) {
                    return;
                }

                if (countByDistrict(fallbackDistrict) >= targetPerDistrict
                        && salonRepository.count() < properties.targetCount() - WARSAW_DISTRICTS.size()) {
                    return;
                }

                savePlace(place, fallbackDistrict, queryType);
            }

            pageToken = response.nextPageToken();
            page++;
        } while (pageToken != null && !pageToken.isBlank() && page < 3);
    }

    private long countByDistrict(String district) {
        return salonRepository.countByDistrict(district);
    }

    private void savePlace(
            GooglePlacesTextSearchResponse.GooglePlace place,
            String fallbackDistrict,
            String queryType
    ) {
        if (place.id() == null || place.id().isBlank()) {
            return;
        }

        if (salonRepository.existsByGooglePlaceId(place.id())) {
            return;
        }

        String name = place.displayName() != null ? place.displayName().text() : null;
        String address = place.formattedAddress();

        if (name == null || name.isBlank() || address == null || address.isBlank()) {
            return;
        }

        if (salonRepository.existsByNameIgnoreCaseAndAddressIgnoreCase(name, address)) {
            return;
        }

        Salon salon = new Salon();
        salon.setName(name.trim());
        salon.setAddress(address.trim());
        salon.setDistrict(fallbackDistrict);
        salon.setPhone(blankToNull(place.nationalPhoneNumber()));
        salon.setWebsite(blankToNull(place.websiteUri()));
        salon.setRating(place.rating());
        salon.setReviewCount(place.userRatingCount());
        salon.setPriceRange(mapPriceLevel(place.priceLevel()));
        salon.setGooglePlaceId(place.id());
        salon.setGoogleMapsUri(blankToNull(place.googleMapsUri()));
        salon.setSource("GOOGLE_PLACES");
        salon.setServices(inferServices(place.types(), queryType));

        salonRepository.save(salon);
    }

    private Set<String> inferServices(List<String> types, String queryType) {
        LinkedHashSet<String> services = new LinkedHashSet<>();

        if (types != null) {
            for (String type : types) {
                if (type == null) {
                    continue;
                }

                switch (type) {
                    case "beauty_salon" -> services.add("Beauty salon");
                    case "hair_care" -> services.add("Hair care");
                    case "spa" -> services.add("Spa");
                    case "barber_shop" -> services.add("Barber");
                    default -> {
                    }
                }
            }
        }

        String lowerQuery = queryType.toLowerCase();

        if (lowerQuery.contains("hair") || lowerQuery.contains("fryzjerski")) {
            services.add("Haircut");
        }

        if (lowerQuery.contains("nail") || lowerQuery.contains("manicure")) {
            services.add("Manicure");
        }

        if (lowerQuery.contains("kosmetycz") || lowerQuery.contains("beauty")) {
            services.add("Cosmetology");
        }

        if (services.isEmpty()) {
            services.add("Beauty services");
        }

        return services;
    }

    private String mapPriceLevel(String priceLevel) {
        if (priceLevel == null || priceLevel.isBlank()) {
            return null;
        }

        return switch (priceLevel) {
            case "PRICE_LEVEL_FREE" -> "Free";
            case "PRICE_LEVEL_INEXPENSIVE" -> "Low";
            case "PRICE_LEVEL_MODERATE" -> "Medium";
            case "PRICE_LEVEL_EXPENSIVE" -> "High";
            case "PRICE_LEVEL_VERY_EXPENSIVE" -> "Very high";
            default -> null;
        };
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}
