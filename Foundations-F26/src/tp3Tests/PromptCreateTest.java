package tp3Tests;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import entityClasses.CoachingPrompt;
import entityClasses.CoachingPromptList;
import entityClasses.CoachingPrompt.LessonField;
import entityClasses.CoachingPrompt.Trigger;
import guiCoachingPrompts.ModelCoachingPrompts;

/*******
 * <p> Title: PromptCreateTest Class. </p>
 *
 * <p> Description: TP3 user story US-S1, "Author a prompt".  One test per acceptance
 * criterion.</p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3
 */
class PromptCreateTest {

	/** Default constructor, used by JUnit to create a new instance for each test. */
	PromptCreateTest() {
	}

	/** The test database for the current test. */
	private TestDatabase t;

	/**
	 * Opens a fresh in-memory test database before every test.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@BeforeEach
	void setUp() throws SQLException { t = new TestDatabase("create"); }

	/**
	 * Deletes the test database after every test.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@AfterEach
	void tearDown() throws SQLException { t.close(); }

	/**
	 * Creates a prompt through the Model, as the Coaching Prompts page does.
	 *
	 * @param text is the prompt text
	 * @param f is the lesson field
	 * @param tr is the trigger
	 * @param value is the trigger's setting
	 * @param role is the acting user's role
	 * @return "" on success, otherwise the error message
	 */
	private String create(String text, LessonField f, Trigger tr, String value, String role) {
		return ModelCoachingPrompts.create(t.db, text, f, tr, value, "staff1", role);
	}

	/**
	 * S1: empty text is refused with a message, and nothing is saved.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@Test
	@DisplayName("S1: empty text is rejected with a message and nothing is saved")
	void rejectsEmptyText() throws SQLException {
		assertEquals("Prompt text cannot be empty.",
				create("   ", LessonField.TITLE, Trigger.EMPTY, "", TestDatabase.STAFF));
		assertEquals(0, t.count("coachingPromptsDB"));
	}

	/**
	 * S1: text of exactly 200 characters is accepted and saved.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@Test
	@DisplayName("S1: text of exactly 200 characters is accepted")
	void acceptsExactly200Chars() throws SQLException {
		assertEquals("", create("x".repeat(CoachingPrompt.TEXT_MAX), LessonField.TITLE,
				Trigger.EMPTY, "", TestDatabase.STAFF));
		assertEquals(1, t.count("coachingPromptsDB"));
	}

	/**
	 * S1: text of 201 characters is refused, and nothing is saved.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@Test
	@DisplayName("S1: text of 201 characters is rejected and nothing is saved")
	void rejects201Chars() throws SQLException {
		assertEquals("Prompt text cannot be longer than 200 characters.",
				create("x".repeat(CoachingPrompt.TEXT_MAX + 1), LessonField.TITLE, Trigger.EMPTY, "",
						TestDatabase.STAFF));
		assertEquals(0, t.count("coachingPromptsDB"));
	}

	/**
	 * S1: a missing field, a missing trigger, a missing setting, or CATEGORY_IS on the wrong field is refused, and nothing is saved.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@Test
	@DisplayName("S1: an incomplete or impossible rule is rejected and nothing is saved")
	void rejectsIncompleteRuleCombo() throws SQLException {
		assertTrue(create("Add a title", null, Trigger.EMPTY, "", TestDatabase.STAFF)
				.startsWith("Choose the lesson field"));
		assertTrue(create("Add a title", LessonField.TITLE, null, "", TestDatabase.STAFF)
				.startsWith("Choose when the prompt appears"));
		assertEquals("SHORTER_THAN needs a whole number of characters.",
				create("Say more", LessonField.DESCRIPTION, Trigger.SHORTER_THAN, "",
						TestDatabase.STAFF));
		assertEquals("CATEGORY_IS can only be used on the CATEGORY field.",
				create("Exam tip", LessonField.TITLE, Trigger.CATEGORY_IS, "EXAM", TestDatabase.STAFF));
		assertEquals(0, t.count("coachingPromptsDB"));
	}

	/**
	 * S1: the same rule and text in any case or spacing is refused, and no second row is saved.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@Test
	@DisplayName("S1: the same rule and text (any case, any spacing) is refused, no second row")
	void rejectsDuplicateText() throws SQLException {
		assertEquals("", create("Say what you would do differently", LessonField.DESCRIPTION,
				Trigger.SHORTER_THAN, "20", TestDatabase.STAFF));
		assertEquals("A prompt with the same rule and text already exists.",
				create("  SAY WHAT YOU WOULD DO DIFFERENTLY ", LessonField.DESCRIPTION,
						Trigger.SHORTER_THAN, " 20 ", TestDatabase.STAFF));
		assertEquals(1, t.count("coachingPromptsDB"));
	}

	/** S1: a created prompt is enabled and appears in the staff list. */
	@Test
	@DisplayName("S1: a created prompt is enabled and appears in the staff list")
	void savesValidPromptEnabled() {
		assertEquals("", create("Add a title", LessonField.TITLE, Trigger.EMPTY, "",
				TestDatabase.STAFF));
		CoachingPromptList all = t.db.getAllPrompts();
		assertEquals(1, all.size());
		assertTrue(all.getAll().get(0).isEnabled());
		assertEquals("Add a title", all.getAll().get(0).getText());
	}

	/**
	 * S1: a Contributor cannot create a prompt, and nothing is saved.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@Test
	@DisplayName("S1: a contributor cannot create a prompt, and nothing is saved")
	void deniesNonStaffCreate() throws SQLException {
		assertEquals("Only staff can change coaching prompts.",
				create("Add a title", LessonField.TITLE, Trigger.EMPTY, "", TestDatabase.STUDENT));
		assertEquals(0, t.count("coachingPromptsDB"));
	}
}
