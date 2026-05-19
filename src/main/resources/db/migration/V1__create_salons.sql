CREATE TABLE salons (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    address VARCHAR(500) NOT NULL,
    district VARCHAR(120) NOT NULL,
    phone VARCHAR(60),
    website VARCHAR(500),
    price_range VARCHAR(80),
    rating NUMERIC(2, 1),
    review_count INTEGER,
    google_place_id VARCHAR(255),
    google_maps_uri VARCHAR(500),
    source VARCHAR(80),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE salon_services (
    salon_id UUID NOT NULL,
    service VARCHAR(120) NOT NULL,

    CONSTRAINT pk_salon_services PRIMARY KEY (salon_id, service),
    CONSTRAINT fk_salon_services_salon
        FOREIGN KEY (salon_id)
        REFERENCES salons(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_salons_district ON salons(district);
CREATE INDEX idx_salons_rating ON salons(rating);
CREATE INDEX idx_salon_services_service ON salon_services(service);

CREATE UNIQUE INDEX uq_salons_name_address_lower
    ON salons (LOWER(name), LOWER(address));

CREATE UNIQUE INDEX uq_salons_google_place_id
    ON salons(google_place_id)
    WHERE google_place_id IS NOT NULL;
