package edu.sc.bse3211.meetingplanner;

import static org.junit.Assert.*;

import java.util.ArrayList;

import org.junit.Test;

/**
 * Calendar behaviour: valid bookings, illegal dates/times, overlaps, agenda, clearing.
 */
public class CalendarTest {

	private static Meeting timedMeeting(int month, int day, int start, int end, String description) {
		Meeting m = new Meeting(month, day, start, end);
		m.setDescription(description);
		return m;
	}

	@Test
	public void testAddMeeting_holiday() {
		Calendar calendar = new Calendar();
		try {
			Meeting janan = new Meeting(2, 16, "Janan Luwum");
			calendar.addMeeting(janan);
			boolean added = calendar.isBusy(2, 16, 0, 23);
			assertTrue("Janan Luwum Day should be marked as busy on the calendar", added);
		} catch (TimeConflictException e) {
			fail("Should not throw exception: " + e.getMessage());
		}
	}

	@Test
	public void testAddNormalMeeting_januaryAfternoon() throws TimeConflictException {
		Calendar cal = new Calendar();
		cal.addMeeting(timedMeeting(1, 10, 14, 16, "Team sync"));
		assertTrue(cal.isBusy(1, 10, 14, 15));
		assertFalse("slot after meeting should be free", cal.isBusy(1, 10, 17, 18));
	}

	@Test
	public void testDecemberBooking_allowed() throws TimeConflictException {
		Calendar cal = new Calendar();
		cal.addMeeting(timedMeeting(12, 5, 15, 17, "Exam prep"));
		assertTrue(cal.isBusy(12, 5, 15, 16));
	}

	@Test(expected = TimeConflictException.class)
	public void testFebruary35_rejectedDayOutOfRange() throws TimeConflictException {
		Calendar cal = new Calendar();
		cal.addMeeting(timedMeeting(2, 35, 9, 10, "Impossible day"));
	}

	@Test
	public void testFebruary35_correctReasonInMessage() {
		Calendar cal = new Calendar();
		try {
			cal.addMeeting(timedMeeting(2, 35, 9, 10, "Bad"));
			fail("expected TimeConflictException");
		} catch (TimeConflictException e) {
			assertEquals("Day does not exist.", e.getMessage());
		}
	}

	@Test
	public void testInvalidDayZero_exceptionMessage() {
		Calendar cal = new Calendar();
		try {
			cal.addMeeting(timedMeeting(3, 0, 8, 9, "Bad"));
			fail("expected exception");
		} catch (TimeConflictException e) {
			assertEquals("Day does not exist.", e.getMessage());
		}
	}

	@Test
	public void testInvalidMonthZero_exceptionMessage() {
		Calendar cal = new Calendar();
		try {
			cal.isBusy(0, 10, 8, 9);
			fail("expected exception");
		} catch (TimeConflictException e) {
			assertEquals("Month does not exist.", e.getMessage());
		}
	}

	@Test
	public void testInvalidMonth13_exceptionMessage() {
		Calendar cal = new Calendar();
		try {
			cal.isBusy(13, 1, 2, 3);
			fail();
		} catch (TimeConflictException e) {
			assertEquals("Month does not exist.", e.getMessage());
		}
	}

	@Test
	public void testStartAfterEnd_shouldFailWithCorrectMessage() {
		Calendar cal = new Calendar();
		try {
			cal.addMeeting(timedMeeting(4, 5, 18, 10, "backwards"));
			fail("should have thrown");
		} catch (TimeConflictException e) {
			assertEquals("Meeting starts before it ends.", e.getMessage());
		}
	}

	@Test
	public void testStartEqualsEnd_shouldFail() {
		Calendar cal = new Calendar();
		try {
			cal.addMeeting(timedMeeting(4, 6, 14, 14, "zero length"));
			fail();
		} catch (TimeConflictException e) {
			assertEquals("Meeting starts before it ends.", e.getMessage());
		}
	}

	@Test
	public void testHour24_shouldFailEndHour() {
		Calendar cal = new Calendar();
		try {
			cal.isBusy(5, 5, 10, 24);
			fail("should throw");
		} catch (TimeConflictException e) {
			assertEquals("Illegal hour.", e.getMessage());
		}
	}

	@Test
	public void testNegativeStartHour_shouldFail() {
		Calendar cal = new Calendar();
		try {
			cal.isBusy(5, 5, -1, 5);
			fail();
		} catch (TimeConflictException e) {
			assertEquals("Illegal hour.", e.getMessage());
		}
	}

	@Test
	public void testDoubleBooking_overlapMessageMentionsExistingTitle() throws TimeConflictException {
		Calendar cal = new Calendar();
		cal.addMeeting(timedMeeting(6, 6, 10, 12, "First block"));
		try {
			cal.addMeeting(timedMeeting(6, 6, 11, 13, "Second block"));
			fail("overlap should not be allowed");
		} catch (TimeConflictException e) {
			assertTrue(e.getMessage().contains("Overlap"));
			assertTrue(e.getMessage().contains("First block"));
			assertTrue(e.getMessage().contains("10"));
			assertTrue(e.getMessage().contains("12"));
		}
	}

