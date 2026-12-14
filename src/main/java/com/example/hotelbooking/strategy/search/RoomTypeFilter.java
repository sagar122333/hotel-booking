package com.example.hotelbooking.strategy.search;

import com.example.hotelbooking.dto.request.PropertySearchRequest;
import com.example.hotelbooking.entity.RoomType;
import com.example.hotelbooking.model.SearchContext;

import java.util.Optional;
import java.util.function.Predicate;

public interface RoomTypeFilter {

    Optional<Predicate<RoomType>> predicateFor(SearchContext context);
}
