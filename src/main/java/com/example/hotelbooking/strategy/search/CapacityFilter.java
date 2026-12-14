package com.example.hotelbooking.strategy.search;

import com.example.hotelbooking.entity.RoomType;
import java.util.Optional;
import java.util.function.Predicate;

import com.example.hotelbooking.model.SearchContext;
import org.springframework.stereotype.Component;

@Component
public class CapacityFilter implements RoomTypeFilter {

    @Override
    public Optional<Predicate<RoomType>> predicateFor(SearchContext context) {
        int guests = context.request().guests();
        return Optional.of(roomType -> roomType.roomsRequiredFor(guests) <= context.availableRoomsOf(roomType));
    }
}
