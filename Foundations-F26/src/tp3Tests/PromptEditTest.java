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
import guiCoachingPrompts.ModelCoachingPrompts;

/*******
 * <p> Title: PromptEditTest Class. </p>
 *
 * <p> Description: TP3 user story US-S2, "Edit a prompt".</p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3
 */
class PromptEditTest {

	/** Default constructor, used by JUnit to create a new instance for each test. */
	PromptEditTest() {
	}

	/** The test database for the current test. */
	private TestDatabase t;
	/** Id of the stored "Add a title" prompt. */
	private int titleId;
	/** Id of the stored "Say more" prompt. */
	private int describeId;

	/**
	 * Opens a fresh test database and stores two prompts before every test.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@BeforeEach
	void setUp() throws SQLException {
		t = new TestDatabase("edit");
		titleId = t.prompt("Add a title", LessonField.TITLE, Trigger.EMPTY, "");
		describeId = t.prompt("Say more", LessonField.DESCRIPTION, Trigger.SHORTER_THAN, "20");
	}

	/**
	 * Deletes the test database after every test.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@AfterEach
	void tearDown() throws SQLException { t.close(); }

	/**
	 * Edits a prompt through the Model, as the Coaching Prompts page does.
	 *
	 * @param id is the prompt's id
	 * @param text is the new text
	 * @param f is the new lesson field
	 * @param tr is the new trigger
	 * @param v is the new trigger setting
	 * @param role is the acting user's role
	 * @return "" on success, otherwise the error message
	 */
	private String edit(int id, String text, LessonField f, Trigger tr, String v, String role) {
		return ModelCoachingPrompts.edit(t.db, id, text, f, tr, v, "staff1", role);
	}

	/** S2: opening a prompt for editing gives its stored text, rule, and on/off state. */
	@Test
	@DisplayName("S2: opening a prompt for editing gives its stored text, rule and state")
	void loadsExistingValues() {
		t.db.setPromptEnabled(describeId, false, "staff1", TestDatabase.STAFF);
		CoachingPrompt p = t.db.getPrompt(describeId);
		assertEquals("Say more", p.getText());
		assertEquals(LessonField.DESCRIPTION, p.getField());
		assertEquals(Trigger.SHORTER_THAN, p.getTrigger());
		assertEquals("20", p.getTriggerValue());
		assertFalse(p.isEnabled());
	}

	/** S2: the S1 rules apply when saving an edit, and a refused save changes nothing. */
	@Test
	@DisplayName("S2: the S1 rules apply on save, and a refused save changes nothing")
	void appliesCreateValidation() {
		assertEquals("Prompt text cannot be empty.",
				edit(titleId, "", LessonField.TITLE, Trigger.EMPTY, "", TestDatabase.STAFF));
		assertEquals("Prompt text cannot be longer than 200 characters.",
				edit(titleId, "x".repeat(201), LessonField.TITLE, Trigger.EMPTY, "", TestDatabase.STAFF));
		assertEquals("An EMPTY prompt takes no setting.",
				edit(titleId, "Add a title", LessonField.TITLE, Trigger.EMPTY, "5", TestDatabase.STAFF));
		assertEquals("Add a title", t.db.getPrompt(titleId).getText());
	}

	/** S2: editing a prompt into a copy of another prompt is refused. */
	@Test
	@DisplayName("S2: editing a prompt into a copy of ANOTHER prompt is refused")
	void refusesDuplicateOfOtherPrompt() {
		assertEquals("A prompt with the same rule and text already exists.",
				edit(titleId, "say more", LessonField.DESCRIPTION, Trigger.SHORTER_THAN, "20",
						TestDatabase.STAFF));
		assertEquals("Add a title", t.db.getPrompt(titleId).getText());
	}

	/** S2: saving a prompt with its own current text is allowed. */
	@Test
	@DisplayName("S2: saving a prompt with its own current text is allowed")
	void allowsOwnText() {
		assertEquals("", edit(titleId, "Add a title", LessonField.TITLE, Trigger.EMPTY, "",
				TestDatabase.STAFF));
	}

	/**
	 * S2: a save updates the same prompt: same id, same number of prompts, same on/off state.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@Test
	@DisplayName("S2: a save updates the same prompt: same id, same count, same on/off state")
	void updatesInPlace() throws SQLException {
		t.db.setPromptEnabled(titleId, false, "staff1", TestDatabase.STAFF);
		assertEquals("", edit(titleId, "Give the lesson a short title", LessonField.TITLE,
				Trigger.SHORTER_THAN, "5", TestDatabase.STAFF));
		assertEquals(2, t.count("coachingPromptsDB"));
		CoachingPrompt p = t.db.getPrompt(titleId);
		assertEquals("Give the lesson a short title", p.getText());
		assertEquals(Trigger.SHORTER_THAN, p.getTrigger());
		assertFalse(p.isEnabled(), "editing must not turn a disabled prompt back on");
	}

	/** S2: a Contributor cannot edit a prompt, and it stays unchanged. */
	@Test
	@DisplayName("S2: a contributor cannot edit a prompt, and it stays unchanged")
	void deniesNonStaffEdit() {
		assertEquals("Only staff can change coaching prompts.",
				edit(titleId, "Hacked", LessonField.TITLE, Trigger.EMPTY, "", TestDatabase.STUDENT));
		assertEquals("Add a title", t.db.getPrompt(titleId).getText());
	}
}
