package edu.campus.booking.booking;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import edu.campus.booking.FixedClockConfiguration;
import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;
import edu.campus.booking.user.User;
import edu.campus.booking.user.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClockConfiguration.class)
class BookingLimitControllerTest {

	private static final String BOOKING_LIMIT_MESSAGE =
			"You can hold at most 3 upcoming Bookings. Cancel one before booking another.";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository users;

	@Autowired
	private RoomRepository rooms;

	@Autowired
	private BookingRepository bookings;

	@Autowired
	private SlotRepository slots;

	@AfterEach
	void cleanBookings() {
		slots.deleteAll();
		bookings.deleteAll();
	}

	@Test
	void aUserAtTheBookingLimitSeesAConflictOnTheBookingFormWithoutABookButton() throws Exception {
		User amina = user("Amina El Idrissi");
		Room ada = room("Ada Lovelace 101");
		Room turing = room("Turing 201");
		LocalDate date = LocalDate.parse("2026-12-15");
		hold(ada, date, LocalTime.parse("08:00"), LocalTime.parse("08:30"), amina);
		hold(ada, date, LocalTime.parse("08:30"), LocalTime.parse("09:00"), amina);
		hold(ada, date, LocalTime.parse("09:00"), LocalTime.parse("09:30"), amina);

		mockMvc.perform(get("/bookings/new")
						.param("roomId", turing.getId().toString())
						.param("date", date.toString())
						.param("start", "10:00")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isConflict())
				.andExpect(content().string(containsString(BOOKING_LIMIT_MESSAGE)))
				.andExpect(xpath("//form[@action='/bookings']").doesNotExist())
				.andExpect(xpath("//button[normalize-space(.)='Book']").doesNotExist());
	}

	@Test
	void aUserAtTheBookingLimitSeesAConflictOnPostAndNothingIsSaved() throws Exception {
		User amina = user("Amina El Idrissi");
		Room ada = room("Ada Lovelace 101");
		Room turing = room("Turing 201");
		LocalDate date = LocalDate.parse("2026-12-15");
		hold(ada, date, LocalTime.parse("08:00"), LocalTime.parse("08:30"), amina);
		hold(ada, date, LocalTime.parse("08:30"), LocalTime.parse("09:00"), amina);
		hold(ada, date, LocalTime.parse("09:00"), LocalTime.parse("09:30"), amina);

		mockMvc.perform(post("/bookings")
						.param("roomId", turing.getId().toString())
						.param("date", date.toString())
						.param("start", "10:00")
						.param("end", "11:00")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isConflict())
				.andExpect(content().string(containsString(BOOKING_LIMIT_MESSAGE)))
				.andExpect(xpath("//form[@action='/bookings']").doesNotExist())
				.andExpect(xpath("//button[normalize-space(.)='Book']").doesNotExist());

		assertEquals(3, bookings.count());
		assertEquals(3, slots.count());
	}

	@Test
	void existingValidationRefusalsTakePrecedenceOverTheBookingLimit() throws Exception {
		User amina = user("Amina El Idrissi");
		Room ada = room("Ada Lovelace 101");
		Room turing = room("Turing 201");
		Room hopper = room("Hopper 303");
		LocalDate date = LocalDate.parse("2026-12-15");
		hold(ada, date, LocalTime.parse("08:00"), LocalTime.parse("08:30"), amina);
		hold(ada, date, LocalTime.parse("08:30"), LocalTime.parse("09:00"), amina);
		hold(ada, date, LocalTime.parse("09:00"), LocalTime.parse("09:30"), amina);
		MockHttpSession session = sessionAs("Amina El Idrissi");

		mockMvc.perform(get("/bookings/new")
						.param("roomId", turing.getId().toString())
						.param("date", "2026-12-29")
						.param("start", "10:00")
						.session(session))
				.andExpect(status().isBadRequest())
				.andExpect(content().string(containsString(
						"Choose a date inside the Booking horizon, from today to 14 days ahead.")))
				.andExpect(content().string(not(containsString(BOOKING_LIMIT_MESSAGE))));

		mockMvc.perform(post("/bookings")
						.param("roomId", turing.getId().toString())
						.param("date", date.toString())
						.param("start", "10:00")
						.param("end", "13:30")
						.session(session))
				.andExpect(status().isBadRequest())
				.andExpect(content().string(containsString("A Booking may cover at most three hours.")))
				.andExpect(content().string(not(containsString(BOOKING_LIMIT_MESSAGE))));

		mockMvc.perform(get("/bookings/new")
						.param("roomId", hopper.getId().toString())
						.param("date", date.toString())
						.param("start", "10:00")
						.session(session))
				.andExpect(status().isForbidden())
				.andExpect(content().string(containsString(
						"Choose another Room: only Staff may book a Restricted Room.")))
				.andExpect(content().string(not(containsString(BOOKING_LIMIT_MESSAGE))));
	}

