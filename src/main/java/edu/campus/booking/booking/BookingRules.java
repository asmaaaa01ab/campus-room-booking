package edu.campus.booking.booking;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.stereotype.Component;

@Component
public class BookingRules {

	public static final int BOOKING_HORIZON_DAYS = 14;
	public static final int MAX_BOOKING_MINUTES = 180;
	public static final int BOOKING_LIMIT = 3;
	public static final LocalTime BUILDING_HOURS_START = LocalTime.of(8, 0);
	public static final LocalTime BUILDING_HOURS_END = LocalTime.of(20, 0);
	static final String DATE_OUTSIDE_HORIZON =
			"Choose a date inside the Booking horizon, from today to 14 days ahead.";
	static final String START_BEFORE_NOW = "Choose a start that is not before the current moment.";
	static final String OUTSIDE_BUILDING_HOURS =
			"Choose a start and end inside Building hours, 08:00 to 20:00.";
	static final String TOO_LONG = "A Booking may cover at most three hours.";
	static final String NOT_ON_SLOT_BOUNDARY = "Choose a start and end on a Slot boundary.";
	static final String END_NOT_AFTER_START = "Choose an end after the start.";

	private final Clock clock;

	public BookingRules(Clock clock) {
		this.clock = clock;
	}

	public LocalDate today() {
		return LocalDate.now(clock);
	}

	public LocalDate horizonEnd() {
		return today().plusDays(BOOKING_HORIZON_DAYS);
	}

	public boolean isInsideHorizon(LocalDate date) {
		return !date.isBefore(today()) && !date.isAfter(horizonEnd());
	}

	public void checkDate(LocalDate date) {
		if (!isInsideHorizon(date)) {
			throw new BookingRefusedException(DATE_OUTSIDE_HORIZON);
		}
	}

	public void checkStart(LocalDate date, LocalTime start) {
		checkDate(date);
		if (hasStarted(date, start)) {
			throw new BookingRefusedException(START_BEFORE_NOW);
		}
		if (!isOnSlotBoundary(start)) {
			throw new BookingRefusedException(NOT_ON_SLOT_BOUNDARY);
		}
		if (start.isBefore(BUILDING_HOURS_START) || !start.isBefore(BUILDING_HOURS_END)) {
			throw new BookingRefusedException(OUTSIDE_BUILDING_HOURS);
		}
	}

	public void checkRange(LocalDate date, LocalTime start, LocalTime end) {
		checkStart(date, start);
		if (!isOnSlotBoundary(end)) {
			throw new BookingRefusedException(NOT_ON_SLOT_BOUNDARY);
		}
		if (!end.isAfter(start)) {
			throw new BookingRefusedException(END_NOT_AFTER_START);
		}
		if (end.isAfter(BUILDING_HOURS_END)) {
			throw new BookingRefusedException(OUTSIDE_BUILDING_HOURS);
		}
		if (Duration.between(start, end).toMinutes() > MAX_BOOKING_MINUTES) {
			throw new BookingRefusedException(TOO_LONG);
		}
	}

	private boolean isOnSlotBoundary(LocalTime time) {
		return time.getMinute() % 30 == 0 && time.getSecond() == 0 && time.getNano() == 0;
	}

	public LocalDateTime now() {
		return LocalDateTime.now(clock);
	}

	public boolean hasStarted(LocalDate date, LocalTime slot) {
		return LocalDateTime.of(date, slot).isBefore(now());
	}

}
