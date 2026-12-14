package com.example.hotelbooking.strategy.search;

import com.example.hotelbooking.dto.request.PropertySearchRequest;
import com.example.hotelbooking.entity.RoomType;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.function.Predicate;

import com.example.hotelbooking.model.SearchContext;
import org.springframework.stereotype.Component;

@Component
public class PriceRangeFilter implements RoomTypeFilter {

    @Override
    public Optional<Predicate<RoomType>> predicateFor(SearchContext context) {
        BigDecimal min = context.request().minPrice();
        BigDecimal max = context.request().maxPrice();
        if (min == null && max == null) {
            return Optional.empty();
        }
        return Optional.of(roomType -> isAtLeast(roomType, min) && isAtMost(roomType, max));
    }

    private boolean isAtLeast(RoomType roomType, BigDecimal min) {
        return min == null || roomType.getBasePrice().compareTo(min) >= 0;
    }

    private boolean isAtMost(RoomType roomType, BigDecimal max) {
        return max == null || roomType.getBasePrice().compareTo(max) <= 0;
    }
}
