package com.example.wbse.salon;

import com.example.wbse.exception.SalonNotFoundException;
import com.example.wbse.salon.dto.SalonDetailsResponse;
import com.example.wbse.salon.dto.SalonListItemResponse;
import com.example.wbse.salon.dto.SalonSearchCriteria;
import com.example.wbse.salon.dto.SalonUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SalonService {

    private final SalonRepository salonRepository;
    private final SalonMapper salonMapper;

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "salonLists", key = "#criteria")
    public List<SalonListItemResponse> findAll(SalonSearchCriteria criteria) {
        Sort sort = Sort.by(
                Sort.Order.asc("district"),
                Sort.Order.desc("rating"),
                Sort.Order.asc("name")
        );

        return salonRepository.findAll(SalonSpecifications.byCriteria(criteria), sort)
                .stream()
                .map(salonMapper::toListItem)
                .toList();
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "salonDetails", key = "#id")
    public SalonDetailsResponse findById(UUID id) {
        Salon salon = salonRepository.findWithServicesById(id)
                .orElseThrow(() -> new SalonNotFoundException(id));

        return salonMapper.toDetails(salon);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "salonDetails", key = "#id"),
            @CacheEvict(cacheNames = "salonLists", allEntries = true)
    })
    public SalonDetailsResponse update(UUID id, SalonUpdateRequest request) {
        Salon salon = salonRepository.findWithServicesById(id)
                .orElseThrow(() -> new SalonNotFoundException(id));

        if (request.name() != null) {
            salon.setName(required(request.name(), "name"));
        }

        if (request.address() != null) {
            salon.setAddress(required(request.address(), "address"));
        }

        if (request.district() != null) {
            salon.setDistrict(required(request.district(), "district"));
        }

        if (request.phone() != null) {
            salon.setPhone(nullableText(request.phone()));
        }

        if (request.website() != null) {
            salon.setWebsite(nullableText(request.website()));
        }

        if (request.priceRange() != null) {
            salon.setPriceRange(nullableText(request.priceRange()));
        }

        if (request.rating() != null) {
            salon.setRating(request.rating());
        }

        if (request.reviewCount() != null) {
            salon.setReviewCount(request.reviewCount());
        }

        if (request.services() != null) {
            salon.getServices().clear();
            salon.getServices().addAll(normalizeServices(request.services()));
        }

        return salonMapper.toDetails(salon);
    }

    private String required(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }

        return value.trim();
    }

    private String nullableText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private LinkedHashSet<String> normalizeServices(List<String> services) {
        LinkedHashSet<String> normalized = new LinkedHashSet<>();

        for (String service : services) {
            if (service != null && !service.isBlank()) {
                normalized.add(service.trim());
            }
        }

        return normalized;
    }
}
