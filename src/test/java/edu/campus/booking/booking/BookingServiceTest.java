package edu.campus.booking.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
class BookingServiceTest {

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
	void aCollidingSlotRefusesTheWholeRangeAndLeavesNoSlotRows() {
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-15");
		hold(ada, date, LocalTime.parse("09:30"), user("Youssef Benali"));

		ConflictException refusal = assertThrows(ConflictException.class,
				() -> bookingService.book(user("Amina El Idrissi"), ada, date,
						LocalTime.parse("09:00"), LocalTime.parse("10:00")));

		assertEquals("That Room is no longer free for one of those Slots. Choose another end.",
				refusal.getMessage());
		assertEquals(1, bookings.count());
		List<LocalTime> held = slots.findByRoomAndDate(ada, date).stream()
				.map(Slot::getStart)
				.toList();
		assertEquals(List.of(LocalTime.parse("09:30")), held);
	}

	@Test
	void theBookingHorizonAcceptsTodayAndTheFourteenthDayAhead() {
		Room ada = room("Ada Lovelace 101");
		User amina = user("Amina El Idrissi");

		Booking today = bookingService.book(amina, ada, LocalDate.parse("2026-12-14"),
				LocalTime.parse("10:00"), LocalTime.parse("11:00"));
		Booking lastDay = bookingService.book(amina, ada, LocalDate.parse("2026-12-28"),
				LocalTime.parse("10:00"), LocalTime.parse("11:00"));

		assertEquals(LocalDate.parse("2026-12-14"), today.getDate());
		assertEquals(LocalDate.parse("2026-12-28"), lastDay.getDate());
		assertEquals(2, bookings.count());
		assertEquals(2, slots.findByDate(LocalDate.parse("2026-12-14")).size());
		assertEquals(2, slots.findByDate(LocalDate.parse("2026-12-28")).size());
	}

	@Test
	void aDateOutsideTheBookingHorizonIsRefusedAndNothingIsSaved() {
		Room ada = room("Ada Lovelace 101");

		for (String date : List.of("2026-12-13", "2026-12-29")) {
			BookingRefusedException refusal = assertThrows(BookingRefusedException.class,
					() -> bookingService.book(user("Amina El Idrissi"), ada, LocalDate.parse(date),
							LocalTime.parse("10:00"), LocalTime.parse("11:00")));
			assertEquals("Choose a date inside the Booking horizon, from today to 14 days ahead.",
					refusal.getMessage());
		}

		assertEquals(0, bookings.count());
		assertEquals(0, slots.count());
	}

	@Test
	void aStartBeforeTheCurrentMomentIsRefusedAndNothingIsSaved() {
		Room ada = room("Ada Lovelace 101");

		BookingRefusedException refusal = assertThrows(BookingRefusedException.class,
				() -> bookingService.book(user("Amina El Idrissi"), ada, LocalDate.parse("2026-12-14"),
						LocalTime.parse("09:30"), LocalTime.parse("10:30")));

		assertEquals("Choose a start that is not before the current moment.", refusal.getMessage());
		assertEquals(0, bookings.count());
		assertEquals(0, slots.count());
	}

	@Test
	void buildingHoursApplyOnSaturdayToo() {
		Room ada = room("Ada Lovelace 101");
		Room turing = room("Turing 201");
		User amina = user("Amina El Idrissi");
		LocalDate saturday = LocalDate.parse("2026-12-19");

		Booking opening = bookingService.book(amina, ada, saturday,
				LocalTime.parse("08:00"), LocalTime.parse("09:00"));
		Booking closing = bookingService.book(amina, ada, saturday,
				LocalTime.parse("17:00"), LocalTime.parse("20:00"));

		assertEquals(saturday, opening.getDate());
		assertEquals(LocalTime.parse("08:00"), opening.getStart());
		assertEquals(LocalTime.parse("20:00"), closing.getEnd());
		assertEquals(2, bookings.count());
		assertEquals(8, slots.findByRoomAndDate(ada, saturday).size());

		for (String[] range : List.of(new String[] { "07:30", "08:30" }, new String[] { "19:00", "21:00" })) {
			BookingRefusedException refusal = assertThrows(BookingRefusedException.class,
					() -> bookingService.book(user("Youssef Benali"), turing, saturday,
							LocalTime.parse(range[0]), LocalTime.parse(range[1])));
			assertEquals("Choose a start and end inside Building hours, 08:00 to 20:00.",
					refusal.getMessage());
		}

		assertEquals(2, bookings.count());
		assertEquals(8, slots.findByRoomAndDate(ada, saturday).size());
		assertEquals(0, slots.findByRoomAndDate(turing, saturday).size());
	}

