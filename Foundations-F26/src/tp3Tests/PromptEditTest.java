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

	private TestDatabase t;
	private int titleId;
	private int describeId;

	@BeforeEach
	void setUp() throws SQLException {
		t = new TestDatabase("edit");
		titleId = t.prompt("Add a title", LessonField.TITLE, Trigger.EMPTY, "");
		describeId = t.prompt("Say more", LessonField.DESCRIPTION, Trigger.SHORTER_THAN, "20");
	}

	@AfterEach
	void tearDown() throws SQLException { t.close(); }

	private String edit(int id, String text, LessonField f, Trigger tr, String v, String role) {
		return ModelCoachingPrompts.edit(t.db, id, text, f, tr, v, "staff1", role);
	}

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

	@Test
	@DisplayName("S2: editing a prompt into a copy of ANOTHER prompt is refused")
	void refusesDuplicateOfOtherPrompt() {
		assertEquals("A prompt with the same rule and text already exists.",
				edit(titleId, "say more", LessonField.DESCRIPTION, Trigger.SHORTER_THAN, "20",
						TestDatabase.STAFF));
		assertEquals("Add a title", t.db.getPrompt(titleId).getText());
	}

	@Test
	@DisplayName("S2: saving a prompt with its own current text is allowed")
	void allowsOwnText() {
		assertEquals("", edit(titleId, "Add a title", LessonField.TITLE, Trigger.EMPTY, "",
				TestDatabase.STAFF));
	}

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

	@Test
	@DisplayName("S2: a contributor cannot edit a prompt, and it stays unchanged")
	void deniesNonStaffEdit() {
		assertEquals("Only staff can change coaching prompts.",
				edit(titleId, "Hacked", LessonField.TITLE, Trigger.EMPTY, "", TestDatabase.STUDENT));
		assertEquals("Add a title", t.db.getPrompt(titleId).getText());
	}
}
