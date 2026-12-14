package com.example.hotelbooking.strategy.search;

import com.example.hotelbooking.dto.request.PropertySearchRequest;
import com.example.hotelbooking.entity.Property;
import jakarta.persistence.criteria.Predicate;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class AmenitiesFilter implements PropertyFilter {

    @Override
    public Optional<Specification<Property>> specificationFor(PropertySearchRequest request) {
        return Optional.of(request.amenities())
                .filter(amenities -> !amenities.isEmpty())
                .map(amenities -> (root, query, builder) -> builder.and(amenities.stream()
                        .map(amenity -> builder.isMember(amenity.trim().toLowerCase(Locale.ROOT), root.<Set<String>>get("amenities")))
                        .toArray(Predicate[]::new)));
    }
}
