package com.example.wbse.salon;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface SalonRepository extends JpaRepository<Salon, UUID>, JpaSpecificationExecutor<Salon> {

    @EntityGraph(attributePaths = "services")
    Optional<Salon> findWithServicesById(UUID id);

    boolean existsByNameIgnoreCaseAndAddressIgnoreCase(String name, String address);

    boolean existsByGooglePlaceId(String googlePlaceId);

    long countByDistrict(String district);
}
