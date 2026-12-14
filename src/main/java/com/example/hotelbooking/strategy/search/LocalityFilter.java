package com.example.hotelbooking.strategy.search;

import com.example.hotelbooking.dto.request.PropertySearchRequest;
import com.example.hotelbooking.entity.Property;
import java.util.Locale;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class LocalityFilter implements PropertyFilter {

    @Override
    public Optional<Specification<Property>> specificationFor(PropertySearchRequest request) {
        return Optional.ofNullable(request.locality())
                .map(locality -> (root, query, builder) ->
                        builder.equal(builder.lower(root.<String>get("locality")), locality.toLowerCase(Locale.ROOT)));
    }
}
