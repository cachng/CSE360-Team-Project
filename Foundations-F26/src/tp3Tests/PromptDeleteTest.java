package tp3Tests;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import entityClasses.CoachingPrompt.LessonField;
import entityClasses.CoachingPrompt.Trigger;
import entityClasses.CoachingPromptList;
import guiCoachingPrompts.ModelCoachingPrompts;

/*******
 * <p> Title: PromptDeleteTest Class. </p>
 *
 * <p> Description: TP3 user story US-S4, "Delete a prompt".</p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3
 */
class PromptDeleteTest {

	/** Default constructor, used by JUnit to create a new instance for each test. */
	PromptDeleteTest() {
	}

	/** The test database for the current test. */
	private TestDatabase t;
	/** Id of the stored prompt the tests delete. */
	private int id;

	/**
	 * Opens a fresh test database and stores one prompt before every test.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@BeforeEach
	void setUp() throws SQLException {
		t = new TestDatabase("delete");
		id = t.prompt("Add a title", LessonField.TITLE, Trigger.EMPTY, "");
	}

	/**
	 * Deletes the test database after every test.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@AfterEach
	void tearDown() throws SQLException { t.close(); }

	/**
	 * S4: pressing Cancel on the confirmation leaves the prompt unchanged.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@Test
	@DisplayName("S4: Cancel on the confirmation leaves the prompt unchanged")
	void cancelKeepsPrompt() throws SQLException {
		assertEquals(ModelCoachingPrompts.DELETE_CANCELLED,
				ModelCoachingPrompts.delete(t.db, id, false, "staff1", TestDatabase.STAFF));
		assertEquals(1, t.count("coachingPromptsDB"));
		assertNotNull(t.db.getPrompt(id));
	}

	/** S4: after confirming, the prompt is gone from the staff list and never shown to students. */
	@Test
	@DisplayName("S4: after confirming, the prompt is gone from the list and never shown")
	void confirmRemovesEverywhere() {
		assertEquals("", ModelCoachingPrompts.delete(t.db, id, true, "staff1", TestDatabase.STAFF));
		assertNull(t.db.getAllPrompts().getById(id));
		assertEquals(java.util.List.of(CoachingPromptList.NO_TIPS), t.db.getAllPrompts()
				.tipTexts(CoachingPromptList.draft("", "", "", "", null)));
	}

	/**
	 * S4: deleting a prompt that is already gone reports it and changes nothing.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@Test
	@DisplayName("S4: deleting a prompt that is already gone reports it and changes nothing")
	void missingPromptReportsNotFound() throws SQLException {
		ModelCoachingPrompts.delete(t.db, id, true, "staff1", TestDatabase.STAFF);
		assertEquals("No prompt exists with id " + id + ".",
				ModelCoachingPrompts.delete(t.db, id, true, "staff1", TestDatabase.STAFF));
		assertEquals(0, t.count("coachingPromptsDB"));
	}

	/**
	 * S4: a Contributor cannot delete a prompt, and it remains.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@Test
	@DisplayName("S4: a contributor cannot delete a prompt, and it remains")
	void deniesNonStaffDelete() throws SQLException {
		assertEquals("Only staff can change coaching prompts.",
				ModelCoachingPrompts.delete(t.db, id, true, "student1", TestDatabase.STUDENT));
		assertEquals(1, t.count("coachingPromptsDB"));
	}
}
