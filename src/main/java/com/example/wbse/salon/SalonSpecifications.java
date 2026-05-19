package com.example.wbse.salon;

import com.example.wbse.salon.dto.SalonSearchCriteria;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.SetJoin;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class SalonSpecifications {

    private SalonSpecifications() {
    }

    public static Specification<Salon> byCriteria(SalonSearchCriteria criteria) {
        return Specification
                .where(textSearch(criteria.search()))
                .and(districtEquals(criteria.district()))
                .and(serviceContains(criteria.service()))
                .and(ratingAtLeast(criteria.minRating()));
    }

    private static Specification<Salon> textSearch(String search) {
        return (root, query, cb) -> {
            if (isBlank(search)) {
                return cb.conjunction();
            }

            String pattern = like(search);

            return cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("address")), pattern)
            );
        };
    }

    private static Specification<Salon> districtEquals(String district) {
        return (root, query, cb) -> {
            if (isBlank(district)) {
                return cb.conjunction();
            }

            return cb.equal(
                    cb.lower(root.get("district")),
                    district.trim().toLowerCase()
            );
        };
    }

    private static Specification<Salon> serviceContains(String service) {
        return (root, query, cb) -> {
            if (isBlank(service)) {
                return cb.conjunction();
            }

            query.distinct(true);
            SetJoin<Salon, String> services = root.joinSet("services", JoinType.LEFT);

            return cb.like(cb.lower(services), like(service));
        };
    }

    private static Specification<Salon> ratingAtLeast(BigDecimal minRating) {
        return (root, query, cb) -> {
            if (minRating == null) {
                return cb.conjunction();
            }

            return cb.greaterThanOrEqualTo(root.get("rating"), minRating);
        };
    }

    private static String like(String value) {
        return "%" + value.trim().toLowerCase() + "%";
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
