package edu.campus.booking.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;
import edu.campus.booking.user.User;
import edu.campus.booking.user.UserRepository;

@SpringBootTest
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
		LocalDate date = LocalDate.parse("2026-12-14");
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
