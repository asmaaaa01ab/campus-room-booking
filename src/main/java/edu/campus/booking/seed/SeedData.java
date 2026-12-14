package edu.campus.booking.seed;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;
import edu.campus.booking.user.Role;
import edu.campus.booking.user.User;
import edu.campus.booking.user.UserRepository;

@Component
public class SeedData implements ApplicationRunner {

	private final UserRepository users;
	private final RoomRepository rooms;

	public SeedData(UserRepository users, RoomRepository rooms) {
		this.users = users;
		this.rooms = rooms;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		seed();
	}

	@Transactional
	public void seed() {
		if (users.count() == 0) {
			users.saveAll(List.of(
					new User("Amina El Idrissi", Role.STUDENT),
					new User("Youssef Benali", Role.STUDENT),
					new User("Claire Martin", Role.STAFF)));
		}
		if (rooms.count() == 0) {
			rooms.saveAll(List.of(
					new Room("Ada Lovelace 101", 30, false),
					new Room("Turing 201", 24, false),
					new Room("Hopper 303", 12, true)));
		}
	}

}
