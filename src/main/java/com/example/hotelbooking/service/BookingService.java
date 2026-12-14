package com.example.hotelbooking.service;

import com.example.hotelbooking.config.BookingProperties;
import com.example.hotelbooking.dto.request.CreateBookingRequest;
import com.example.hotelbooking.dto.response.BookingResponse;
import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.RoomType;
import com.example.hotelbooking.enums.BookingStatus;
import com.example.hotelbooking.exception.InvalidRequestException;
import com.example.hotelbooking.exception.ResourceNotFoundException;
import com.example.hotelbooking.exception.RoomUnavailableException;
import com.example.hotelbooking.model.StayPeriod;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.RoomTypeRepository;
import com.example.hotelbooking.strategy.pricing.PricingStrategy;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final InventoryService inventoryService;
    private final PricingStrategy pricingStrategy;
    private final BookingProperties properties;
    private final Clock clock;

    @Transactional
    public BookingResponse book(CreateBookingRequest request) {
        RoomType roomType = lockRoomType(request);
        StayPeriod stay = StayPeriod.upcoming(request.checkIn(), request.checkOut(), LocalDate.now(clock));
        requireCapacity(roomType, request);
        requireAvailability(roomType, stay, request.rooms());

        Booking booking = bookingRepository.save(new Booking(
                roomType,
                request.guestName(),
                request.guestEmail(),
                stay,
                request.guests(),
                request.rooms(),
                pricingStrategy.totalFor(roomType, stay, request.rooms()),
                LocalDateTime.now(clock)));
        return BookingResponse.from(booking);
    }

    @Transactional(readOnly = true)
    public BookingResponse get(Long id) {
        return BookingResponse.from(bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id)));
    }

    @Transactional
    public Booking lockBooking(Long id) {
        return bookingRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));
    }

    @Transactional
    public int expireStaleBookings() {
        LocalDateTime cutoff = LocalDateTime.now(clock).minus(properties.paymentHold());
        List<Booking> stale = bookingRepository.findStaleForUpdate(BookingStatus.awaitingPayment(), cutoff);
        stale.forEach(Booking::expire);
        return stale.size();
    }

    private RoomType lockRoomType(CreateBookingRequest request) {
        return roomTypeRepository.findByIdAndPropertyIdForUpdate(request.roomTypeId(), request.propertyId())
                .orElseThrow(() -> new ResourceNotFoundException("Room type", request.roomTypeId()));
    }

    private void requireCapacity(RoomType roomType, CreateBookingRequest request) {
        if (request.guests() > roomType.getMaxGuests() * request.rooms()) {
            throw new InvalidRequestException("%d guests exceed the capacity of %d x %s"
                    .formatted(request.guests(), request.rooms(), roomType.getName()));
        }
    }

    private void requireAvailability(RoomType roomType, StayPeriod stay, int rooms) {
        if (inventoryService.availableRooms(roomType, stay) < rooms) {
            throw new RoomUnavailableException("Not enough %s rooms available for %s to %s"
                    .formatted(roomType.getName(), stay.checkIn(), stay.checkOut()));
        }
    }
}
