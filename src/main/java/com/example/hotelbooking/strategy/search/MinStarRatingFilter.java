package com.example.hotelbooking.strategy.search;

import com.example.hotelbooking.dto.request.PropertySearchRequest;
import com.example.hotelbooking.entity.Property;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class MinStarRatingFilter implements PropertyFilter {

    @Override
    public Optional<Specification<Property>> specificationFor(PropertySearchRequest request) {
        return Optional.ofNullable(request.minStarRating())
                .map(minStars -> (root, query, builder) ->
                        builder.greaterThanOrEqualTo(root.<Integer>get("starRating"), minStars));
    }
}
