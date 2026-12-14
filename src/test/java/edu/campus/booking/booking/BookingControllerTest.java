package edu.campus.booking.booking;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
class BookingControllerTest {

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
	void bookingFormIsPrefilledAndShowsCapacityAndEndChoices() throws Exception {
		Long adaId = roomId("Ada Lovelace 101");

		mockMvc.perform(get("/bookings/new")
						.param("roomId", adaId.toString())
						.param("date", "2026-12-14")
						.param("start", "08:00")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Ada Lovelace 101")))
				.andExpect(content().string(containsString("Capacity: 30")))
				.andExpect(content().string(containsString("Monday, 14 December 2026")))
				.andExpect(xpath("//form[@action='/bookings']/input[@type='hidden' and @name='roomId' and @value='" + adaId + "']").exists())
				.andExpect(xpath("//form[@action='/bookings']/input[@type='hidden' and @name='date' and @value='2026-12-14']").exists())
				.andExpect(xpath("//form[@action='/bookings']/input[@type='hidden' and @name='start' and @value='08:00']").exists())
				.andExpect(xpath("//select[@name='end']/option").nodeCount(24))
				.andExpect(xpath("//select[@name='end']/option[1][@value='08:30']").exists())
				.andExpect(xpath("//select[@name='end']/option[last()][@value='20:00']").exists());
	}

	@Test
	void endOptionsStopAtTheFirstHeldSlot() throws Exception {
		Room ada = room("Ada Lovelace 101");
		hold(ada, LocalDate.parse("2026-12-14"), LocalTime.parse("10:00"), LocalTime.parse("11:00"),
				user("Amina El Idrissi"));

		mockMvc.perform(get("/bookings/new")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-14")
						.param("start", "09:00")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isOk())
				.andExpect(xpath("//select[@name='end']/option").nodeCount(2))
				.andExpect(xpath("//select[@name='end']/option[1][@value='09:30']").exists())
				.andExpect(xpath("//select[@name='end']/option[last()][@value='10:00']").exists());
	}

	@Test
	void savingCreatesOneBookingAndOneSlotPerCoveredSlot() throws Exception {
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-14");

		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", date.toString())
						.param("start", "08:00")
						.param("end", "09:00")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("/bookings/*"));

		assertEquals(1, bookings.count());
		assertEquals(2, slots.findByRoomAndDate(ada, date).size());
	}

	@Test
	void confirmationIdentifiesTheRoomDateStartAndEnd() throws Exception {
		Room ada = room("Ada Lovelace 101");
		MockHttpSession session = sessionAs("Amina El Idrissi");

		MvcResult saved = mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-14")
						.param("start", "08:00")
						.param("end", "09:00")
						.session(session))
				.andExpect(status().is3xxRedirection())
				.andReturn();

		String confirmationUrl = saved.getResponse().getRedirectedUrl();
		assertNotNull(confirmationUrl);

		mockMvc.perform(get(confirmationUrl).session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Booking confirmed")))
				.andExpect(content().string(containsString("Ada Lovelace 101")))
				.andExpect(content().string(containsString("Monday, 14 December 2026")))
				.andExpect(content().string(containsString("Start: 08:00")))
				.andExpect(content().string(containsString("End: 09:00")));
	}

