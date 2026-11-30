package tp3Tests;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import entityClasses.LessonsLearned;
import entityClasses.ParticipationReport;
import entityClasses.ParticipationReport.Column;
import entityClasses.ParticipationReport.Row;

/*******
 * <p> Title: ParticipationReportTest Class. </p>
 *
 * <p> Description: TP3 user story US-S8, "Assess per-contributor participation".  Three
 * contributors: ana (two lessons in two modules, one with 2.25 hours of experience), ben (one
 * lesson, 1.5 hours) and cal (nothing).</p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3
 */
class ParticipationReportTest {

	private TestDatabase t;
	private int anaFirst;

	@BeforeEach
	void setUp() throws SQLException {
		t = new TestDatabase("participation");
		t.contributor("ana");
		t.contributor("ben");
		t.contributor("cal");
		anaFirst = t.lesson("Start early", "ana", 2);
		int anaSecond = t.lesson("Read the rubric", "ana", 5);
		int ben = t.lesson("Ask in office hours", "ben", 2);
		t.db.addExperience(anaSecond, "ana", LessonsLearned.ROLE_CONTRIBUTOR, "Did it", "Like so",
				2.25, "Alone");
		t.db.addExperience(ben, "ben", LessonsLearned.ROLE_CONTRIBUTOR, "Did it", "Like so", 1.5,
				"Alone");
		t.set("lessonsDB", "dateUpdated", "2026-11-01T10:00:00", anaFirst);
		t.set("lessonsDB", "dateUpdated", "2026-11-20T10:00:00", anaSecond);
		t.set("lessonsDB", "dateUpdated", "2026-10-15T09:00:00", ben);
	}

	@AfterEach
	void tearDown() throws SQLException { t.close(); }

	private ParticipationReport report() { return t.db.getParticipationReport(TestDatabase.STAFF); }

	@Test
	@DisplayName("S8: exactly one row per contributor, including one with no activity")
	void oneRowPerContributorIncludingZeroActivity() {
		List<Row> rows = report().getRows();
		assertEquals(3, rows.size());
		assertNotEquals(rows.get(0).getContributor(), rows.get(1).getContributor());
		assertNotEquals(rows.get(0).getContributor(), rows.get(2).getContributor());
		assertNotEquals(rows.get(1).getContributor(), rows.get(2).getContributor());
		Row cal = report().rowFor("cal");
		assertEquals(0, cal.getActivityCount());
		assertEquals(0, cal.getModulesTouched());
		assertEquals("0.0", cal.hoursText());
		assertEquals("Never", cal.lastActiveText());
	}

	@Test
	@DisplayName("S8: activity, modules, hours and last active match the stored records")
	void countsModulesAndHoursCorrectly() {
		Row ana = report().rowFor("ana");
		assertEquals(3, ana.getActivityCount(), "2 lessons + 1 experience");
		assertEquals(2, ana.getModulesTouched());
		assertEquals("2.3", ana.hoursText(), "2.25 hours rounds to one decimal");
		assertEquals("2026-11-20", ana.lastActiveText());
		Row ben = report().rowFor("ben");
		assertEquals(2, ben.getActivityCount());
		assertEquals(1, ben.getModulesTouched());
		assertEquals(1.5, ben.getHoursLogged());
		assertEquals("2026-10-15", ben.lastActiveText());
	}

	@Test
	@DisplayName("S8: the report opens sorted by last active, newest first")
	void defaultSortNewestFirst() {
		assertEquals(List.of("ana", "ben", "cal"), names(report().getRows()));
	}

	private List<String> names(List<Row> rows) {
		List<String> names = new ArrayList<>();
		for (Row row : rows) names.add(row.getContributor());
		return names;
	}

	@Test
	@DisplayName("S8: every column sorts both ways and keeps every row")
	void sortsByEachColumnBothDirections() {
		ParticipationReport r = report();
		for (Column column : Column.values()) {
			List<Row> up = r.sortedBy(column, true);
			List<Row> down = r.sortedBy(column, false);
			assertEquals(3, up.size());
			assertEquals(3, down.size());
			assertTrue(names(up).containsAll(names(r.getRows())), column + " lost a row");
			assertTrue(names(down).containsAll(names(r.getRows())), column + " lost a row");
			for (int i = 1; i < up.size(); i++) {
				assertTrue(ParticipationReport.compare(up.get(i - 1), up.get(i), column) <= 0,
						column + " ascending is out of order");
				assertTrue(ParticipationReport.compare(down.get(i - 1), down.get(i), column) >= 0,
						column + " descending is out of order");
			}
		}
	}

	@Test
	@DisplayName("S8: a damaged record is left out of the totals; the contributor is still listed")
	void listsContributorWithDamagedRecord() throws SQLException {
		t.set("lessonsDB", "category", "BOGUS", anaFirst);
		ParticipationReport r = report();
		assertEquals(3, r.getRows().size());
		Row ana = r.rowFor("ana");
		assertEquals(2, ana.getActivityCount(), "the damaged lesson no longer counts");
		assertEquals(1, ana.getModulesTouched());
		assertEquals("1 record unavailable", ana.noteText());
	}

	@Test
	@DisplayName("S8: a contributor asking for the report gets a refusal and no data")
	void deniesNonStaffAccess() {
		ParticipationReport r = t.db.getParticipationReport(TestDatabase.STUDENT);
		assertEquals(ParticipationReport.STAFF_ONLY, r.getError());
		assertTrue(r.getRows().isEmpty());
	}
}