	@Test
	public void testDoubleBooking_nullDescriptionStillOverlapThrows() throws TimeConflictException {
		Calendar cal = new Calendar();
		cal.addMeeting(new Meeting(6, 15, 10, 12));
		try {
			cal.addMeeting(new Meeting(6, 15, 11, 13));
			fail();
		} catch (TimeConflictException e) {
			assertTrue(e.getMessage().contains("Overlap"));
			assertTrue(e.getMessage().contains("(no description)"));
		}
	}

	@Test
	public void testPrintAgendaForDay_containsDescription() throws TimeConflictException {
		Calendar cal = new Calendar();
		ArrayList<Person> att = new ArrayList<Person>();
		att.add(new Person("Lead"));
		Room rm = new Room("LLT2C");
		Meeting m = new Meeting(7, 7, 9, 10, att, rm, "Stand-up");
		cal.addMeeting(m);
		String agenda = cal.printAgenda(7, 7);
		assertTrue(agenda.contains("Stand-up"));
		assertTrue(agenda.startsWith("Agenda for 7/7"));
	}

	@Test
	public void testClearSchedule_dayEmptied() throws TimeConflictException {
		Calendar cal = new Calendar();
		cal.addMeeting(timedMeeting(8, 8, 12, 13, "Lunch"));
		cal.clearSchedule(8, 8);
		assertFalse(cal.isBusy(8, 8, 12, 13));
	}

	@Test
	public void testGetMeetingOnEmptyDay_throwsIndexOutOfBounds() throws TimeConflictException {
		Calendar cal = new Calendar();
		try {
			cal.getMeeting(1, 15, 0);
			fail("expected IndexOutOfBoundsException");
		} catch (IndexOutOfBoundsException e) {
			assertNotNull(e);
		}
	}

	@Test
	public void testRemoveMeetingInvalidIndex_throws() throws TimeConflictException {
		Calendar cal = new Calendar();
		try {
			cal.removeMeeting(2, 2, 0);
			fail("expected exception");
		} catch (IndexOutOfBoundsException e) {
			assertNotNull(e);
		}
	}

	@Test
	public void testPrintAgendaMonth_hasHeaderEvenIfQuietDay() {
		Calendar cal = new Calendar();
		String agenda = cal.printAgenda(3);
		assertTrue(agenda.startsWith("Agenda for 3"));
	}

	@Test
	public void testTwoFullDayVacationsSameDay_secondCausesOverlap() throws TimeConflictException {
		Calendar cal = new Calendar();
		cal.addMeeting(new Meeting(9, 20, "Away"));
		try {
			cal.addMeeting(new Meeting(9, 20, "Also away"));
			fail("second whole-day block should overlap");
		} catch (TimeConflictException e) {
			assertTrue(e.getMessage().contains("Overlap"));
			assertTrue(e.getMessage().contains("Away"));
		}
	}

	@Test
	public void testFebruary35_isBusyPathThrowsSameDayMessage() {
		Calendar cal = new Calendar();
		try {
			cal.isBusy(2, 35, 9, 10);
			fail();
		} catch (TimeConflictException e) {
			assertEquals("Day does not exist.", e.getMessage());
		}
	}

	@Test
	public void testInnerMeetingContainedWithinOuter_rejectedOverlap() throws TimeConflictException {
		Calendar cal = new Calendar();
		cal.addMeeting(timedMeeting(10, 10, 9, 17, "Town hall"));
		try {
			cal.addMeeting(timedMeeting(10, 10, 12, 13, "Breakout"));
			fail();
		} catch (TimeConflictException e) {
			assertTrue(e.getMessage().contains("Overlap"));
			assertTrue(e.getMessage().contains("Town hall"));
		}
	}

	@Test
	public void testRemoveMeeting_thenSameSlotBookableAgain() throws TimeConflictException {
		Calendar cal = new Calendar();
		cal.addMeeting(timedMeeting(11, 22, 13, 14, "Once"));
		cal.removeMeeting(11, 22, 0);
		cal.addMeeting(timedMeeting(11, 22, 13, 14, "Replacement"));
		assertTrue(cal.isBusy(11, 22, 13, 14));
	}

	@Test
	public void testLateNightWindow_stillWithinSameDay() throws TimeConflictException {
		Calendar cal = new Calendar();
		cal.addMeeting(timedMeeting(12, 12, 22, 23, "Late"));
		assertTrue(cal.isBusy(12, 12, 22, 23));
		assertFalse(cal.isBusy(12, 12, 20, 21));
	}

	@Test
	public void testWholeDayMeeting_blocksMorningSlice() throws TimeConflictException {
		Calendar cal = new Calendar();
		cal.addMeeting(new Meeting(5, 5, "Retreat"));
		assertTrue(cal.isBusy(5, 5, 8, 12));
	}

	/**
	 * Presentation-only failure: expects Feb 29 to be rejected for every year — this app allows
	 * {@code day} values 1..31 for February, so the booking succeeds and no exception appears.
	 */
	@Test(expected = TimeConflictException.class)
	public void presentation_studentExpectFeb29AlwaysIllegal() throws TimeConflictException {
		new Calendar().addMeeting(timedMeeting(2, 29, 9, 10, "Leap-year confusion demo"));
	}
}
