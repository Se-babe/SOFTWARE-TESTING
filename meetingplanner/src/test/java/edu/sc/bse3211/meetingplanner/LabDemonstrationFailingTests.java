package edu.sc.bse3211.meetingplanner;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests written with <strong>stricter expectations than this codebase implements</strong>.
 * They are meant to <strong>fail on purpose</strong> when you run {@code mvn test}, so you can
 * discuss in your presentation: calendar realism (Gregorian months), boundary semantics for
 * touching meetings, exact error wording, and lookup rules.
 * <p>
 * Class name ends with {@code Tests} (plural). Maven: {@code mvn "-Dtest=LabDemonstrationFailingTests" test}.
 * Wrong name ({@code LabDemonstrationFailingTest}) matches no class —
 * Surefire reports "No tests were executed".
 * <p>
 * One intentional failure lives in each of {@code CalendarTest}, {@code MeetingTest},
 * {@code OrganizationTest}, {@code PersonTest}, and {@code RoomTest} ({@code presentation_*} methods)
 * plus the six grouped here — see {@code Unit_Test_Plan.txt} for subsets.
 */
public class LabDemonstrationFailingTests {

	private static Meeting timed(int month, int day, int start, int end, String description) {
		Meeting m = new Meeting(month, day, start, end);
		m.setDescription(description);
		return m;
	}

	/**
	 * Real-world February has at most 29 days; Feb 30 should not be bookable.
	 * This app only validates {@code 1..31} for every month, so booking succeeds → test fails.
	 */
	@Test(expected = TimeConflictException.class)
	public void testFebruary30_realGregorian_expectTimeConflict() throws TimeConflictException {
		Calendar cal = new Calendar();
		cal.addMeeting(timed(2, 30, 10, 11, "Should not exist"));
	}

	/**
	 * April has only 30 days; April 31 is invalid in real calendars.
	 * Same limitation as February 30 — the app still accepts day 31 here.
	 */
	@Test(expected = TimeConflictException.class)
	public void testApril31_realGregorian_expectTimeConflict() throws TimeConflictException {
		Calendar cal = new Calendar();
		cal.addMeeting(timed(4, 31, 14, 15, "Should not exist"));
	}

	/**
	 * Many students assume “meeting until 11” and “meeting from 11” do not clash.
	 * {@link Calendar#addMeeting} treats the end hour as inclusive for overlaps, so this fails.
	 */
	@Test
	public void testAdjacentSlots_touchingHours_studentExpectsBothAllowed() throws TimeConflictException {
		Calendar cal = new Calendar();
		cal.addMeeting(timed(9, 14, 10, 11, "Slot A"));
		try {
			cal.addMeeting(timed(9, 14, 11, 12, "Slot B"));
		} catch (TimeConflictException e) {
			fail("Presentation note: expected touching slots to both succeed; app rejected with: " + e.getMessage());
		}
	}

	/**
	 * Wrong guess at the exact exception text — useful demo that assertions should match real messages.
	 */
	@Test
	public void testDay32_wrongExpectedMessageDetail() {
		try {
			new Calendar().addMeeting(timed(8, 32, 9, 10, "oops"));
			fail("should throw");
		} catch (TimeConflictException e) {
			assertEquals("Day value out of range for any month", e.getMessage());
		}
	}

	/**
	 * Organisation lookup is exact string match; lowercase ID does not resolve.
	 */
	@Test
	public void testRoomLookup_caseInsensitive_studentAssumption() throws Exception {
		Organization org = new Organization();
		try {
			Room r = org.getRoom("lab2");
			assertEquals("LAB2", r.getID());
		} catch (Exception e) {
			fail("Presentation note: assumed case-insensitive room IDs like web logins; actually: " + e.getMessage());
		}
	}

	/**
	 * Same issue for employee names — trimming/case folding not implemented.
	 */
	@Test
	public void testEmployeeLookup_extraSpaces_studentAssumption() throws Exception {
		Organization org = new Organization();
		try {
			Person p = org.getEmployee(" Namugga Martha ");
			assertEquals("Namugga Martha", p.getName());
		} catch (Exception e) {
			fail("Presentation note: assumed tolerant whitespace in names; actually: " + e.getMessage());
		}
	}
}
