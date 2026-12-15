package edu.campus.booking.booking;

/**
 * A Booking request by a User whose Role may not book the Room.
 */
public class RestrictedRoomRefusedException extends RuntimeException {

	public RestrictedRoomRefusedException(String message) {
		super(message);
	}

}
