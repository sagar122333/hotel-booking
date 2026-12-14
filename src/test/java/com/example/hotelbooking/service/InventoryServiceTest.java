package com.example.hotelbooking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.RoomType;
import com.example.hotelbooking.model.StayPeriod;
import com.example.hotelbooking.repository.BookingRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    private InventoryService inventoryService;
    private RoomType roomType;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(bookingRepository);
        roomType = new RoomType("Deluxe", 2, 3, new BigDecimal("1000"));
        ReflectionTestUtils.setField(roomType, "id", 1L);
    }

    @Test
    void peakNightOccupancyDecidesAvailability() {
        when(bookingRepository.findOverlapping(any(), any(), any(), any()))
                .thenReturn(List.of(booking(15, 17, 2), booking(16, 18, 1)));

        assertThat(inventoryService.availableRooms(roomType, stay(15, 18))).isZero();
    }

    @Test
    void bookingsOutsideTheRequestedNightsDoNotCount() {
        when(bookingRepository.findOverlapping(any(), any(), any(), any()))
                .thenReturn(List.of(booking(15, 17, 2), booking(16, 18, 1)));

        assertThat(inventoryService.availableRooms(roomType, stay(17, 19))).isEqualTo(2);
    }

    @Test
    void emptyInventoryIsFullyAvailable() {
        when(bookingRepository.findOverlapping(any(), any(), any(), any())).thenReturn(List.of());

        assertThat(inventoryService.availableRooms(roomType, stay(15, 18))).isEqualTo(3);
    }

    @Test
    void checkOutDayIsNotAnOccupiedNight() {
        when(bookingRepository.findOverlapping(any(), any(), any(), any())).thenReturn(List.of(booking(15, 17, 3)));

        assertThat(inventoryService.availableRooms(roomType, stay(17, 18))).isEqualTo(3);
    }

    private StayPeriod stay(int fromDay, int toDay) {
        return new StayPeriod(LocalDate.of(2026, 12, fromDay), LocalDate.of(2026, 12, toDay));
    }

    private Booking booking(int fromDay, int toDay, int rooms) {
        return new Booking(roomType, "Asha", "asha@example.com", stay(fromDay, toDay), 2, rooms,
                new BigDecimal("1000"), LocalDateTime.of(2026, 12, 1, 9, 0));
    }
}
