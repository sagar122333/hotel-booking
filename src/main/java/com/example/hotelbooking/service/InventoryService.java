package com.example.hotelbooking.service;

import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.RoomType;
import com.example.hotelbooking.enums.BookingStatus;
import com.example.hotelbooking.model.StayPeriod;
import com.example.hotelbooking.repository.BookingRepository;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final BookingRepository bookingRepository;

    @Transactional(readOnly = true)
    public Map<Long, Integer> availableRoomsByType(Collection<RoomType> roomTypes, StayPeriod stay) {
        if (roomTypes.isEmpty()) {
            return Map.of();
        }
        Map<Long, List<Booking>> bookingsByType = overlappingBookings(roomTypes, stay);
        return roomTypes.stream().collect(Collectors.toMap(
                RoomType::getId,
                roomType -> roomType.getTotalRooms()
                        - peakOccupancy(bookingsByType.getOrDefault(roomType.getId(), List.of()), stay)));
    }

    @Transactional(readOnly = true)
    public int availableRooms(RoomType roomType, StayPeriod stay) {
        return availableRoomsByType(List.of(roomType), stay).get(roomType.getId());
    }

    private Map<Long, List<Booking>> overlappingBookings(Collection<RoomType> roomTypes, StayPeriod stay) {
        List<Long> roomTypeIds = roomTypes.stream().map(RoomType::getId).toList();
        return bookingRepository
                .findOverlapping(roomTypeIds, stay.checkIn(), stay.checkOut(), BookingStatus.inventoryHolding())
                .stream()
                .collect(Collectors.groupingBy(booking -> booking.getRoomType().getId()));
    }

    private int peakOccupancy(List<Booking> bookings, StayPeriod stay) {
        return stay.nights()
                .mapToInt(night -> bookings.stream()
                        .filter(booking -> booking.staysOn(night))
                        .mapToInt(Booking::getRooms)
                        .sum())
                .max()
                .orElse(0);
    }
}