	@Test
	void theDayGridIsUnchangedAndMyBookingsGetsNoNewCounterAtTheBookingLimit() throws Exception {
		User amina = user("Amina El Idrissi");
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-15");
		hold(ada, date, LocalTime.parse("08:00"), LocalTime.parse("08:30"), amina);
		hold(ada, date, LocalTime.parse("08:30"), LocalTime.parse("09:00"), amina);
		hold(ada, date, LocalTime.parse("09:00"), LocalTime.parse("09:30"), amina);
		MockHttpSession session = sessionAs("Amina El Idrissi");

		mockMvc.perform(get("/").param("date", date.toString()).session(session))
				.andExpect(status().isOk())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[4]/a[normalize-space(.)='Free']").exists());

		mockMvc.perform(get("/bookings").session(session))
				.andExpect(status().isOk())
				.andExpect(xpath("//section[h2[normalize-space(.)='Upcoming']]//li").nodeCount(3))
				.andExpect(content().string(not(containsString("Booking Limit"))))
				.andExpect(content().string(not(containsString("remaining"))));
	}

	@Test
	void fullCycleThreeAcceptedFourthRefusedOneCancelledFourthAccepted() throws Exception {
		Room ada = room("Ada Lovelace 101");
		Room turing = room("Turing 201");
		LocalDate date = LocalDate.parse("2026-12-15");
		MockHttpSession session = sessionAs("Amina El Idrissi");

		MvcResult first = mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", date.toString())
						.param("start", "08:00")
						.param("end", "09:00")
						.session(session))
				.andExpect(status().is3xxRedirection())
				.andReturn();
		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", date.toString())
						.param("start", "09:00")
						.param("end", "10:00")
						.session(session))
				.andExpect(status().is3xxRedirection());
		mockMvc.perform(post("/bookings")
						.param("roomId", turing.getId().toString())
						.param("date", date.toString())
						.param("start", "08:00")
						.param("end", "09:00")
						.session(session))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(post("/bookings")
						.param("roomId", turing.getId().toString())
						.param("date", date.toString())
						.param("start", "10:00")
						.param("end", "11:00")
						.session(session))
				.andExpect(status().isConflict())
				.andExpect(content().string(containsString(BOOKING_LIMIT_MESSAGE)));
		assertEquals(3, bookings.count());

		String confirmationUrl = first.getResponse().getRedirectedUrl();
		mockMvc.perform(post(confirmationUrl + "/cancellation").session(session))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(post("/bookings")
						.param("roomId", turing.getId().toString())
						.param("date", date.toString())
						.param("start", "10:00")
						.param("end", "11:00")
						.session(session))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("/bookings/*"));

		assertEquals(4, bookings.count());
		assertEquals(6, slots.count());
	}

	private Booking hold(Room room, LocalDate date, LocalTime start, LocalTime end, User holder) {
		Booking booking = bookings.save(new Booking(holder, room, date, start, end));
		for (LocalTime slot = start; slot.isBefore(end); slot = slot.plusMinutes(30)) {
			slots.save(new Slot(booking, room, date, slot));
		}
		return booking;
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

	private MockHttpSession sessionAs(String displayName) throws Exception {
		Long userId = user(displayName).getId();
		MockHttpSession session = new MockHttpSession();
		mockMvc.perform(post("/switcher").param("userId", userId.toString()).session(session))
				.andExpect(status().is3xxRedirection());
		return session;
	}

}
