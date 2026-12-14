package edu.campus.booking.booking;

/**
 * A Booking request whose range covers a Slot that is already held.
 */
public class ConflictException extends RuntimeException {

	public ConflictException(String message) {
		super(message);
	}

}