	@Test
	void afterSavingEveryCoveredSlotAppearsAsAHeldSlotForTheOwner() throws Exception {
		Room ada = room("Ada Lovelace 101");
		MockHttpSession session = sessionAs("Amina El Idrissi");

		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-14")
						.param("start", "08:00")
						.param("end", "09:00")
						.session(session))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(get("/").session(session))
				.andExpect(status().isOk())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[1][normalize-space(.)='Amina El Idrissi (Student)']").exists())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[2][normalize-space(.)='Amina El Idrissi (Student)']").exists())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[3]/a[normalize-space(.)='Free']").exists());
	}

	@Test
	void aStaleEndIsRefusedAndTheFormExplainsWhy() throws Exception {
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-14");
		hold(ada, date, LocalTime.parse("10:00"), LocalTime.parse("11:00"), user("Youssef Benali"));

		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", date.toString())
						.param("start", "09:00")
						.param("end", "11:00")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isBadRequest())
				.andExpect(content().string(containsString(
						"Choose an end from the Free Slots that follow the start Slot.")))
				.andExpect(content().string(containsString("Ada Lovelace 101")))
				.andExpect(xpath("//select[@name='end']/option").nodeCount(2));

		assertEquals(1, bookings.count());
	}

	@Test
	void aStartThatIsNotOnTheSlotGridIsRefused() throws Exception {
		Room ada = room("Ada Lovelace 101");

		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-14")
						.param("start", "08:15")
						.param("end", "08:45")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isBadRequest())
				.andExpect(content().string(containsString(
						"Choose an end from the Free Slots that follow the start Slot.")));

		assertEquals(0, bookings.count());
	}

	@Test
	void aBookingWhoseStartIsAlreadyHeldIsRefusedInEnglishAndHoldsNothing() throws Exception {
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-14");
		hold(ada, date, LocalTime.parse("09:00"), LocalTime.parse("09:30"), user("Youssef Benali"));

		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", date.toString())
						.param("start", "09:00")
						.param("end", "10:00")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isBadRequest())
				.andExpect(content().string(containsString(
						"Choose an end from the Free Slots that follow the start Slot.")));

		assertEquals(1, bookings.count());
		assertEquals(1, slots.findByRoomAndDate(ada, date).size());
		assertEquals(LocalTime.parse("09:00"), slots.findByRoomAndDate(ada, date).get(0).getStart());
	}

	@Test
	void aBookingThatStartsWhenAnotherEndsIsAccepted() throws Exception {
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-14");
		hold(ada, date, LocalTime.parse("09:00"), LocalTime.parse("10:00"), user("Youssef Benali"));

		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", date.toString())
						.param("start", "10:00")
						.param("end", "11:00")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("/bookings/*"));

		assertEquals(2, bookings.count());
		assertEquals(4, slots.findByRoomAndDate(ada, date).size());
	}

	@Test
	void oneUserMayHoldTwoDifferentRoomsInTheSameSlot() throws Exception {
		Room ada = room("Ada Lovelace 101");
		Room turing = room("Turing 201");
		LocalDate date = LocalDate.parse("2026-12-14");
		hold(ada, date, LocalTime.parse("09:00"), LocalTime.parse("09:30"), user("Amina El Idrissi"));

		mockMvc.perform(post("/bookings")
						.param("roomId", turing.getId().toString())
						.param("date", date.toString())
						.param("start", "09:00")
						.param("end", "09:30")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("/bookings/*"));

		assertEquals(2, bookings.count());
		assertEquals(1, slots.findByRoomAndDate(ada, date).size());
		assertEquals(1, slots.findByRoomAndDate(turing, date).size());
	}

	@Test
	void theDayGridIsUnchangedAfterARefusedAttempt() throws Exception {
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-14");
		hold(ada, date, LocalTime.parse("09:00"), LocalTime.parse("09:30"), user("Youssef Benali"));
		MockHttpSession session = sessionAs("Amina El Idrissi");

		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", date.toString())
						.param("start", "09:00")
						.param("end", "10:00")
						.session(session))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/").session(session))
				.andExpect(status().isOk())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[3][normalize-space(.)='Youssef Benali (Student)']").exists())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[4]/a[normalize-space(.)='Free']").exists());
	}

	private void hold(Room room, LocalDate date, LocalTime start, LocalTime end, User holder) {
		Booking booking = bookings.save(new Booking(holder, room, date, start, end));
		for (LocalTime slot = start; slot.isBefore(end); slot = slot.plusMinutes(30)) {
			slots.save(new Slot(booking, room, date, slot));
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

	private Long roomId(String name) {
		return rooms.findAll().stream()
				.filter(room -> room.getName().equals(name))
				.findFirst()
				.orElseThrow()
				.getId();
	}

	private MockHttpSession sessionAs(String displayName) throws Exception {
		Long userId = users.findAll().stream()
				.filter(user -> user.getDisplayName().equals(displayName))
				.findFirst()
				.orElseThrow()
				.getId();
		MockHttpSession session = new MockHttpSession();
		mockMvc.perform(post("/switcher").param("userId", userId.toString()).session(session))
				.andExpect(status().is3xxRedirection());
		return session;
	}

}
