package edu.campus.booking.booking;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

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
	void aStaffBooksTheRestrictedRoomThroughTheSameFlow() throws Exception {
		Room hopper = room("Hopper 303");
		LocalDate date = LocalDate.parse("2026-12-15");
		MockHttpSession session = sessionAs("Claire Martin");

		mockMvc.perform(get("/bookings/new")
						.param("roomId", hopper.getId().toString())
						.param("date", date.toString())
						.param("start", "08:00")
						.session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Hopper 303")))
				.andExpect(content().string(containsString("Capacity: 12")))
				.andExpect(xpath("//form[@action='/bookings']").exists())
				.andExpect(xpath("//select[@name='end']/option").nodeCount(6));

		MvcResult saved = mockMvc.perform(post("/bookings")
						.param("roomId", hopper.getId().toString())
						.param("date", date.toString())
						.param("start", "08:00")
						.param("end", "09:00")
						.session(session))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("/bookings/*"))
				.andReturn();

		mockMvc.perform(get(saved.getResponse().getRedirectedUrl()).session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Booking confirmed")))
				.andExpect(content().string(containsString("Hopper 303")))
				.andExpect(content().string(containsString("Start: 08:00")))
				.andExpect(content().string(containsString("End: 09:00")));

		assertEquals(1, bookings.count());
		assertEquals(2, slots.findByRoomAndDate(hopper, date).size());
	}

	@Test
	void aStudentBookingOnARestrictedRoomIsRefusedAndWritesNothing() throws Exception {
		Room hopper = room("Hopper 303");
		LocalDate date = LocalDate.parse("2026-12-15");

		mockMvc.perform(post("/bookings")
						.param("roomId", hopper.getId().toString())
						.param("date", date.toString())
						.param("start", "08:00")
						.param("end", "09:00")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isForbidden())
				.andExpect(content().string(containsString(
						"Choose another Room: only Staff may book a Restricted Room.")));

		assertEquals(0, bookings.count());
		assertEquals(0, slots.count());
	}

	@Test
	void aStudentCannotOpenTheBookingFormForARestrictedRoom() throws Exception {
		Room hopper = room("Hopper 303");

		mockMvc.perform(get("/bookings/new")
						.param("roomId", hopper.getId().toString())
						.param("date", "2026-12-15")
						.param("start", "10:00")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isForbidden())
				.andExpect(content().string(containsString(
						"Choose another Room: only Staff may book a Restricted Room.")))
				.andExpect(xpath("//form[@action='/bookings']").doesNotExist());
	}

	@Test
	void aDateOutsideTheHorizonIsRefusedOnTheFormAndNothingIsSaved() throws Exception {
		Long adaId = roomId("Ada Lovelace 101");
		MockHttpSession session = sessionAs("Amina El Idrissi");

		for (String date : List.of("2026-12-13", "2026-12-29")) {
			mockMvc.perform(get("/bookings/new")
							.param("roomId", adaId.toString())
							.param("date", date)
							.param("start", "10:00")
							.session(session))
					.andExpect(status().isBadRequest())
					.andExpect(content().string(containsString(
							"Choose a date inside the Booking horizon, from today to 14 days ahead.")))
					.andExpect(xpath("//form[@action='/bookings']").doesNotExist());

			mockMvc.perform(post("/bookings")
							.param("roomId", adaId.toString())
							.param("date", date)
							.param("start", "10:00")
							.param("end", "11:00")
							.session(session))
					.andExpect(status().isBadRequest())
					.andExpect(content().string(containsString(
							"Choose a date inside the Booking horizon, from today to 14 days ahead.")));
		}

		assertEquals(0, bookings.count());
		assertEquals(0, slots.count());
	}

	@Test
	void aStartBeforeTheCurrentMomentIsRefusedOnTheFormAndNothingIsSaved() throws Exception {
		Long adaId = roomId("Ada Lovelace 101");
		MockHttpSession session = sessionAs("Amina El Idrissi");

		mockMvc.perform(get("/bookings/new")
						.param("roomId", adaId.toString())
						.param("date", "2026-12-14")
						.param("start", "09:30")
						.session(session))
				.andExpect(status().isBadRequest())
				.andExpect(content().string(containsString(
						"Choose a start that is not before the current moment.")))
				.andExpect(xpath("//form[@action='/bookings']").doesNotExist());

		mockMvc.perform(post("/bookings")
						.param("roomId", adaId.toString())
						.param("date", "2026-12-14")
						.param("start", "09:30")
						.param("end", "10:30")
						.session(session))
				.andExpect(status().isBadRequest())
				.andExpect(content().string(containsString(
						"Choose a start that is not before the current moment.")));

		assertEquals(0, bookings.count());
		assertEquals(0, slots.count());
	}

	@Test
	void theBookingHorizonAcceptsTodayAndTheFourteenthDayAheadOnTheForm() throws Exception {
		Room ada = room("Ada Lovelace 101");
		MockHttpSession session = sessionAs("Amina El Idrissi");

		mockMvc.perform(get("/bookings/new")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-28")
						.param("start", "08:00")
						.session(session))
				.andExpect(status().isOk())
				.andExpect(xpath("//form[@action='/bookings']").exists());

		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-14")
						.param("start", "10:00")
						.param("end", "11:00")
						.session(session))
				.andExpect(status().is3xxRedirection());
		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-28")
						.param("start", "10:00")
						.param("end", "11:00")
						.session(session))
				.andExpect(status().is3xxRedirection());

		assertEquals(2, bookings.count());
		assertEquals(2, slots.findByDate(LocalDate.parse("2026-12-14")).size());
		assertEquals(2, slots.findByDate(LocalDate.parse("2026-12-28")).size());
	}

	@Test
	void buildingHoursApplyOnSaturdayOnTheForm() throws Exception {
		Room ada = room("Ada Lovelace 101");
		Room turing = room("Turing 201");
		LocalDate saturday = LocalDate.parse("2026-12-19");
		MockHttpSession session = sessionAs("Amina El Idrissi");

		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", saturday.toString())
						.param("start", "08:00")
						.param("end", "09:00")
						.session(session))
				.andExpect(status().is3xxRedirection());
		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", saturday.toString())
						.param("start", "17:00")
						.param("end", "20:00")
						.session(session))
				.andExpect(status().is3xxRedirection());

		for (String[] range : List.of(new String[] { "07:30", "08:30" }, new String[] { "19:00", "21:00" })) {
			mockMvc.perform(post("/bookings")
							.param("roomId", turing.getId().toString())
							.param("date", saturday.toString())
							.param("start", range[0])
							.param("end", range[1])
							.session(session))
					.andExpect(status().isBadRequest())
					.andExpect(content().string(containsString(
							"Choose a start and end inside Building hours, 08:00 to 20:00.")));
		}

		assertEquals(2, bookings.count());
		assertEquals(8, slots.findByRoomAndDate(ada, saturday).size());
		assertEquals(0, slots.findByRoomAndDate(turing, saturday).size());
	}

	@Test
	void aBookingLongerThanThreeHoursIsRefusedOnTheForm() throws Exception {
		Room ada = room("Ada Lovelace 101");
		Room turing = room("Turing 201");
		LocalDate date = LocalDate.parse("2026-12-15");
		MockHttpSession session = sessionAs("Amina El Idrissi");

		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", date.toString())
						.param("start", "09:00")
						.param("end", "12:30")
						.session(session))
				.andExpect(status().isBadRequest())
				.andExpect(content().string(containsString("A Booking may cover at most three hours.")));

		mockMvc.perform(post("/bookings")
						.param("roomId", turing.getId().toString())
						.param("date", date.toString())
						.param("start", "09:00")
						.param("end", "12:00")
						.session(session))
				.andExpect(status().is3xxRedirection());

		assertEquals(1, bookings.count());
		assertEquals(0, slots.findByRoomAndDate(ada, date).size());
		assertEquals(6, slots.findByRoomAndDate(turing, date).size());
	}

	@Test
	void anEndThatIsNotOnASlotBoundaryIsRefusedOnTheForm() throws Exception {
		Room ada = room("Ada Lovelace 101");

		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-15")
						.param("start", "10:00")
						.param("end", "10:45")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isBadRequest())
				.andExpect(content().string(containsString("Choose a start and end on a Slot boundary.")));

		assertEquals(0, bookings.count());
		assertEquals(0, slots.count());
	}

	@Test
	void anEndThatIsNotAfterTheStartIsRefusedOnTheForm() throws Exception {
		Room ada = room("Ada Lovelace 101");

		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-15")
						.param("start", "10:00")
						.param("end", "09:30")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isBadRequest())
				.andExpect(content().string(containsString("Choose an end after the start.")));

		assertEquals(0, bookings.count());
		assertEquals(0, slots.count());
	}

	@Test
	void bookingFormIsPrefilledAndShowsCapacityAndEndChoices() throws Exception {
		Long adaId = roomId("Ada Lovelace 101");

		mockMvc.perform(get("/bookings/new")
						.param("roomId", adaId.toString())
						.param("date", "2026-12-15")
						.param("start", "08:00")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Ada Lovelace 101")))
				.andExpect(content().string(containsString("Capacity: 30")))
				.andExpect(content().string(containsString("Tuesday, 15 December 2026")))
				.andExpect(xpath("//form[@action='/bookings']/input[@type='hidden' and @name='roomId' and @value='" + adaId + "']").exists())
				.andExpect(xpath("//form[@action='/bookings']/input[@type='hidden' and @name='date' and @value='2026-12-15']").exists())
				.andExpect(xpath("//form[@action='/bookings']/input[@type='hidden' and @name='start' and @value='08:00']").exists())
				.andExpect(xpath("//select[@name='end']/option").nodeCount(6))
				.andExpect(xpath("//select[@name='end']/option[1][@value='08:30']").exists())
				.andExpect(xpath("//select[@name='end']/option[last()][@value='11:00']").exists());
	}

	@Test
	void endOptionsStopAtTheFirstHeldSlot() throws Exception {
		Room ada = room("Ada Lovelace 101");
		hold(ada, LocalDate.parse("2026-12-15"), LocalTime.parse("10:00"), LocalTime.parse("11:00"),
				user("Amina El Idrissi"));

		mockMvc.perform(get("/bookings/new")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-15")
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
		LocalDate date = LocalDate.parse("2026-12-15");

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
						.param("date", "2026-12-15")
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
				.andExpect(content().string(containsString("Tuesday, 15 December 2026")))
				.andExpect(content().string(containsString("Start: 08:00")))
				.andExpect(content().string(containsString("End: 09:00")));
	}

	@Test
	void afterSavingEveryCoveredSlotAppearsAsAHeldSlotForTheOwner() throws Exception {
		Room ada = room("Ada Lovelace 101");
		MockHttpSession session = sessionAs("Amina El Idrissi");

		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-15")
						.param("start", "08:00")
						.param("end", "09:00")
						.session(session))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(get("/").param("date", "2026-12-15").session(session))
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
		LocalDate date = LocalDate.parse("2026-12-15");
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
						.param("date", "2026-12-15")
						.param("start", "08:15")
						.param("end", "08:45")
						.session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isBadRequest())
				.andExpect(content().string(containsString(
						"Choose a start and end on a Slot boundary.")));

		assertEquals(0, bookings.count());
	}

	@Test
	void aBookingWhoseStartIsAlreadyHeldIsRefusedInEnglishAndHoldsNothing() throws Exception {
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-15");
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
		LocalDate date = LocalDate.parse("2026-12-15");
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
		LocalDate date = LocalDate.parse("2026-12-15");
		hold(ada, date, LocalTime.parse("09:00"), LocalTime.parse("09:30"), user("Youssef Benali"));
		MockHttpSession session = sessionAs("Amina El Idrissi");

		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", date.toString())
						.param("start", "09:00")
						.param("end", "10:00")
						.session(session))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/").param("date", "2026-12-15").session(session))
				.andExpect(status().isOk())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[3][normalize-space(.)='Youssef Benali (Student)']").exists())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[4]/a[normalize-space(.)='Free']").exists());
	}

	@Test
	void theOwningUserSeesACancellationActionOnAConfirmationThatHasNotStarted() throws Exception {
		Room ada = room("Ada Lovelace 101");
		MockHttpSession session = sessionAs("Amina El Idrissi");

		MvcResult saved = mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-15")
						.param("start", "08:00")
						.param("end", "09:00")
						.session(session))
				.andExpect(status().is3xxRedirection())
				.andReturn();

		String confirmationUrl = saved.getResponse().getRedirectedUrl();
		mockMvc.perform(get(confirmationUrl).session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Booking confirmed")))
				.andExpect(xpath("//form[@action='" + confirmationUrl + "/cancellation']"
						+ "/button[normalize-space(.)='Cancel Booking']").exists());
	}

	@Test
	void cancellingKeepsTheBookingReadableAtItsConfirmation() throws Exception {
		Room ada = room("Ada Lovelace 101");
		MockHttpSession session = sessionAs("Amina El Idrissi");

		MvcResult saved = mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-15")
						.param("start", "08:00")
						.param("end", "09:00")
						.session(session))
				.andExpect(status().is3xxRedirection())
				.andReturn();
		String confirmationUrl = saved.getResponse().getRedirectedUrl();

		mockMvc.perform(post(confirmationUrl + "/cancellation").session(session))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(confirmationUrl));

		mockMvc.perform(get(confirmationUrl).session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Booking cancelled")))
				.andExpect(content().string(containsString("Ada Lovelace 101")))
				.andExpect(content().string(containsString("Tuesday, 15 December 2026")))
				.andExpect(content().string(containsString("Start: 08:00")))
				.andExpect(content().string(containsString("End: 09:00")))
				.andExpect(xpath("//form[@action='" + confirmationUrl + "/cancellation']").doesNotExist());

		assertEquals(1, bookings.count());
		Long bookingId = Long.valueOf(confirmationUrl.substring(confirmationUrl.lastIndexOf('/') + 1));
		assertTrue(bookings.findById(bookingId).orElseThrow().isCancelled());
	}

	@Test
	void cancellingFreesTheSlotsOnTheDayGridAndTheyCanBeBookedAgain() throws Exception {
		Room ada = room("Ada Lovelace 101");
		MockHttpSession amina = sessionAs("Amina El Idrissi");

		MvcResult saved = mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-15")
						.param("start", "08:00")
						.param("end", "09:00")
						.session(amina))
				.andExpect(status().is3xxRedirection())
				.andReturn();
		String confirmationUrl = saved.getResponse().getRedirectedUrl();

		mockMvc.perform(post(confirmationUrl + "/cancellation").session(amina))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(get("/").param("date", "2026-12-15").session(amina))
				.andExpect(status().isOk())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[1]/a[normalize-space(.)='Free']").exists())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[2]/a[normalize-space(.)='Free']").exists());

		mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-15")
						.param("start", "08:00")
						.param("end", "09:00")
						.session(sessionAs("Youssef Benali")))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("/bookings/*"));

		assertEquals(2, bookings.count());
		assertEquals(2, slots.findByRoomAndDate(ada, LocalDate.parse("2026-12-15")).size());
	}

	@Test
	void anotherUserSeesNoCancellationActionAndCannotCancel() throws Exception {
		Room ada = room("Ada Lovelace 101");
		MockHttpSession amina = sessionAs("Amina El Idrissi");

		MvcResult saved = mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-15")
						.param("start", "08:00")
						.param("end", "09:00")
						.session(amina))
				.andExpect(status().is3xxRedirection())
				.andReturn();
		String confirmationUrl = saved.getResponse().getRedirectedUrl();
		Long bookingId = Long.valueOf(confirmationUrl.substring(confirmationUrl.lastIndexOf('/') + 1));
		MockHttpSession youssef = sessionAs("Youssef Benali");

		mockMvc.perform(get(confirmationUrl).session(youssef))
				.andExpect(status().isOk())
				.andExpect(xpath("//form[@action='" + confirmationUrl + "/cancellation']").doesNotExist());

		mockMvc.perform(post(confirmationUrl + "/cancellation").session(youssef))
				.andExpect(status().isForbidden())
				.andExpect(content().string(containsString("You can cancel only your own Booking.")));

		assertFalse(bookings.findById(bookingId).orElseThrow().isCancelled());
		assertEquals(2, slots.findByRoomAndDate(ada, LocalDate.parse("2026-12-15")).size());

		mockMvc.perform(get(confirmationUrl).session(amina))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Booking confirmed")))
				.andExpect(xpath("//form[@action='" + confirmationUrl + "/cancellation']").exists());
	}

	@Test
	void aStartedBookingHasNoCancellationActionAndCannotBeCancelled() throws Exception {
		Room ada = room("Ada Lovelace 101");
		LocalDate date = LocalDate.parse("2026-12-14");
		hold(ada, date, LocalTime.parse("09:00"), LocalTime.parse("09:30"), user("Amina El Idrissi"));
		Long bookingId = bookings.findAll().get(0).getId();
		String confirmationUrl = "/bookings/" + bookingId;
		MockHttpSession session = sessionAs("Amina El Idrissi");

		mockMvc.perform(get(confirmationUrl).session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Booking confirmed")))
				.andExpect(xpath("//form[@action='" + confirmationUrl + "/cancellation']").doesNotExist());

		mockMvc.perform(post(confirmationUrl + "/cancellation").session(session))
				.andExpect(status().isConflict())
				.andExpect(content().string(containsString(
						"A Booking cannot be cancelled once its first Slot has started.")));

		assertFalse(bookings.findById(bookingId).orElseThrow().isCancelled());
		assertEquals(1, slots.findByRoomAndDate(ada, date).size());
	}

	@Test
	void noEditOrMoveActionExistsForABooking() throws Exception {
		Room ada = room("Ada Lovelace 101");
		MockHttpSession session = sessionAs("Amina El Idrissi");

		MvcResult saved = mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-15")
						.param("start", "08:00")
						.param("end", "09:00")
						.session(session))
				.andExpect(status().is3xxRedirection())
				.andReturn();
		String confirmationUrl = saved.getResponse().getRedirectedUrl();

		mockMvc.perform(get(confirmationUrl).session(session))
				.andExpect(status().isOk())
				.andExpect(xpath("//a[contains(@href, 'edit') or contains(@href, 'move')]").doesNotExist())
				.andExpect(xpath("//form[contains(@action, 'edit') or contains(@action, 'move')]").doesNotExist())
				.andExpect(xpath("//button[contains(normalize-space(.), 'Edit') or contains(normalize-space(.), 'Move')]").doesNotExist());

		for (String action : List.of("/edit", "/move")) {
			mockMvc.perform(get(confirmationUrl + action).session(session))
					.andExpect(status().isNotFound());
			mockMvc.perform(post(confirmationUrl + action).session(session))
					.andExpect(status().isNotFound());
		}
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
