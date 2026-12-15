package edu.campus.booking.booking;

/**
 * A Cancellation attempted by a User other than the Booking's owning User.
 */
public class NotOwningUserException extends RuntimeException {

	public NotOwningUserException(String message) {
		super(message);
	}

}
