package com.example.wbse.web;

import com.example.wbse.salon.dto.SalonDetailsResponse;
import com.example.wbse.salon.dto.SalonUpdateRequest;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Getter
@Setter
public class SalonForm {

    private String name;
    private String address;
    private String district;
    private String phone;
    private String website;
    private String servicesText;
    private String priceRange;
    private BigDecimal rating;
    private Integer reviewCount;

    public static SalonForm from(SalonDetailsResponse salon) {
        SalonForm form = new SalonForm();
        form.setName(salon.name());
        form.setAddress(salon.address());
        form.setDistrict(salon.district());
        form.setPhone(salon.phone());
        form.setWebsite(salon.website());
        form.setServicesText(String.join(", ", salon.services()));
        form.setPriceRange(salon.priceRange());
        form.setRating(salon.rating());
        form.setReviewCount(salon.reviewCount());
        return form;
    }

    public SalonUpdateRequest toUpdateRequest() {
        List<String> services = Arrays.stream(nullToEmpty(servicesText).split(","))
                .map(String::trim)
                .filter(service -> !service.isBlank())
                .toList();

        return new SalonUpdateRequest(
                name,
                address,
                district,
                phone,
                website,
                services,
                priceRange,
                rating,
                reviewCount
        );
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
