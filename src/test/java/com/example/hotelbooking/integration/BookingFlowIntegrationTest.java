package com.example.hotelbooking.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.hotelbooking.dto.request.CreateBookingRequest;
import com.example.hotelbooking.dto.request.OnboardOwnerRequest;
import com.example.hotelbooking.dto.request.PaymentRequest;
import com.example.hotelbooking.dto.request.PropertyRequest;
import com.example.hotelbooking.dto.request.PropertySearchRequest;
import com.example.hotelbooking.dto.request.RoomTypeRequest;
import com.example.hotelbooking.dto.response.BookingResponse;
import com.example.hotelbooking.dto.response.OwnerResponse;
import com.example.hotelbooking.dto.response.PaymentResponse;
import com.example.hotelbooking.dto.response.PropertyResponse;
import com.example.hotelbooking.dto.response.RoomTypeResponse;
import com.example.hotelbooking.enums.BookingStatus;
import com.example.hotelbooking.enums.PaymentMethod;
import com.example.hotelbooking.enums.PaymentStatus;
import com.example.hotelbooking.exception.InvalidStateTransitionException;
import com.example.hotelbooking.exception.RoomUnavailableException;
import com.example.hotelbooking.service.BookingService;
import com.example.hotelbooking.service.CancellationService;
import com.example.hotelbooking.service.OwnerService;
import com.example.hotelbooking.service.PaymentService;
import com.example.hotelbooking.service.PropertySearchService;
import com.example.hotelbooking.service.PropertyService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class BookingFlowIntegrationTest {

    @Autowired
    private OwnerService ownerService;
    @Autowired
    private PropertyService propertyService;
    @Autowired
    private BookingService bookingService;
    @Autowired
    private PaymentService paymentService;
    @Autowired
    private CancellationService cancellationService;
    @Autowired
    private PropertySearchService searchService;

    private final LocalDate checkIn = LocalDate.now().plusDays(10);
    private final LocalDate checkOut = checkIn.plusDays(2);

    private String city;
    private PropertyResponse property;
    private RoomTypeResponse room;

    @BeforeEach
    void onboardSingleRoomHotel() {
        city = "city-" + UUID.randomUUID();
        OwnerResponse owner = ownerService.onboard(
                new OnboardOwnerRequest("Taj Group", UUID.randomUUID() + "@taj.com", List.of(propertyRequest(city, 1))));
        property = owner.properties().get(0);
        room = property.roomTypes().get(0);
    }

    @Test
    void lastRoomCannotBeDoubleBooked() {
        bookingService.book(bookingRequest());

        assertThatThrownBy(() -> bookingService.book(bookingRequest())).isInstanceOf(RoomUnavailableException.class);
    }

    @Test
    void successfulPaymentConfirmsTheBooking() {
        BookingResponse booking = bookingService.book(bookingRequest());

        PaymentResponse payment = paymentService.pay(booking.id(), new PaymentRequest(PaymentMethod.CARD), null);

        assertThat(payment.status()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(bookingService.get(booking.id()).status()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void replayedIdempotencyKeyReturnsTheOriginalPayment() {
        BookingResponse booking = bookingService.book(bookingRequest());

        PaymentResponse first = paymentService.pay(booking.id(), new PaymentRequest(PaymentMethod.UPI), "key-1");
        PaymentResponse replay = paymentService.pay(booking.id(), new PaymentRequest(PaymentMethod.UPI), "key-1");

        assertThat(replay.id()).isEqualTo(first.id());
    }

    @Test
    void payingAConfirmedBookingAgainIsRejected() {
        BookingResponse booking = bookingService.book(bookingRequest());
        paymentService.pay(booking.id(), new PaymentRequest(PaymentMethod.CARD), null);

        assertThatThrownBy(() -> paymentService.pay(booking.id(), new PaymentRequest(PaymentMethod.CARD), null))
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void cancellationRefundsAndReleasesInventory() {
        BookingResponse booking = bookingService.book(bookingRequest());
        paymentService.pay(booking.id(), new PaymentRequest(PaymentMethod.CARD), null);

        BookingResponse cancelled = cancellationService.cancel(booking.id());

        assertThat(cancelled.status()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(cancelled.refundAmount()).isEqualByComparingTo("2000");
        assertThat(bookingService.book(bookingRequest()).status()).isEqualTo(BookingStatus.PENDING_PAYMENT);
    }

    @Test
    void cancelledBookingCannotBeCancelledAgain() {
        BookingResponse booking = bookingService.book(bookingRequest());
        cancellationService.cancel(booking.id());

        assertThatThrownBy(() -> cancellationService.cancel(booking.id()))
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void searchHidesPropertiesWithoutAvailability() {
        assertThat(searchService.search(searchRequest())).hasSize(1);

        bookingService.book(bookingRequest());

        assertThat(searchService.search(searchRequest())).isEmpty();
    }

    @Test
    void searchAppliesFilters() {
        PropertySearchRequest tooCheap = new PropertySearchRequest(
                city, null, checkIn, checkOut, 2, null, new BigDecimal("500"), null, null);
        PropertySearchRequest withPool = new PropertySearchRequest(
                city, "colaba", checkIn, checkOut, 2, null, null, 4, Set.of("Pool"));

        assertThat(searchService.search(tooCheap)).isEmpty();
        assertThat(searchService.search(withPool)).hasSize(1);
    }

    @Test
    void ownerCanManageMultiplePropertiesUnderOneAccount() {
        OwnerResponse chain = ownerService.onboard(new OnboardOwnerRequest(
                "Chain", UUID.randomUUID() + "@chain.com", List.of(propertyRequest(city, 2), propertyRequest(city, 3))));

        propertyService.addProperty(chain.id(), propertyRequest(city, 4));

        assertThat(ownerService.get(chain.id()).properties()).hasSize(3);
    }

    @Test
    void concurrentBookingsOfTheLastRoomYieldASingleWinner() throws Exception {
        int contenders = 8;
        ExecutorService pool = Executors.newFixedThreadPool(contenders);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<Boolean>> outcomes = new ArrayList<>();

        for (int i = 0; i < contenders; i++) {
            outcomes.add(pool.submit(() -> {
                startGate.await();
                try {
                    bookingService.book(bookingRequest());
                    return true;
                } catch (RoomUnavailableException e) {
                    return false;
                }
            }));
        }
        startGate.countDown();

        long winners = 0;
        for (Future<Boolean> outcome : outcomes) {
            if (outcome.get()) {
                winners++;
            }
        }
        pool.shutdown();

        assertThat(winners).isEqualTo(1);
    }

    private PropertyRequest propertyRequest(String propertyCity, int totalRooms) {
        return new PropertyRequest(
                "Taj Palace",
                propertyCity,
                "Colaba",
                5,
                Set.of("wifi", "pool"),
                List.of(new RoomTypeRequest("Deluxe", 2, totalRooms, new BigDecimal("1000"))));
    }

    private CreateBookingRequest bookingRequest() {
        return new CreateBookingRequest(
                property.id(), room.id(), "Asha", "asha@example.com", checkIn, checkOut, 2, 1);
    }

    private PropertySearchRequest searchRequest() {
        return new PropertySearchRequest(city, null, checkIn, checkOut, 2, null, null, null, null);
    }
}
