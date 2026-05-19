package com.example.wbse.salon;

import com.example.wbse.salon.dto.SalonDetailsResponse;
import com.example.wbse.salon.dto.SalonListItemResponse;
import com.example.wbse.salon.dto.SalonSearchCriteria;
import com.example.wbse.salon.dto.SalonUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/salons")
@RequiredArgsConstructor
public class SalonController {

    private final SalonService salonService;

    @GetMapping
    public List<SalonListItemResponse> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String service,
            @RequestParam(required = false) BigDecimal minRating
    ) {
        SalonSearchCriteria criteria = new SalonSearchCriteria(search, district, service, minRating);
        return salonService.findAll(criteria);
    }

    @GetMapping("/{id}")
    public SalonDetailsResponse findById(@PathVariable UUID id) {
        return salonService.findById(id);
    }

    @PatchMapping("/{id}")
    public SalonDetailsResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody SalonUpdateRequest request
    ) {
        return salonService.update(id, request);
    }
}
