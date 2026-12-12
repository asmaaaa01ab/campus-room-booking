package edu.campus.booking;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class BookingApplicationSmokeTest {

	@Test
	void mainMethodIsAvailable() throws NoSuchMethodException {
		assertNotNull(BookingApplication.class.getMethod("main", String[].class));
	}

}
