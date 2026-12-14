package edu.campus.booking.booking;

import org.springframework.stereotype.Component;

import edu.campus.booking.room.Room;
import edu.campus.booking.user.Role;
import edu.campus.booking.user.User;

@Component
public class RestrictedRoomRule {

	static final String RESTRICTED_ROOM_MESSAGE =
			"Choose another Room: only Staff may book a Restricted Room.";

	public boolean canBook(User user, Room room) {
		return !room.isRestricted() || user.getRole() == Role.STAFF;
	}

	public void check(User user, Room room) {
		if (!canBook(user, room)) {
			throw new RestrictedRoomRefusedException(RESTRICTED_ROOM_MESSAGE);
		}
	}

}
