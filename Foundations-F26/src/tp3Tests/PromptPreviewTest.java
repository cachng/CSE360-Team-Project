package tp3Tests;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import entityClasses.CoachingPrompt.LessonField;
import entityClasses.CoachingPrompt.Trigger;
import entityClasses.CoachingPromptList;
import guiCoachingPrompts.ModelCoachingPrompts;

/*******
 * <p> Title: PromptPreviewTest Class. </p>
 *
 * <p> Description: TP3 user story US-S5, "Preview prompts on a sample draft".</p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3
 */
class PromptPreviewTest {

	/** Default constructor, used by JUnit to create a new instance for each test. */
	PromptPreviewTest() {
	}

	/** The test database for the current test. */
	private TestDatabase t;
	/** Id of the stored exam-category prompt. */
	private int examId;

	/**
	 * Opens a fresh test database and stores three prompts before every test.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@BeforeEach
	void setUp() throws SQLException {
		t = new TestDatabase("preview");
		t.prompt("Add a title", LessonField.TITLE, Trigger.EMPTY, "");
		t.prompt("Say what you would do differently", LessonField.DESCRIPTION,
				Trigger.SHORTER_THAN, "20");
		examId = t.prompt("Name the exam question", LessonField.CATEGORY, Trigger.CATEGORY_IS, "EXAM");
	}

	/**
	 * Deletes the test database after every test.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@AfterEach
	void tearDown() throws SQLException { t.close(); }

	/**
	 * Previews a sample draft through the Model, as the Coaching Prompts page does.
	 *
	 * @param title is the sample title
	 * @param description is the sample description
	 * @param category is the sample category
	 * @param role is the acting user's role
	 * @return the prompt texts the draft would show
	 */
	private List<String> preview(String title, String description, String category, String role) {
		return ModelCoachingPrompts.preview(t.db, title, description, category, "3", role);
	}

	/** S5: a sample draft shows exactly the prompts it triggers, and no others. */
	@Test
	@DisplayName("S5: a sample draft shows exactly the prompts it triggers, and no others")
	void showsOnlyTriggeredPrompts() {
		assertEquals(List.of("Add a title", "Say what you would do differently"),
				preview("", "Too short", "HOMEWORK", TestDatabase.STAFF));
		assertEquals(List.of("Name the exam question"),
				preview("Midterm", TestDatabase.DESCRIPTION, "exam", TestDatabase.STAFF));
	}

	/** S5: disabled prompts are not shown in the preview. */
	@Test
	@DisplayName("S5: disabled prompts are not shown in preview")
	void hidesDisabled() {
		t.db.setPromptEnabled(examId, false, "staff1", TestDatabase.STAFF);
		assertEquals(List.of(CoachingPromptList.NO_TIPS),
				preview("Midterm", TestDatabase.DESCRIPTION, "EXAM", TestDatabase.STAFF));
	}

	/**
	 * S5: previewing saves no prompts and no lessons.
	 *
	 * @throws SQLException if the test database cannot be opened or changed
	 */
	@Test
	@DisplayName("S5: previewing saves nothing")
	void savesNothing() throws SQLException {
		int prompts = t.count("coachingPromptsDB");
		int lessons = t.count("lessonsDB");
		preview("", "Too short", "EXAM", TestDatabase.STAFF);
		assertEquals(prompts, t.count("coachingPromptsDB"));
		assertEquals(lessons, t.count("lessonsDB"));
	}

	/** S5: for the same text, the preview shows what a Contributor would see (S7). */
	@Test
	@DisplayName("S5: for the same text, preview shows what a contributor would see (S7)")
	void matchesContributorView() {
		String[][] drafts = { { "", "Too short", "EXAM" }, { "Midterm", TestDatabase.DESCRIPTION, "GENERAL" },
				{ "  ", "", "" } };
		for (String[] d : drafts) {
			List<String> contributorSees = t.db.getAllPrompts()
					.tipTexts(CoachingPromptList.draft(d[0], d[1], d[2], "3", null));
			assertEquals(contributorSees, preview(d[0], d[1], d[2], TestDatabase.STAFF));
		}
	}

	/** S5: a Contributor cannot use the staff preview. */
	@Test
	@DisplayName("S5: a contributor cannot use the staff preview")
	void deniesNonStaffPreview() {
		assertEquals(List.of(ModelCoachingPrompts.STAFF_ONLY_PREVIEW),
				preview("", "", "", TestDatabase.STUDENT));
	}
}
