package tp3Tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import entityClasses.CoachingPrompt;
import entityClasses.CoachingPrompt.LessonField;
import entityClasses.CoachingPrompt.Trigger;
import entityClasses.CoachingPromptList;

/*******
 * <p> Title: CoachingTipsTest Class. </p>
 *
 * <p> Description: TP3 user story US-S7, "See coaching tips while writing".  The New Lesson
 * Learned form calls CoachingPromptList.tipTexts with the text of its boxes every time one of
 * them changes, so these tests type into a draft one step at a time the way a student does.
 * No database is needed.</p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3
 */
class CoachingTipsTest {

	private CoachingPromptList prompts;

	private static CoachingPrompt prompt(String text, LessonField f, Trigger t, String v) {
		CoachingPrompt p = new CoachingPrompt();
		p.setText(text);
		p.setRule(f, t, v);
		return p;
	}

	private List<String> tipsFor(String title, String description, String category) {
		return prompts.tipTexts(CoachingPromptList.draft(title, description, category, "3", null));
	}

	@BeforeEach
	void setUp() {
		prompts = new CoachingPromptList();
		prompts.add(prompt("Say what you would do differently", LessonField.DESCRIPTION,
				Trigger.SHORTER_THAN, "20"));
		prompts.add(prompt("Name the exam question", LessonField.CATEGORY, Trigger.CATEGORY_IS, "EXAM"));
	}

	@Test
	@DisplayName("S7: a prompt appears as soon as the draft meets its rule")
	void showsMatchingPrompt() {
		assertEquals(List.of("Name the exam question"),
				tipsFor("Midterm", TestDatabase.DESCRIPTION, "EXAM"));
	}

	@Test
	@DisplayName("S7: only enabled prompts ever appear")
	void onlyEnabledAppear() {
		prompts.getAll().get(1).setEnabled(false);
		assertEquals(List.of(CoachingPromptList.NO_TIPS),
				tipsFor("Midterm", TestDatabase.DESCRIPTION, "EXAM"));
	}

	@Test
	@DisplayName("S7: a prompt goes away once the text no longer meets its rule")
	void removesWhenNoLongerMatching() {
		String typed = "";
		assertTrue(tipsFor("Midterm", typed, "").contains("Say what you would do differently"));
		for (char c : "I started two days earlier".toCharArray()) typed += c;
		assertFalse(tipsFor("Midterm", typed, "").contains("Say what you would do differently"));
	}

	@Test
	@DisplayName("S7: with no matching prompt the panel shows a friendly message")
	void showsFriendlyEmptyState() {
		assertEquals(List.of("No tips right now - keep going!"),
				tipsFor("Midterm", TestDatabase.DESCRIPTION, "HOMEWORK"));
	}

	@Test
	@DisplayName("S7: a prompt about a box the form does not have (experience) is not shown")
	void hidesPromptsForMissingBoxes() {
		prompts.add(prompt("Log your hours", LessonField.EXPERIENCE, Trigger.EMPTY, ""));
		assertEquals(List.of(CoachingPromptList.NO_TIPS),
				tipsFor("Midterm", TestDatabase.DESCRIPTION, "HOMEWORK"));
	}
}
