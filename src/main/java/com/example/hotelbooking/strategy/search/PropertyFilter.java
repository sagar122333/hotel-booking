package com.example.hotelbooking.strategy.search;

import com.example.hotelbooking.dto.request.PropertySearchRequest;
import com.example.hotelbooking.entity.Property;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;

public interface PropertyFilter {

    Optional<Specification<Property>> specificationFor(PropertySearchRequest request);
}
