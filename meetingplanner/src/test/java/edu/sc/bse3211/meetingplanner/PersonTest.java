package edu.sc.bse3211.meetingplanner;

import static org.junit.Assert.*;

import java.util.ArrayList;

import org.junit.Test;

public class PersonTest {

	private Meeting timed(int month, int day, int start, int end, String description) {
		Meeting m = new Meeting(month, day, start, end);
		m.setDescription(description);
		return m;
	}

	// PER-001
	@Test
	public void testVacationBlocksWholeDay() throws TimeConflictException {
		Person p = new Person("Test User");
		p.addMeeting(new Meeting(5, 15, "Annual leave"));
		assertTrue(p.isBusy(5, 15, 0, 23));
	}

	// PER-002
	@Test
	public void testPersonOverlapWrappedMessage() throws TimeConflictException {
		Person p = new Person("Busy Bee");
		p.addMeeting(timed(11, 11, 13, 14, "First slot"));
		try {
			p.addMeeting(timed(11, 11, 13, 15, "Collision"));
			fail();
		} catch (TimeConflictException e) {
			assertTrue(e.getMessage().contains("Busy Bee"));
			assertTrue(e.getMessage().contains("Conflict for attendee"));
			assertTrue(e.getMessage().contains("Overlap"));
		}
	}

	// PER-003
	@Test
	public void testPersonAgendaForDay() throws TimeConflictException {
		Person p = new Person("Agenda Person");
		ArrayList<Person> att = new ArrayList<Person>();
		att.add(p);
		Room rm = new Room("LLT6A");
		Meeting m = new Meeting(4, 4, 16, 17, att, rm, "Supervision");
		p.addMeeting(m);
		String day = p.printAgenda(4, 4);
		assertTrue(day.contains("Supervision"));
		assertTrue(day.contains("Agenda for 4/4"));
	}

	// PER-004
	@Test
	public void testPersonIllegalHourPropagates() {
		Person p = new Person("x");
		try {
			p.isBusy(2, 2, 10, 25);
			fail();
		} catch (TimeConflictException e) {
			assertEquals("Illegal hour.", e.getMessage());
		}
	}

	// PER-005
	@Test
	public void testPersonTwoMeetingsSameDayNoOverlap() throws TimeConflictException {
		Person p = new Person("Planner");
		p.addMeeting(timed(8, 8, 9, 10, "A"));
		p.addMeeting(timed(8, 8, 15, 16, "B"));
		assertTrue(p.isBusy(8, 8, 9, 10));
		assertTrue(p.isBusy(8, 8, 15, 16));
		assertFalse(p.isBusy(8, 8, 11, 14));
	}

	// PER-006
	@Test(expected = TimeConflictException.class)
	public void testPersonVacationOnBadMonthRejected() throws TimeConflictException {
		Person p = new Person("Away");
		p.addMeeting(new Meeting(13, 1, "Holiday"));
	}

	// PER-007
	@Test
	public void testVacationThenOverlappingTimedMeeting_rejected() throws TimeConflictException {
		Person p = new Person("Booked");
		p.addMeeting(new Meeting(7, 12, "Conference"));
		try {
			p.addMeeting(timed(7, 12, 10, 11, "Coffee"));
			fail("timed slot inside vacation day should overlap");
		} catch (TimeConflictException e) {
			assertTrue(e.getMessage().contains("Overlap"));
		}
	}

	// PER-008
	@Test
	public void testPersonIsBusy_endHourIllegal_propagates() {
		Person p = new Person("z");
		try {
			p.isBusy(3, 3, 10, -2);
			fail();
		} catch (TimeConflictException e) {
			assertEquals("Illegal hour.", e.getMessage());
		}
	}

	// PER-009
	@Test
	public void testGetMeetingAfterAdd_returnsSameDescription() throws TimeConflictException {
		Person p = new Person("Save check");
		p.addMeeting(timed(2, 2, 14, 15, "Saved"));
		Meeting got = p.getMeeting(2, 2, 0);
		assertEquals("Saved", got.getDescription());
	}

	// PER-010
	/**
	 * Presentation-only failure: conflict banner echoes the attendee name with original casing —
	 * asserting lowercase substring fails even though overlap happened.
	 */
	@Test
	public void presentation_studentExpectLowercaseOnlyInConflictBanner() throws TimeConflictException {
		Person p = new Person("Busy Bee");
		p.addMeeting(timed(1, 21, 9, 10, "Morning"));
		try {
			p.addMeeting(timed(1, 21, 9, 10, "Duplicate slot"));
			fail("overlap expected");
		} catch (TimeConflictException e) {
			assertTrue("presentation: expected lowercase name in banner; real message has capitals: " + e.getMessage(),
					e.getMessage().contains("busy bee"));
		}
	}
}