	@Test
	void aBookingMayCoverAtMostThreeHours() {
		Room ada = room("Ada Lovelace 101");
		Room turing = room("Turing 201");
		User amina = user("Amina El Idrissi");
		LocalDate date = LocalDate.parse("2026-12-15");

		Booking exactlyThreeHours = bookingService.book(amina, ada, date,
				LocalTime.parse("09:00"), LocalTime.parse("12:00"));

		assertEquals(LocalTime.parse("09:00"), exactlyThreeHours.getStart());
		assertEquals(LocalTime.parse("12:00"), exactlyThreeHours.getEnd());
		assertEquals(6, slots.findByRoomAndDate(ada, date).size());

		BookingRefusedException refusal = assertThrows(BookingRefusedException.class,
				() -> bookingService.book(amina, turing, date,
						LocalTime.parse("09:00"), LocalTime.parse("12:30")));

		assertEquals("A Booking may cover at most three hours.", refusal.getMessage());
		assertEquals(1, bookings.count());
		assertEquals(0, slots.findByRoomAndDate(turing, date).size());
	}

	@Test
	void aStartOrEndThatIsNotOnASlotBoundaryIsRefusedAndNothingIsSaved() {
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-15");

		for (LocalTime[] range : List.of(
				new LocalTime[] { LocalTime.parse("10:15"), LocalTime.parse("11:15") },
				new LocalTime[] { LocalTime.parse("10:00"), LocalTime.parse("11:15") },
				new LocalTime[] { LocalTime.of(10, 0, 30), LocalTime.parse("11:00") })) {
			BookingRefusedException refusal = assertThrows(BookingRefusedException.class,
					() -> bookingService.book(user("Amina El Idrissi"), ada, date, range[0], range[1]));
			assertEquals("Choose a start and end on a Slot boundary.", refusal.getMessage());
		}

		assertEquals(0, bookings.count());
		assertEquals(0, slots.count());
	}

	@Test
	void anEndThatIsNotAfterTheStartIsRefusedAndNothingIsSaved() {
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-15");

		for (LocalTime[] range : List.of(
				new LocalTime[] { LocalTime.parse("10:00"), LocalTime.parse("09:30") },
				new LocalTime[] { LocalTime.parse("10:00"), LocalTime.parse("10:00") })) {
			BookingRefusedException refusal = assertThrows(BookingRefusedException.class,
					() -> bookingService.book(user("Amina El Idrissi"), ada, date, range[0], range[1]));
			assertEquals("Choose an end after the start.", refusal.getMessage());
		}

		assertEquals(0, bookings.count());
		assertEquals(0, slots.count());
	}

	@Test
	void theOwningUserCancelsABookingBeforeItStartsAndTheRecordStays() {
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-15");
		User amina = user("Amina El Idrissi");
		Booking booking = bookingService.book(amina, ada, date,
				LocalTime.parse("10:00"), LocalTime.parse("11:00"));

		bookingService.cancel(booking, amina);

		Booking stored = bookings.findById(booking.getId()).orElseThrow();
		assertTrue(stored.isCancelled());
		assertEquals(1, bookings.count());
		assertEquals(0, slots.findByRoomAndDate(ada, date).size());
	}

	@Test
	void anotherUserCannotCancelTheBookingAndNothingChanges() {
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-15");
		User amina = user("Amina El Idrissi");
		Booking booking = bookingService.book(amina, ada, date,
				LocalTime.parse("10:00"), LocalTime.parse("11:00"));

		NotOwningUserException refusal = assertThrows(NotOwningUserException.class,
				() -> bookingService.cancel(booking, user("Youssef Benali")));

		assertEquals("You can cancel only your own Booking.", refusal.getMessage());
		Booking stored = bookings.findById(booking.getId()).orElseThrow();
		assertFalse(stored.isCancelled());
		assertEquals(2, slots.findByRoomAndDate(ada, date).size());
	}

	@Test
	void aBookingCannotBeCancelledOnceItsFirstSlotHasStarted() {
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-14");
		User amina = user("Amina El Idrissi");
		hold(ada, date, LocalTime.parse("09:00"), amina);
		Booking started = bookings.findAll().get(0);

		CancellationRefusedException refusal = assertThrows(CancellationRefusedException.class,
				() -> bookingService.cancel(started, amina));

		assertEquals("A Booking cannot be cancelled once its first Slot has started.",
				refusal.getMessage());
		assertFalse(bookings.findById(started.getId()).orElseThrow().isCancelled());
		assertEquals(1, slots.findByRoomAndDate(ada, date).size());
	}

	@Test
	void anAlreadyCancelledBookingCannotBeCancelledAgain() {
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-15");
		User amina = user("Amina El Idrissi");
		Booking booking = bookingService.book(amina, ada, date,
				LocalTime.parse("10:00"), LocalTime.parse("11:00"));
		bookingService.cancel(booking, amina);

		CancellationRefusedException refusal = assertThrows(CancellationRefusedException.class,
				() -> bookingService.cancel(booking, amina));

		assertEquals("This Booking is already cancelled.", refusal.getMessage());
		assertEquals(1, bookings.count());
		assertEquals(0, slots.findByRoomAndDate(ada, date).size());
	}

	private void hold(Room room, LocalDate date, LocalTime start, User holder) {
		Booking booking = bookings.save(new Booking(holder, room, date, start, start.plusMinutes(30)));
		slots.saveAndFlush(new Slot(booking, room, date, start));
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
