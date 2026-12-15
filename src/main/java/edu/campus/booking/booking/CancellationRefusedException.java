package edu.campus.booking.booking;

/**
 * A Cancellation that the Booking's state does not allow.
 */
public class CancellationRefusedException extends RuntimeException {

	public CancellationRefusedException(String message) {
		super(message);
	}

}
