package tp3Tests;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import entityClasses.CoachingPrompt;
import entityClasses.CoachingPrompt.LessonField;
import entityClasses.CoachingPrompt.Trigger;
import entityClasses.CoachingPromptList;
import guiCoachingPrompts.ModelCoachingPrompts;

/*******
 * <p> Title: PromptToggleTest Class. </p>
 *
 * <p> Description: TP3 user story US-S3, "Enable/disable a prompt".</p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3
 */
class PromptToggleTest {

	/** Default constructor, used by JUnit to create a new instance for each test. */
	PromptToggleTest() {
	}

	/** The test database for the current test. */
	private TestDatabase t;
	/** Id of the stored prompt the tests turn on and off. */
	private int id;

	/** A draft with an empty title, which the test prompt fires on. */
	private static final java.util.Map<LessonField, String> EMPTY_TITLE =
			CoachingPromptList.draft("", TestDatabase.DESCRIPTION, "HOMEWORK", "3", null);

	/**
	 * Opens a fresh test database and stores one prompt before every test.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@BeforeEach
	void setUp() throws SQLException {
		t = new TestDatabase("toggle");
		id = t.prompt("Add a title", LessonField.TITLE, Trigger.EMPTY, "");
	}

	/**
	 * Deletes the test database after every test.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@AfterEach
	void tearDown() throws SQLException { t.close(); }

	/** S3: a disabled prompt is never shown, even when the draft meets its rule. */
	@Test
	@DisplayName("S3: a disabled prompt is never shown, even when the draft meets its rule")
	void disabledHiddenFromContributors() {
		assertEquals("Add a title", t.db.getAllPrompts().tipTexts(EMPTY_TITLE).get(0),
				"setup: the draft must trigger the prompt while it is enabled");
		assertEquals("", ModelCoachingPrompts.toggle(t.db, id, "staff1", TestDatabase.STAFF));
		assertEquals(java.util.List.of(CoachingPromptList.NO_TIPS),
				t.db.getAllPrompts().tipTexts(EMPTY_TITLE));
	}

	/** S3: a disabled prompt is still in the staff list, marked Disabled. */
	@Test
	@DisplayName("S3: a disabled prompt is still in the staff list, marked Disabled")
	void disabledStillListedForStaff() {
		ModelCoachingPrompts.toggle(t.db, id, "staff1", TestDatabase.STAFF);
		CoachingPrompt p = t.db.getAllPrompts().getById(id);
		assertNotNull(p);
		assertTrue(ModelCoachingPrompts.describe(p).contains("[Disabled]"));
	}

	/** S3: enabling a prompt again brings it back with its text and rule unchanged. */
	@Test
	@DisplayName("S3: enabling it again brings it back with its text and rule unchanged")
	void reenableRestoresPrompt() {
		ModelCoachingPrompts.toggle(t.db, id, "staff1", TestDatabase.STAFF);
		ModelCoachingPrompts.toggle(t.db, id, "staff1", TestDatabase.STAFF);
		CoachingPrompt p = t.db.getPrompt(id);
		assertTrue(p.isEnabled());
		assertEquals("Add a title", p.getText());
		assertEquals(Trigger.EMPTY, p.getTrigger());
		assertEquals("Add a title", t.db.getAllPrompts().tipTexts(EMPTY_TITLE).get(0));
	}

	/** S3: a Contributor cannot turn a prompt off, and it stays on. */
	@Test
	@DisplayName("S3: a contributor cannot turn a prompt off, and it stays on")
	void deniesNonStaffToggle() {
		assertEquals("Only staff can change coaching prompts.",
				ModelCoachingPrompts.toggle(t.db, id, "student1", TestDatabase.STUDENT));
		assertTrue(t.db.getPrompt(id).isEnabled());
	}
}
