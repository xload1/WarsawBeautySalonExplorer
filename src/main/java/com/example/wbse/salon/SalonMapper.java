package com.example.wbse.salon;

import com.example.wbse.salon.dto.SalonDetailsResponse;
import com.example.wbse.salon.dto.SalonListItemResponse;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class SalonMapper {

    public SalonListItemResponse toListItem(Salon salon) {
        return new SalonListItemResponse(
                salon.getId(),
                salon.getName(),
                salon.getDistrict(),
                salon.getRating(),
                salon.getReviewCount(),
                salon.getPriceRange()
        );
    }

    public SalonDetailsResponse toDetails(Salon salon) {
        List<String> services = salon.getServices()
                .stream()
                .sorted(Comparator.naturalOrder())
                .toList();

        return new SalonDetailsResponse(
                salon.getId(),
                salon.getName(),
                salon.getAddress(),
                salon.getDistrict(),
                salon.getPhone(),
                salon.getWebsite(),
                services,
                salon.getPriceRange(),
                salon.getRating(),
                salon.getReviewCount(),
                salon.getGooglePlaceId(),
                salon.getGoogleMapsUri(),
                salon.getVersion()
        );
    }
}
