package edu.campus.booking.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import edu.campus.booking.FixedClockConfiguration;
import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;
import edu.campus.booking.user.User;
import edu.campus.booking.user.UserRepository;

@SpringBootTest
@Import(FixedClockConfiguration.class)
class BookingLimitServiceTest {

	private static final String BOOKING_LIMIT_MESSAGE =
			"You can hold at most 3 upcoming Bookings. Cancel one before booking another.";

	@Autowired
	private BookingService bookingService;

	@Autowired
	private UserRepository users;

	@Autowired
	private RoomRepository rooms;

	@Autowired
	private BookingRepository bookings;

	@Autowired
	private SlotRepository slots;

	@AfterEach
	void cleanBookings() {
		slots.deleteAll();
		bookings.deleteAll();
	}

	@Test
	void cancelledAndStartedBookingsDoNotCountTowardTheBookingLimit() {
		User amina = user("Amina El Idrissi");
		Room ada = room("Ada Lovelace 101");
		Room turing = room("Turing 201");
		LocalDate date = LocalDate.parse("2026-12-15");
		bookingService.book(amina, ada, date, LocalTime.parse("08:00"), LocalTime.parse("08:30"));
		bookingService.book(amina, ada, date, LocalTime.parse("08:30"), LocalTime.parse("09:00"));
		Booking cancelled = bookingService.book(amina, ada, date, LocalTime.parse("09:00"),
				LocalTime.parse("09:30"));
		bookingService.cancel(cancelled, amina);
		hold(turing, LocalDate.parse("2026-12-14"), LocalTime.parse("09:00"), LocalTime.parse("09:30"),
				amina);

		bookingService.book(amina, ada, date, LocalTime.parse("09:30"), LocalTime.parse("10:00"));

		BookingLimitException refusal = assertThrows(BookingLimitException.class,
				() -> bookingService.book(amina, ada, date, LocalTime.parse("10:00"),
						LocalTime.parse("10:30")));
		assertEquals(BOOKING_LIMIT_MESSAGE, refusal.getMessage());
		assertEquals(5, bookings.count());
	}

	@Test
	void aGrandfatheredUserKeepsAllBookingsIsRefusedAndCanBookAgainBelowThree() {
		User amina = user("Amina El Idrissi");
		Room ada = room("Ada Lovelace 101");
		Room turing = room("Turing 201");
		LocalDate date = LocalDate.parse("2026-12-15");
		Booking first = hold(ada, date, LocalTime.parse("08:00"), LocalTime.parse("08:30"), amina);
		Booking second = hold(ada, date, LocalTime.parse("08:30"), LocalTime.parse("09:00"), amina);
		hold(ada, date, LocalTime.parse("09:00"), LocalTime.parse("09:30"), amina);
		hold(ada, date, LocalTime.parse("09:30"), LocalTime.parse("10:00"), amina);

		BookingLimitException refusal = assertThrows(BookingLimitException.class,
				() -> bookingService.book(amina, turing, date, LocalTime.parse("10:00"),
						LocalTime.parse("10:30")));
		assertEquals(BOOKING_LIMIT_MESSAGE, refusal.getMessage());
		assertEquals(4, bookings.count());
		List<Booking> stored = bookings.findByUser(amina);
		assertEquals(4, stored.size());
		assertEquals(4, stored.stream().filter(booking -> !booking.isCancelled()).count());

		bookingService.cancel(first, amina);
		assertThrows(BookingLimitException.class,
				() -> bookingService.book(amina, turing, date, LocalTime.parse("10:00"),
						LocalTime.parse("10:30")));
		assertEquals(4, bookings.count());

		bookingService.cancel(second, amina);
		Booking accepted = bookingService.book(amina, turing, date, LocalTime.parse("10:00"),
				LocalTime.parse("10:30"));
		assertFalse(accepted.isCancelled());
		assertEquals(5, bookings.count());
		assertEquals(3, bookings.findByUser(amina).stream()
				.filter(booking -> !booking.isCancelled())
				.count());
	}

	@Test
	void theBookingLimitIsThreeForEveryRole() {
		User claire = user("Claire Martin");
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-15");
		bookingService.book(claire, ada, date, LocalTime.parse("08:00"), LocalTime.parse("08:30"));
		bookingService.book(claire, ada, date, LocalTime.parse("08:30"), LocalTime.parse("09:00"));
		bookingService.book(claire, ada, date, LocalTime.parse("09:00"), LocalTime.parse("09:30"));

		BookingLimitException refusal = assertThrows(BookingLimitException.class,
				() -> bookingService.book(claire, ada, date, LocalTime.parse("09:30"),
						LocalTime.parse("10:00")));
		assertEquals(BOOKING_LIMIT_MESSAGE, refusal.getMessage());
		assertEquals(3, bookings.count());
	}

	@Test
	void eachBookingCountsOnceRegardlessOfLength() {
		User amina = user("Amina El Idrissi");
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-15");
		bookingService.book(amina, ada, date, LocalTime.parse("08:00"), LocalTime.parse("08:30"));
		bookingService.book(amina, ada, date, LocalTime.parse("09:00"), LocalTime.parse("10:00"));
		bookingService.book(amina, ada, date, LocalTime.parse("11:00"), LocalTime.parse("14:00"));

		BookingLimitException refusal = assertThrows(BookingLimitException.class,
				() -> bookingService.book(amina, ada, date, LocalTime.parse("14:00"),
						LocalTime.parse("14:30")));
		assertEquals(BOOKING_LIMIT_MESSAGE, refusal.getMessage());
		assertEquals(3, bookings.count());
		assertEquals(9, slots.count());
	}

	@Test
	void oneUserMayHoldTwoDifferentRoomsInTheSameSlotWithinTheBookingLimit() {
		User amina = user("Amina El Idrissi");
		Room ada = room("Ada Lovelace 101");
		Room turing = room("Turing 201");
		LocalDate date = LocalDate.parse("2026-12-15");
		bookingService.book(amina, ada, date, LocalTime.parse("08:00"), LocalTime.parse("09:00"));
		bookingService.book(amina, turing, date, LocalTime.parse("08:00"), LocalTime.parse("09:00"));
		bookingService.book(amina, ada, date, LocalTime.parse("09:00"), LocalTime.parse("10:00"));

		assertThrows(BookingLimitException.class,
				() -> bookingService.book(amina, turing, date, LocalTime.parse("09:00"),
						LocalTime.parse("10:00")));
		assertEquals(3, bookings.count());
	}

	private Booking hold(Room room, LocalDate date, LocalTime start, LocalTime end, User holder) {
		Booking booking = bookings.save(new Booking(holder, room, date, start, end));
		for (LocalTime slot = start; slot.isBefore(end); slot = slot.plusMinutes(30)) {
			slots.save(new Slot(booking, room, date, slot));
		}
		return booking;
	}

	private Room room(String name) {
		return rooms.findAll().stream()
				.filter(room -> room.getName().equals(name))
				.findFirst()
				.orElseThrow();
	}

	private User user(String displayName) {
		return users.findAll().stream()
				.filter(user -> user.getDisplayName().equals(displayName))
				.findFirst()
				.orElseThrow();
	}

}
