package tp3Tests;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import entityClasses.EngagementReport;
import entityClasses.EngagementReport.Kind;
import entityClasses.LessonsLearned;
import entityClasses.LessonsLearnedList;

/*******
 * <p> Title: EngagementGapTest Class. </p>
 *
 * <p> Description: TP3 user story US-S9, "Spot modules/lessons with no engagement".  "Now" is
 * fixed at 2026-11-29 noon, so the 30-day window starts 2026-10-30 noon.</p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3
 */
class EngagementGapTest {

	private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 29, 12, 0);

	private TestDatabase t;
	private int fresh;
	private int stale;

	@BeforeEach
	void setUp() throws SQLException {
		t = new TestDatabase("engagement");
		t.contributor("ana");
		fresh = t.lesson("Start early", "ana", 2);
		stale = t.lesson("Read the rubric", "ana", 3);
		t.set("lessonsDB", "dateUpdated", "2026-11-28T09:00:00", fresh);
		t.set("lessonsDB", "dateUpdated", "2026-09-01T09:00:00", stale);
	}

	@AfterEach
	void tearDown() throws SQLException { t.close(); }

	private EngagementReport report() { return t.db.getEngagementReport(TestDatabase.STAFF, NOW); }

	@Test
	@DisplayName("S9: a module or lesson with no activity in the last 30 days is flagged")
	void flagsZeroActivity() {
		EngagementReport r = report();
		assertNotNull(r.find(Kind.MODULE, 3), "module 3's only lesson is from September");
		assertNotNull(r.find(Kind.MODULE, 7), "module 7 has no lessons at all");
		assertNull(r.find(Kind.MODULE, 7).getLastActivity());
		assertNotNull(r.find(Kind.LESSON, stale));
	}

	@Test
	@DisplayName("S9: one activity inside the window is enough not to be flagged (boundary)")
	void ignoresOneActivity() throws SQLException {
		assertNull(report().find(Kind.MODULE, 2));
		assertNull(report().find(Kind.LESSON, fresh));
		t.set("lessonsDB", "dateUpdated", "2026-10-30T12:00:00", stale);
		assertNull(report().find(Kind.MODULE, 3), "exactly 30 days ago still counts");
		t.set("lessonsDB", "dateUpdated", "2026-10-30T11:59:59", stale);
		assertNotNull(report().find(Kind.MODULE, 3), "one second earlier does not");
	}

	@Test
	@DisplayName("S9: staff can open a flagged module and mark it reviewed; it stays listed")
	void staffCanOpenOrMarkReviewed() {
		LessonsLearnedList inModule3 = t.db.getLessonsInModule(3, TestDatabase.STAFF);
		assertEquals(1, inModule3.size());
		assertEquals(stale, inModule3.getAll().get(0).getId());

		assertFalse(report().find(Kind.MODULE, 3).isReviewed());
		assertEquals("", t.db.markReviewed(Kind.MODULE, 3, "staff1", TestDatabase.STAFF));
		assertEquals("", t.db.markReviewed(Kind.MODULE, 3, "staff1", TestDatabase.STAFF),
				"marking twice is fine");
		assertEquals("", t.db.markReviewed(Kind.LESSON, stale, "staff1", TestDatabase.STAFF));
		EngagementReport.Item item = report().find(Kind.MODULE, 3);
		assertNotNull(item, "a reviewed module stays on the list");
		assertTrue(item.isReviewed());
		assertTrue(report().find(Kind.LESSON, stale).isReviewed());
		assertTrue(item.toString().endsWith("[Reviewed]"));
	}

	@Test
	@DisplayName("S9: with nothing flagged the page says every module has activity")
	void showsEmptyMessage() {
		LessonsLearnedList all = new LessonsLearnedList();
		for (int m = LessonsLearned.MODULE_MIN; m <= LessonsLearned.MODULE_MAX; m++) {
			LessonsLearned l = new LessonsLearned();
			l.setId(m);
			l.setModule(m);
			l.setDateUpdated("2026-11-28T09:00:00");
			all.add(l);
		}
		EngagementReport r = EngagementReport.build(all, Set.of(), NOW);
		assertTrue(r.isEmpty());
		assertEquals("Every module has activity.", EngagementReport.ALL_ACTIVE);
	}

	@Test
	@DisplayName("S9: a contributor is refused the page and cannot mark items reviewed")
	void deniesNonStaffAccess() {
		EngagementReport r = t.db.getEngagementReport(TestDatabase.STUDENT, NOW);
		assertEquals(EngagementReport.STAFF_ONLY, r.getError());
		assertTrue(r.getItems().isEmpty());
		assertEquals(EngagementReport.STAFF_ONLY,
				t.db.markReviewed(Kind.MODULE, 3, "ana", TestDatabase.STUDENT));
		assertTrue(t.db.getLessonsInModule(3, TestDatabase.STUDENT).isEmpty());
	}
}
