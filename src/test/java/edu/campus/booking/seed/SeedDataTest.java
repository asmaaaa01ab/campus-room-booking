package edu.campus.booking.seed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;
import edu.campus.booking.user.Role;
import edu.campus.booking.user.User;
import edu.campus.booking.user.UserRepository;

@SpringBootTest
class SeedDataTest {

	@Autowired
	private SeedData seedData;

	@Autowired
	private UserRepository users;

	@Autowired
	private RoomRepository rooms;

	@Test
	void seedFillsBothTablesWithTheApprovedCast() {
		Map<String, User> seededUsers = users.findAll().stream()
				.collect(Collectors.toMap(User::getDisplayName, Function.identity()));
		assertEquals(Map.of(
				"Amina El Idrissi", Role.STUDENT,
				"Youssef Benali", Role.STUDENT,
				"Claire Martin", Role.STAFF),
				seededUsers.entrySet().stream()
						.collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().getRole())));
		assertTrue(seededUsers.values().stream().anyMatch(user -> user.getRole() == Role.STUDENT));
		assertTrue(seededUsers.values().stream().anyMatch(user -> user.getRole() == Role.STAFF));

		Map<String, Room> seededRooms = rooms.findAll().stream()
				.collect(Collectors.toMap(Room::getName, Function.identity()));
		assertEquals(Map.of(
				"Ada Lovelace 101", 30,
				"Turing 201", 24,
				"Hopper 303", 12),
				seededRooms.entrySet().stream()
						.collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().getCapacity())));
		assertFalse(seededRooms.get("Ada Lovelace 101").isRestricted());
		assertFalse(seededRooms.get("Turing 201").isRestricted());
		assertTrue(seededRooms.get("Hopper 303").isRestricted());
	}

	@Test
	@Transactional
	void seedLeavesExistingDataUntouchedWhenItRunsAgain() {
		User amina = users.findAll().stream()
				.filter(user -> user.getDisplayName().equals("Amina El Idrissi"))
				.findFirst()
				.orElseThrow();
		users.delete(amina);
		users.flush();

		seedData.seed();

		assertEquals(2, users.count());
		assertEquals(3, rooms.count());
		List<String> displayNames = users.findAll().stream().map(User::getDisplayName).sorted().toList();
		assertEquals(List.of("Claire Martin", "Youssef Benali"), displayNames);
	}

}
