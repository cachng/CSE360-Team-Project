package tp3Tests;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
 * <p> Title: PromptListTest Class. </p>
 *
 * <p> Description: TP3 user story US-S6, "Review all prompts in one list".</p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3
 */
class PromptListTest {

	/** Default constructor, used by JUnit to create a new instance for each test. */
	PromptListTest() {
	}

	/** The test database for the current test. */
	private TestDatabase t;

	/**
	 * Opens a fresh in-memory test database before every test.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@BeforeEach
	void setUp() throws SQLException { t = new TestDatabase("list"); }

	/**
	 * Deletes the test database after every test.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@AfterEach
	void tearDown() throws SQLException { t.close(); }

	/** S6: with 0, 1, and 5 stored prompts, each prompt is listed exactly once. */
	@Test
	@DisplayName("S6: with 0, 1 and 5 stored prompts, each is listed exactly once")
	void listsEveryPromptOnce() {
		checkListedOnce(0);
		t.prompt("Prompt number 1", LessonField.TITLE, Trigger.SHORTER_THAN, "1");
		checkListedOnce(1);
		for (int i = 2; i <= 5; i++) {
			t.prompt("Prompt number " + i, LessonField.TITLE, Trigger.SHORTER_THAN, String.valueOf(i));
		}
		checkListedOnce(5);
	}

	/**
	 * Checks that the staff list has the expected number of prompts and no prompt twice.
	 *
	 * @param expected is the number of prompts that should be listed
	 */
	private void checkListedOnce(int expected) {
		CoachingPromptList all = t.db.getAllPrompts();
		assertEquals(expected, all.size());
		List<Integer> ids = new ArrayList<>();
		for (CoachingPrompt p : all.getAll()) {
			assertFalse(ids.contains(p.getId()), "prompt " + p.getId() + " is listed twice");
			ids.add(p.getId());
		}
	}

	/** S6: each row shows the prompt text, its rule, and Enabled or Disabled. */
	@Test
	@DisplayName("S6: each row shows the text, the rule and Enabled/Disabled")
	void showsRowFields() {
		int id = t.prompt("Say more", LessonField.DESCRIPTION, Trigger.SHORTER_THAN, "20");
		String line = ModelCoachingPrompts.describe(t.db.getPrompt(id));
		assertTrue(line.contains("Say more"));
		assertTrue(line.contains("DESCRIPTION SHORTER_THAN 20"));
		assertTrue(line.contains("[Enabled]"));
	}

	/**
	 * S6: a damaged stored prompt is skipped, the list still loads, and staff are told.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@Test
	@DisplayName("S6: a damaged stored prompt is skipped, the list still loads, staff are told")
	void skipsDamagedRow() throws SQLException {
		t.prompt("Good one", LessonField.TITLE, Trigger.EMPTY, "");
		int bad = t.prompt("Bad one", LessonField.DESCRIPTION, Trigger.SHORTER_THAN, "20");
		t.set("coachingPromptsDB", "promptTrigger", "NOT_A_TRIGGER", bad);
		CoachingPromptList all = t.db.getAllPrompts();
		assertEquals(1, all.size());
		assertEquals(List.of("1 prompt could not be read."), ModelCoachingPrompts.notices(all));
	}

	/** S6: with no prompts, the list says "No prompts yet." */
	@Test
	@DisplayName("S6: with no prompts the list says \"No prompts yet.\"")
	void showsEmptyMessage() {
		assertEquals(List.of(ModelCoachingPrompts.NO_PROMPTS),
				ModelCoachingPrompts.notices(t.db.getAllPrompts()));
	}

	/** S6: a Contributor is refused by every prompt change on the page. */
	@Test
	@DisplayName("S6: a contributor is refused by every prompt change on the page")
	void deniesNonStaffList() {
		int id = t.prompt("Add a title", LessonField.TITLE, Trigger.EMPTY, "");
		String refused = "Only staff can change coaching prompts.";
		assertEquals(refused, ModelCoachingPrompts.create(t.db, "x", LessonField.TITLE, Trigger.EMPTY,
				"", "s", TestDatabase.STUDENT));
		assertEquals(refused, ModelCoachingPrompts.edit(t.db, id, "x", LessonField.TITLE,
				Trigger.EMPTY, "", "s", TestDatabase.STUDENT));
		assertEquals(refused, ModelCoachingPrompts.toggle(t.db, id, "s", TestDatabase.STUDENT));
		assertEquals(refused, ModelCoachingPrompts.delete(t.db, id, true, "s", TestDatabase.STUDENT));
	}
}
