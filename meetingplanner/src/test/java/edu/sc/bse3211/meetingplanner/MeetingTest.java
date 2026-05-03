package edu.sc.bse3211.meetingplanner;

import static org.junit.Assert.*;

import java.util.ArrayList;

import org.junit.Test;

public class MeetingTest {

	// MTG-001
	@Test
	public void testVacationConstructor_setsFullDay() {
		Meeting v = new Meeting(6, 1);
		assertEquals(0, v.getStartTime());
		assertEquals(23, v.getEndTime());
		assertEquals(6, v.getMonth());
		assertEquals(1, v.getDay());
	}

	// MTG-002
	@Test
	public void testVacationWithDescription_storesText() {
		Meeting v = new Meeting(7, 10, "Summer break");
		assertEquals("Summer break", v.getDescription());
		assertEquals(0, v.getStartTime());
		assertEquals(23, v.getEndTime());
	}

	// MTG-003
	@Test
	public void testTimedMeeting_setters() {
		Meeting m = new Meeting(2, 2, 10, 11);
		m.setDescription("Quick sync");
		assertEquals("Quick sync", m.getDescription());
		m.setEndTime(12);
		assertEquals(12, m.getEndTime());
	}

	

	// MTG-004
	@Test
	public void testFullConstructor_roundTrip() {
		ArrayList<Person> people = new ArrayList<Person>();
		people.add(new Person("Alice"));
		Room r = new Room("X1");
		Meeting m = new Meeting(8, 9, 14, 15, people, r, "Board meeting");
		assertSame(r, m.getRoom());
		assertEquals(1, m.getAttendees().size());
		assertEquals("Board meeting", m.getDescription());
	}

	// MTG-005
	@Test
	public void testToString_simpleTimedMeeting_handlesMissingRoomAndAttendees() {
		Meeting m = new Meeting(1, 2, 8, 9);
		m.setDescription("Tutorial");
		String s = m.toString();
		assertTrue(s.contains("Tutorial"));
		assertTrue(s.contains("n/a"));
		assertTrue(s.contains("(none)"));
		assertTrue(s.contains("1/2"));
		assertTrue(s.contains("8 - 9"));
	}

	// MTG-006
	@Test
	public void testToString_withRoomAndAttendees_formatsAttendanceLine() {
		ArrayList<Person> group = new ArrayList<Person>();
		group.add(new Person("Ben"));
		group.add(new Person("Chris"));
		Room hall = new Room("H1");
		Meeting m = new Meeting(3, 4, 12, 13, group, hall, "Seminar");
		String s = m.toString();
		assertTrue(s.contains("H1"));
		assertTrue(s.contains("Seminar"));
		assertTrue(s.contains("Ben"));
		assertTrue(s.contains("Chris"));
		assertFalse(s.endsWith(","));
	}

	// MTG-007
	@Test
	public void testAddAttendee_initializesListWhenNull() {
		Meeting m = new Meeting();
		m.addAttendee(new Person("Late join"));
		assertEquals(1, m.getAttendees().size());
		assertEquals("Late join", m.getAttendees().get(0).getName());
	}

	// MTG-008
	@Test
	public void testRemoveAttendee_whenEmpty_noCrash() {
		Meeting m = new Meeting();
		m.removeAttendee(new Person("Nobody"));
		assertNull(m.getAttendees());
	}

	// MTG-009
	@Test
	public void testRemoveAttendee_existingPerson() {
		Meeting m = new Meeting();
		Person p = new Person("Temp");
		m.addAttendee(p);
		m.removeAttendee(p);
		assertEquals(0, m.getAttendees().size());
	}

	

	

	// MTG-010
	@Test
	public void testDefaultConstructor_intFieldsDefaultToZero() {
		Meeting m = new Meeting();
		assertEquals(0, m.getMonth());
		assertEquals(0, m.getDay());
		assertEquals(0, m.getStartTime());
		assertEquals(0, m.getEndTime());
	}

	// MTG-011
	@Test
	public void testTwoArgVacation_nullDescriptionAllowed() {
		Meeting m = new Meeting(4, 4);
		assertNull(m.getDescription());
		assertEquals(23, m.getEndTime());
	}

	// MTG-012
	@Test
	public void testSetRoom_roundTrip() {
		Meeting m = new Meeting(1, 1, 10, 11);
		Room r = new Room("R99");
		m.setRoom(r);
		assertSame(r, m.getRoom());
	}

	// MTG-013
	/**
	 * Presentation-only failure: two-arg vacation constructor leaves {@link Meeting#getDescription()}
	 * {@code null}; student guessed empty string {@code ""}.
	 */
	@Test
	public void presentation_studentExpectVacationUsesEmptyDescriptionNotNull() {
		Meeting v = new Meeting(5, 6);
		assertEquals("Two-arg Meeting should expose empty description", "", v.getDescription());
	}

	// MTG-014
	@Test
	public void testRemoveAttendee_sameNameDifferentObject_removesExpected() {
		Meeting m = new Meeting();
		m.addAttendee(new Person("Alice"));
		m.removeAttendee(new Person("Alice"));
		assertEquals(0, m.getAttendees().size());
	}

	// MTG-015
	@Test
	public void testTimedMeeting_endBeforeStart_rejected() {
		try {
			new Meeting(2, 2, 15, 10);
			fail("Meeting should reject end time before start time");
		} catch (IllegalArgumentException e) {
			// expected
		}
	}
}
