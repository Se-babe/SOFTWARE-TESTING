package edu.sc.bse3211.meetingplanner;

import static org.junit.Assert.*;

import java.util.ArrayList;

import org.junit.Test;

public class RoomTest {

	private Meeting timed(int month, int day, int start, int end, String description) {
		Meeting m = new Meeting(month, day, start, end);
		m.setDescription(description);
		return m;
	}

	// ROM-001
	@Test
	public void testRoomAddMeetingWorks() throws TimeConflictException {
		Room r = new Room("LLT6A");
		Meeting m = timed(3, 20, 10, 11, "Lecture");
		r.addMeeting(m);
		assertTrue(r.isBusy(3, 20, 10, 11));
	}

	// ROM-002
	@Test
	public void testRoomIsBusyFalseOutsideBooking() throws TimeConflictException {
		Room r = new Room("LLT6B");
		r.addMeeting(timed(4, 12, 14, 16, "Workshop"));
		assertTrue("range that touches meeting end hour is still busy in this implementation",
				r.isBusy(4, 12, 16, 17));
		assertFalse(r.isBusy(4, 12, 17, 18));
	}

	// ROM-003
	@Test
	public void testRoomConflictPrependsRoomIdAndKeepsCause() throws TimeConflictException {
		Room r = new Room("LAB2");
		r.addMeeting(timed(9, 9, 14, 16, "Lab session"));
		try {
			r.addMeeting(timed(9, 9, 15, 17, "Crash"));
			fail();
		} catch (TimeConflictException e) {
			assertTrue(e.getMessage().contains("LAB2"));
			assertTrue(e.getMessage().contains("Conflict for room"));
			assertTrue(e.getMessage().contains("Overlap"));
		}
	}

	// ROM-004
	@Test
	public void testRoomInvalidMonth_propagatesMessage() {
		Room r = new Room("LLT3A");
		try {
			r.isBusy(0, 10, 9, 10);
			fail();
		} catch (TimeConflictException e) {
			assertEquals("Month does not exist.", e.getMessage());
		}
	}

	// ROM-005
	@Test
	public void testRoomPrintAgendaMonth_hasHeader() throws TimeConflictException {
		Room r = new Room("LLT3A");
		ArrayList<Person> att = new ArrayList<Person>();
		att.add(new Person("Student"));
		Meeting m = new Meeting(10, 2, 8, 9, att, r, "Lab");
		r.addMeeting(m);
		String s = r.printAgenda(10);
		assertTrue(s.contains("Agenda for 10"));
		assertTrue(s.contains("Lab"));
	}

	// ROM-006
	@Test
	public void testRoomRemoveMeeting_afterAdd_listShrinks() throws TimeConflictException {
		Room r = new Room("LLT2C");
		r.addMeeting(timed(11, 11, 10, 11, "One"));
		r.removeMeeting(11, 11, 0);
		assertFalse(r.isBusy(11, 11, 10, 11));
	}

	// ROM-007
	@Test(expected = TimeConflictException.class)
	public void testRoomDay32Rejected() throws TimeConflictException {
		Room r = new Room("LAB2");
		r.addMeeting(timed(3, 32, 9, 10, "invalid day"));
	}

	// ROM-008
	@Test
	public void testRoomIsBusy_reverseHoursThrowsLikeCalendar() {
		Room r = new Room("LLT6A");
		try {
			r.isBusy(5, 5, 15, 14);
			fail();
		} catch (TimeConflictException e) {
			assertEquals("Meeting starts before it ends.", e.getMessage());
		}
	}

	// ROM-009
	@Test
	public void testRoomGetMeetingReflectsBooking() throws TimeConflictException {
		Room r = new Room("LAB2");
		r.addMeeting(timed(8, 19, 16, 17, "Stored"));
		assertEquals("Stored", r.getMeeting(8, 19, 0).getDescription());
	}

	// ROM-010
	/**
	 * Presentation-only failure: student memorised HTTP-style prefix — overlap text never contains it.
	 */
	@Test
	public void presentation_studentExpectErrorPrefixBeforeRoomConflictLine() throws TimeConflictException {
		Room r = new Room("LLT6A");
		r.addMeeting(timed(6, 1, 13, 15, "Kickoff"));
		try {
			r.addMeeting(timed(6, 1, 14, 16, "Steals hour"));
			fail("overlap needed");
		} catch (TimeConflictException e) {
			assertTrue("student guessed HTTP-ish diagnostic tag", e.getMessage().startsWith("ERROR "));
		}
	}
}
