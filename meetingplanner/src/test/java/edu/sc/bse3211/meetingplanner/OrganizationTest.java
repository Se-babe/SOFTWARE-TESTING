package edu.sc.bse3211.meetingplanner;

import static org.junit.Assert.*;

import org.junit.Test;

public class OrganizationTest {

	// ORG-001
	@Test
	public void testGetRoomExists() throws Exception {
		Organization org = new Organization();
		Room r = org.getRoom("LLT6B");
		assertEquals("LLT6B", r.getID());
	}

	// ORG-002
	@Test
	public void testAllPredefinedRoomsReachable() throws Exception {
		Organization org = new Organization();
		String[] ids = new String[] { "LLT6A", "LLT6B", "LLT3A", "LLT2C", "LAB2" };
		for (String id : ids) {
			assertEquals(id, org.getRoom(id).getID());
		}
	}

	// ORG-003
	@Test
	public void testGetEmployeeExists() throws Exception {
		Organization org = new Organization();
		Person p = org.getEmployee("Namugga Martha");
		assertEquals("Namugga Martha", p.getName());
	}

	// ORG-004
	@Test
	public void testAllPredefinedEmployeesReachable() throws Exception {
		Organization org = new Organization();
		String[] names = new String[] {
				"Namugga Martha", "Shema Collins", "Acan Brenda",
				"Kazibwe Julius", "Kukunda Lynn"
		};
		for (String n : names) {
			assertEquals(n, org.getEmployee(n).getName());
		}
	}

	// ORG-005
	@Test
	public void testGetRoomMissingThrows() throws Exception {
		Organization org = new Organization();
		try {
			org.getRoom("ROOM999");
			fail("should throw");
		} catch (Exception e) {
			assertEquals("Requested room does not exist", e.getMessage());
		}
	}

	// ORG-006
	@Test
	public void testGetEmployeeWrongSpellingThrows() throws Exception {
		Organization org = new Organization();
		try {
			org.getEmployee("namugga martha");
			fail();
		} catch (Exception e) {
			assertEquals("Requested employee does not exist", e.getMessage());
			assertTrue(e.getMessage().contains("employee"));
		}
	}

	// ORG-007
	@Test
	public void testGetEmployeeEmptyStringThrows() throws Exception {
		Organization org = new Organization();
		try {
			org.getEmployee("");
			fail();
		} catch (Exception e) {
			assertEquals("Requested employee does not exist", e.getMessage());
		}
	}

	// ORG-008
	@Test
	public void testRoomListsNonEmpty() {
		Organization org = new Organization();
		assertEquals(5, org.getRooms().size());
		assertEquals(5, org.getEmployees().size());
	}

	// ORG-009
	@Test
	public void testGetRoomNullArgument_noMatch_throws() throws Exception {
		Organization org = new Organization();
		try {
			org.getRoom(null);
			fail();
		} catch (Exception e) {
			assertEquals("Requested room does not exist", e.getMessage());
		}
	}

	// ORG-010
	@Test
	public void testGetEmployeeNullArgument_noMatch_throws() throws Exception {
		Organization org = new Organization();
		try {
			org.getEmployee(null);
			fail();
		} catch (Exception e) {
			assertEquals("Requested employee does not exist", e.getMessage());
		}
	}

	// ORG-011
	/**
	 * Presentation-only failure: lookup strings are matched exactly — surrounding spaces break the match.
	 */
	@Test
	public void presentation_studentExpectLeadingTrailingSpacesIgnoredOnEmployeeLookup() throws Exception {
		Organization org = new Organization();
		try {
			Person p = org.getEmployee("  Namugga Martha  ");
			assertEquals("Namugga Martha", p.getName());
		} catch (Exception e) {
			fail("Expected trimming to mimic web forms; actually: " + e.getMessage());
		}
	}

	// ORG-012
	/**
	 * Presentation-only failure: users often type multiple spaces between names.
	 */
	@Test
	public void presentation_studentExpectDoubleSpacesIgnoredOnEmployeeLookup() throws Exception {
		Organization org = new Organization();
		try {
			Person p = org.getEmployee("Namugga  Martha");
			assertEquals("Namugga Martha", p.getName());
		} catch (Exception e) {
			fail("Expected extra spaces to be ignored; actually: " + e.getMessage());
		}
	}

	// ORG-013
	/**
	 * Presentation-only failure: users often do not match capitalization exactly.
	 */
	@Test
	public void presentation_studentExpectCaseInsensitiveEmployeeLookup() throws Exception {
		Organization org = new Organization();
		try {
			Person p = org.getEmployee("namugga martha");
			assertEquals("Namugga Martha", p.getName());
		} catch (Exception e) {
			fail("Expected case-insensitive lookup; actually: " + e.getMessage());
		}
	}

	// Extra (not in ORG table): room lookup case-insensitivity
	/**
	 * Presentation-only failure: users may not match room ID capitalization.
	 */
	@Test
	public void presentation_studentExpectCaseInsensitiveRoomLookup() throws Exception {
		Organization org = new Organization();
		try {
			Room r = org.getRoom("llt6b");
			assertEquals("LLT6B", r.getID());
		} catch (Exception e) {
			fail("Expected case-insensitive lookup; actually: " + e.getMessage());
		}
	}
}
