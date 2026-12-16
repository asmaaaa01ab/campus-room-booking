package edu.campus.booking.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import edu.campus.booking.FixedClockConfiguration;
import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;
import edu.campus.booking.user.User;
import edu.campus.booking.user.UserRepository;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:file:./target/booking-limit-lock-test",
		"spring.datasource.generate-unique-name=false"
})
@Import(FixedClockConfiguration.class)
class BookingLimitLockTest {

	@Autowired
	private BookingService bookingService;

	@Autowired
	private UserRepository users;

	@Autowired
	private RoomRepository rooms;

	@Autowired
	private BookingRepository bookings;

	@Autowired
	private SlotRepository slots;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@AfterEach
	void cleanBookings() {
		slots.deleteAll();
		bookings.deleteAll();
	}

	@Test
	void userRowLockPreventsTwoSimultaneousRequestsFromBothTakingTheLastPlace() throws Exception {
		User amina = user("Amina El Idrissi");
		Room ada = room("Ada Lovelace 101");
		Room turing = room("Turing 201");
		LocalDate date = LocalDate.parse("2026-12-15");
		bookingService.book(amina, ada, date, LocalTime.parse("08:00"), LocalTime.parse("08:30"));
		bookingService.book(amina, ada, date, LocalTime.parse("08:30"), LocalTime.parse("09:00"));

		ExecutorService executor = Executors.newSingleThreadExecutor();
		CountDownLatch secondRequestStarted = new CountDownLatch(1);
		AtomicReference<Future<Throwable>> secondRequest = new AtomicReference<>();
		try {
			TransactionTemplate transaction = new TransactionTemplate(transactionManager);
			transaction.executeWithoutResult(status -> {
				bookingService.book(amina, ada, date, LocalTime.parse("10:00"), LocalTime.parse("10:30"));
				secondRequest.set(executor.submit(() -> {
					secondRequestStarted.countDown();
					try {
						bookingService.book(amina, turing, date, LocalTime.parse("11:00"),
								LocalTime.parse("11:30"));
						return null;
					}
					catch (Throwable failure) {
						return failure;
					}
				}));
				try {
					assertTrue(secondRequestStarted.await(5, TimeUnit.SECONDS));
					assertThrows(TimeoutException.class,
							() -> secondRequest.get().get(500, TimeUnit.MILLISECONDS));
				}
				catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
					throw new IllegalStateException(ex);
				}
			});

			Throwable outcome = secondRequest.get().get(5, TimeUnit.SECONDS);
			assertInstanceOf(BookingLimitException.class, outcome);
			assertEquals("You can hold at most 3 upcoming Bookings. Cancel one before booking another.",
					outcome.getMessage());
			assertEquals(3, bookings.count());
		}
		finally {
			executor.shutdownNow();
		}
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
