# Hotel Booking Service

Backend for a hotel booking platform: property onboarding, discovery, booking, payment and cancellation.
Built with Java 17, Spring Boot 3, Spring Data JPA and MySQL.

## Getting started

Prerequisites: JDK 17+, Maven, Docker (for MySQL).

```
docker compose up -d
mvn spring-boot:run
mvn test
```

- The app connects to MySQL at `localhost:3306/hotel_booking`. Override with `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.
- Tests run against in-memory H2 (MySQL mode), so they need no running database.
- Swagger UI: `http://localhost:8080/swagger-ui.html`

## API

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/owners` | Onboard an owner with one or many properties |
| GET | `/api/owners/{ownerId}` | Fetch an owner and its properties |
| POST | `/api/owners/{ownerId}/properties` | Add a property to an existing owner |
| GET | `/api/properties/{propertyId}` | Fetch a property |
| GET | `/api/properties/search` | Search available properties |
| POST | `/api/bookings` | Book a room type |
| GET | `/api/bookings/{bookingId}` | Fetch a booking |
| POST | `/api/bookings/{bookingId}/payments` | Pay (optional `Idempotency-Key` header) |
| POST | `/api/bookings/{bookingId}/cancel` | Cancel and apply the refund policy |

### Search parameters

`city`, `checkIn`, `checkOut` are required. Optional: `locality`, `guests` (default 1), `minPrice`, `maxPrice`, `minStarRating`, `amenities`.

- Send `amenities` as repeated parameters: `amenities=gym&amenities=geyser`. A property must have all of them.
- Amenities are stored lowercase and matched exactly.
- `minPrice` / `maxPrice` apply to the per-room, per-night price of a room type.

### Search response

Each result lists the room types that can host the requested guests for the whole stay:

- `roomsRequired` is `ceil(guests / maxGuests)` for that room type.
- `availableRooms` is the number of rooms free for every night of the stay.
- `totalPrice` covers all nights and all required rooms.

Example: with 2 guests per room, 4 guests need 2 rooms. A room type with only 1 room free is not returned.

## Project structure (MVC)

```
controller   REST endpoints
service      business logic
repository   Spring Data JPA repositories
entity       JPA entities
dto          request / response objects
enums        BookingStatus, PaymentMethod, PaymentStatus
model        value objects (StayPeriod, SearchContext, PaymentOutcome)
config       configuration and typed properties
exception    domain exceptions and global handler
scheduler    booking expiry job
strategy     pluggable behaviour: search, pricing, payment, cancellation
```

## Design

**Domain model**
- An `Owner` has one or many `Property` records. A standalone hotel is an owner with a single property, so there is one structure and one onboarding path for both.
- A `Property` has many `RoomType` records. A room type is a category with a count: `totalRooms` interchangeable rooms, each sleeping up to `maxGuests`.
- A `Booking` is for one room type and one or more rooms. Guests must fit: `guests <= maxGuests * rooms`.

**Booking lifecycle**

`PENDING_PAYMENT` -> `CONFIRMED` | `PAYMENT_FAILED` | `CANCELLED` | `EXPIRED`

Allowed transitions are defined in `BookingStatus` and enforced by the `Booking` entity, so invalid transitions throw a 409. The payment outcome drives the state: success confirms the booking, failure marks it `PAYMENT_FAILED` and allows a retry. Unpaid bookings expire after the configured payment hold.

**Availability and double-booking**
- Availability is derived from live bookings: free rooms = `totalRooms` minus the peak number of rooms booked on any night of the stay. Check-out day is not an occupied night.
- Cancelling or expiring a booking releases inventory with no extra bookkeeping.
- Booking takes a pessimistic row lock on the room type, so concurrent requests for the same inventory are serialised. Payment and cancellation lock the booking row.

**Extensibility (open for extension, closed for modification)**

Each extension point is a Spring bean behind an interface. A new implementation is a new `@Component`, with no change to the services.

| Interface | Purpose | Implementations |
|---|---|---|
| `PropertyFilter` | Database-level search filters (JPA Specification) | city, locality, star rating, amenities |
| `RoomTypeFilter` | Room-level search filters, given a `SearchContext` | capacity and free rooms, price range |
| `PricingStrategy` | Nightly rate | base price, weekend surcharge (`hotel.pricing.strategy`) |
| `PaymentProcessor` | Payment methods | card, UPI, wallet (all mocked) |
| `CancellationPolicy` | Refund calculation | tiered by days before check-in |

`PropertySearchService` collects the filters through Spring injection and never names a concrete filter.

**Payment**
- The gateway is mocked behind `PaymentProcessor`. The wallet declines amounts above a configured limit, to exercise the failure path.
- Payments are idempotent per booking via the `Idempotency-Key` header.

**Cancellation**
- Refund is a percentage of the total, based on days before check-in: full refund at or beyond the full-refund window, partial refund inside it, none close to check-in. Windows and percentage are configurable.
- Unpaid bookings are cancelled with no refund. Cancellation is blocked once the stay is over.

## Configuration

| Property | Meaning |
|---|---|
| `hotel.pricing.strategy` | `base` or `weekend` |
| `hotel.pricing.weekend-surcharge-percent` | Friday and Saturday surcharge |
| `hotel.booking.payment-hold` | How long an unpaid booking holds inventory |
| `hotel.booking.expiry-scan-interval` | How often the expiry job runs |
| `hotel.cancellation.full-refund-days` | Days before check-in for a full refund |
| `hotel.cancellation.partial-refund-days` | Days before check-in for a partial refund |
| `hotel.cancellation.partial-refund-percent` | Partial refund percentage |
| `hotel.payment.wallet-limit` | Maximum amount the mock wallet accepts |

## Testing

- Unit tests: booking status transitions, tiered refund policy, weekend pricing, nightly inventory calculation.
- Integration test (H2): double-booking prevention, pay and confirm, idempotent payment replay, cancel with refund and inventory release, search filters, multi-property owners, and concurrent bookings of the last room.

## Assumptions

- A booking is for a single room type; the number of rooms is chosen by the guest.
- Prices are per room per night in one currency; stays are limited to 30 nights.
- Rooms of the same type are interchangeable (no room numbers).
- Check-in dates in the past are rejected; same-day check-in is allowed.
- Amenities are free text, normalised to lowercase.

## Scope and limitations

- Mixed room types in one booking (for example 1 Deluxe + 1 Premium for 4 guests) are not supported.
- Amenities are free text, so a typo excludes a property. A fixed `Amenity` enum would reject unknown values.
- Availability is computed from bookings on each search. Cost grows with bookings for the candidate room types.
- Check-in and check-out times of day are not modelled; stays are by date.

## With more time

- Nightly inventory table (`room_inventory` per room type per night) with conditional updates, replacing the room-type row lock and allowing room blocking and per-night prices.
- Booking line items to support mixed room types, with a `RoomAllocationStrategy`.
- Check-in and check-out times on the property, with hour-based cancellation rules.
- Read-optimised search index (for example Elasticsearch) with a re-check against inventory at booking time.
- Rate plans with their own cancellation terms, Flyway migrations, and MockMvc API tests.