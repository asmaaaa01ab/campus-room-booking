package edu.campus.booking.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;

import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;
import edu.campus.booking.user.User;
import edu.campus.booking.user.UserRepository;

@SpringBootTest
class SlotRepositoryTest {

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
	void theSameRoomDateAndSlotStartCannotBeStoredTwice() {
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-14");
		Booking first = bookings.save(new Booking(user("Amina El Idrissi"), ada, date,
				LocalTime.parse("09:00"), LocalTime.parse("09:30")));
		slots.saveAndFlush(new Slot(first, ada, date, LocalTime.parse("09:00")));
		Booking second = bookings.save(new Booking(user("Youssef Benali"), ada, date,
				LocalTime.parse("09:00"), LocalTime.parse("09:30")));

		assertThrows(DataIntegrityViolationException.class,
				() -> slots.saveAndFlush(new Slot(second, ada, date, LocalTime.parse("09:00"))));

		assertEquals(1, slots.findByRoomAndDate(ada, date).size());
	}

	@Test
	void theSameSlotInTwoDifferentRoomsCanBeStored() {
		Room ada = room("Ada Lovelace 101");
		Room turing = room("Turing 201");
		LocalDate date = LocalDate.parse("2026-12-14");
		User amina = user("Amina El Idrissi");

		Booking first = bookings.save(new Booking(amina, ada, date,
				LocalTime.parse("09:00"), LocalTime.parse("09:30")));
		slots.saveAndFlush(new Slot(first, ada, date, LocalTime.parse("09:00")));
		Booking second = bookings.save(new Booking(amina, turing, date,
				LocalTime.parse("09:00"), LocalTime.parse("09:30")));
		slots.saveAndFlush(new Slot(second, turing, date, LocalTime.parse("09:00")));

		assertEquals(2, slots.findByDate(date).size());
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
