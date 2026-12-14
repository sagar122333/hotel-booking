package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.request.PropertySearchRequest;
import com.example.hotelbooking.dto.response.AvailableRoomResponse;
import com.example.hotelbooking.dto.response.PropertySearchResult;
import com.example.hotelbooking.entity.Property;
import com.example.hotelbooking.entity.RoomType;
import com.example.hotelbooking.model.SearchContext;
import com.example.hotelbooking.model.StayPeriod;
import com.example.hotelbooking.repository.PropertyRepository;
import com.example.hotelbooking.strategy.pricing.PricingStrategy;
import com.example.hotelbooking.strategy.search.PropertyFilter;
import com.example.hotelbooking.strategy.search.RoomTypeFilter;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PropertySearchService {

    private final PropertyRepository propertyRepository;
    private final InventoryService inventoryService;
    private final PricingStrategy pricingStrategy;
    private final List<PropertyFilter> propertyFilters;
    private final List<RoomTypeFilter> roomTypeFilters;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<PropertySearchResult> search(PropertySearchRequest request) {
        StayPeriod stay = StayPeriod.upcoming(request.checkIn(), request.checkOut(), LocalDate.now(clock));
        List<Property> candidates = propertyRepository.findAll(propertySpecification(request));
        Map<Long, Integer> availability = inventoryService.availableRoomsByType(roomTypesOf(candidates), stay);
        SearchContext context = new SearchContext(request, stay, availability);
        Predicate<RoomType> eligible = roomTypePredicate(context);

        return candidates.stream()
                .map(property -> toResult(property, context, eligible))
                .flatMap(Optional::stream)
                .toList();
    }

    private Specification<Property> propertySpecification(PropertySearchRequest request) {
        return propertyFilters.stream()
                .flatMap(filter -> filter.specificationFor(request).stream())
                .reduce(Specification::and)
                .orElse((root, query, builder) -> builder.conjunction());
    }

    private Predicate<RoomType> roomTypePredicate(SearchContext request) {
        return roomTypeFilters.stream()
                .flatMap(filter -> filter.predicateFor(request).stream())
                .reduce(Predicate::and)
                .orElse(roomType -> true);
    }

    private List<RoomType> roomTypesOf(List<Property> properties) {
        return properties.stream().flatMap(property -> property.getRoomTypes().stream()).toList();
    }

    private Optional<PropertySearchResult> toResult(Property property, SearchContext context, Predicate<RoomType> eligible) {
        List<AvailableRoomResponse> rooms = property.getRoomTypes().stream()
                .filter(eligible)
                .map(roomType -> toAvailableRoom(roomType, context))
                .toList();
        return rooms.isEmpty() ? Optional.empty() : Optional.of(PropertySearchResult.of(property, rooms));
    }

    private AvailableRoomResponse toAvailableRoom(RoomType roomType, SearchContext context) {
        int roomsRequired = roomType.roomsRequiredFor(context.request().guests());
        return AvailableRoomResponse.of(
                roomType,
                context.availableRoomsOf(roomType),
                roomsRequired,
                pricingStrategy.totalFor(roomType, context.stay(), roomsRequired));
    }
}
