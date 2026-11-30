package curatorTests;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import curatorAI.GroqCuratorAI;
import curatorAI.RefinementSuggestion;
import database.Database;
import entityClasses.EffortStatistics;
import entityClasses.LessonsLearned;
import entityClasses.User;

/*******
 * <p> Title: CuratorTests Class. </p>
 *
 * <p> Description: Automated tests for the TP4 Curator epics.  Each test prints PASS or FAIL
 * followed by what it checks, and a total at the end.  The tests use a separate in-memory H2
 * database, so they never change the real ~/FoundationDatabase file and can be run again at
 * any time.</p>
 *
 * <ul>
 *   <li> AI-built search terms help users find lessons whose words do not match. </li>
 *   <li> AI-assisted editing and refining of lesson details. </li>
 *   <li> Merging time and effort data from two or more lessons into statistics. </li>
 *   <li> Making the merged statistics visible or not to the Contributor. </li>
 *   <li> Locking entire lessons or specific fields against the Contributor. </li>
 * </ul>
 *
 * <p> Copyright: Cardin Nguyen © 2026 </p>
 *
 * @author Cardin Nguyen
 *
 * @version 1.00	2026-11-28 Initial version for the TP4 Curator epics
 */
public class CuratorTests {

	/** Default constructor. */
	public CuratorTests() {}

	/** The test database, kept in memory so the real database is never touched. */
	private static Database db;

	/** The Groq AI tool under test.  The AI tests need the internet and use a little of the
	 * free-tier quota; when Groq cannot be reached they FAIL and print the reason. */
	private static GroqCuratorAI ai = new GroqCuratorAI();

	/** Number of passed tests. */
	private static int passed = 0;

	/** Number of failed tests. */
	private static int failed = 0;

	/** Contributor who owns the test lessons. */
	private static final String CONTRIBUTOR = "alice";

	/** A second Contributor. */
	private static final String OTHER = "bob";

	/** The Curator. */
	private static final String CURATOR = "carol";

	/**
	 * Runs every test and prints the results.
	 *
	 * @param args not used
	 *
	 * @throws Exception if the test database cannot be opened
	 */
	public static void main(String[] args) throws Exception {
		db = new Database("jdbc:h2:mem:curatortests;DB_CLOSE_DELAY=-1");
		db.connectToDatabase();
		registerUsers();

		System.out.println("---- Search terms (AI) ----");
		testGroqSuggestsSearchTerms();
		testCleanTermsRules();
		testSavedSearchTermsFindLesson();
		testSearchTermsValidation();
		testContributorCannotSetSearchTerms();

		System.out.println("---- Edit and refine (AI) ----");
		testGroqRefinesText();
		testGroqGivesAdvice();
		testAIErrorsAreClear();
		testCuratorCanSaveRefinementOnLockedLesson();

		System.out.println("---- Merge time and effort ----");
		testMergeStatistics();
		testMergeNeedsTwoLessonsWithExperience();
		testMergeStoredOnEveryLesson();

		System.out.println("---- Statistics visibility ----");
		testStatisticsHiddenByDefault();
		testStatisticsVisibilityToggle();
		testContributorCannotToggleVisibility();

		System.out.println("---- Locking ----");
		testFieldLockBlocksContributorEdit();
		testFieldLockBlocksDelete();
		testEntireLockBlocksEverything();
		testUnlock();
		testContributorCannotChangeLocks();

		System.out.println("---- Curator role ----");
		testCuratorRoleLogin();

		System.out.println();
		System.out.println("Passed: " + passed + "   Failed: " + failed);
		db.closeConnection();
		if (failed > 0) {
			System.exit(1);
		}
	}

	// ----- Setup helpers -----

	/**
	 * Creates a Contributor, a second Contributor, and a Curator.
	 *
	 * @throws Exception if a user cannot be stored
	 */
	private static void registerUsers() throws Exception {
		db.register(new User(CONTRIBUTOR, "Pass1!word", "", "", "", "", "a@x.com", false, true, false));
		db.register(new User(OTHER, "Pass1!word", "", "", "", "", "b@x.com", false, true, false));
		User curator = new User(CURATOR, "Pass1!word", "", "", "", "", "c@x.com", false, false, false);
		curator.setCuratorRole(true);
		db.register(curator);
	}

	/**
	 * Creates and stores a lesson for the Contributor, optionally with experience.
	 *
	 * @param title		the lesson title
	 * @param description	the lesson description
	 * @param hours		hours spent; 0 means no experience information
	 * @param effort		the effort notes, used when hours is greater than 0
	 *
	 * @return the stored lesson, read back from the database
	 */
	private static LessonsLearned newLesson(String title, String description, double hours,
			String effort) {
		LessonsLearned l = new LessonsLearned();
		l.setTitle(title);
		l.setDescription(description);
		l.setAuthor(CONTRIBUTOR);
		l.setCategory(LessonsLearned.Category.PROJECTS);
		l.setModule(3);
		String error = db.createLesson(l);
		if (!error.isEmpty()) {
			throw new IllegalStateException(error);
		}
		if (hours > 0) {
			error = db.addExperience(l.getId(), CONTRIBUTOR, LessonsLearned.ROLE_CONTRIBUTOR,
					"Worked on it", "Pair programming", hours, effort);
			if (!error.isEmpty()) {
				throw new IllegalStateException(error);
			}
		}
		return db.getLesson(l.getId());
	}

	/**
	 * Records and prints one test result.
	 *
	 * @param ok		true if the test passed
	 * @param name	what the test checks
	 */
	private static void check(boolean ok, String name) {
		if (ok) { passed++; System.out.println("PASS  " + name); }
		else { failed++; System.out.println("FAIL  " + name); }
	}

	// ----- Search terms -----

	/** Test: Groq suggests 5-25 new, lower-case, unique search terms that are not already in the lesson. */
	private static void testGroqSuggestsSearchTerms() {
		LessonsLearned l = newLesson("Fixing bugs before the deadline",
				"We found many bugs late, so testing earlier would have saved the team time.", 0, "");
		List<String> terms;
		try {
			terms = ai.suggestSearchTerms(l);
		} catch (IllegalStateException e) {
			check(false, "Groq suggests search terms (Groq unavailable: " + e.getMessage() + ")");
			return;
		}
		String text = " " + (l.getTitle() + " " + l.getDescription()).toLowerCase()
				.replaceAll("[^a-z0-9]+", " ") + " ";
		boolean clean = terms.size() >= 5 && terms.size() <= GroqCuratorAI.MAX_SUGGESTIONS
				&& terms.size() == new HashSet<>(terms).size();
		for (String t : terms) {
			if (!t.equals(t.toLowerCase()) || t.length() > LessonsLearned.SEARCH_TERM_MAX_LENGTH
					|| text.contains(" " + t.replaceAll("[^a-z0-9]+", " ").trim() + " ")) {
				clean = false;
			}
		}
		check(clean, "Groq suggests 5-25 new, lower-case, unique terms not in the lesson " + terms);
	}

	/** Test: AI terms are cleaned: lower case, no duplicates, nothing already in the lesson or already saved, nothing too long. */
	private static void testCleanTermsRules() {
		LessonsLearned l = newLesson("Git merge conflict", "A merge conflict in git cost us a day "
				+ "because two people edited the same file.", 0, "");
		db.updateSearchTerms(l.getId(), "rebase", CURATOR, LessonsLearned.ROLE_CURATOR);
		LessonsLearned stored = db.getLesson(l.getId());
		List<String> cleaned = GroqCuratorAI.cleanTerms(Arrays.asList("Git", "Version  Control",
				"version control", "MERGE CONFLICT", "x".repeat(LessonsLearned.SEARCH_TERM_MAX_LENGTH + 1),
				"GitHub", "rebase", "", null), stored);
		check(cleaned.equals(Arrays.asList("version control", "github")),
				"AI terms are cleaned: lower case, no duplicates, nothing in the lesson or already saved "
				+ cleaned);
	}

	/** Test: Saved search terms let a search find a lesson whose text does not contain the searched word. */
	private static void testSavedSearchTermsFindLesson() {
		LessonsLearned l = newLesson("Start early on the project",
				"Starting the project early gave the team room to recover from problems.", 0, "");
		boolean before = l.matchesSearch("procrastination");
		String error = db.updateSearchTerms(l.getId(), "Procrastination, time management, procrastination",
				CURATOR, LessonsLearned.ROLE_CURATOR);
		LessonsLearned stored = db.getLesson(l.getId());
		check(error.isEmpty() && !before && stored.matchesSearch("procrastination")
				&& stored.matchesSearch("Time Management")
				&& stored.getSearchTerms().equals("procrastination,time management"),
				"Saved search terms find a lesson whose text does not contain the word");
	}

	/** Test: A search term that is too long is rejected and nothing is saved. */
	private static void testSearchTermsValidation() {
		LessonsLearned l = newLesson("Validation lesson", "This lesson is only used to test validation.", 0, "");
		String longTerm = "x".repeat(LessonsLearned.SEARCH_TERM_MAX_LENGTH + 1);
		String error = db.updateSearchTerms(l.getId(), "ok, " + longTerm, CURATOR, LessonsLearned.ROLE_CURATOR);
		check(!error.isEmpty() && db.getLesson(l.getId()).getSearchTerms().isEmpty(),
				"A search term that is too long is rejected and nothing is saved");
	}

	/** Test: A Contributor cannot set search terms. */
	private static void testContributorCannotSetSearchTerms() {
		LessonsLearned l = newLesson("Contributor search terms", "The contributor should not be able to set these.", 0, "");
		String error = db.updateSearchTerms(l.getId(), "anything", CONTRIBUTOR, LessonsLearned.ROLE_CONTRIBUTOR);
		check(!error.isEmpty(), "A Contributor cannot set search terms");
	}

	// ----- Refine -----

	/**
	 * Asks Groq to refine a lesson, or records a failure if Groq is unavailable.
	 *
	 * @param l			the lesson to refine
	 * @param testName	the test's name, used in the failure message
	 *
	 * @return Groq's suggestion, or null if Groq could not answer
	 */
	private static RefinementSuggestion refineOrFail(LessonsLearned l, String testName) {
		try {
			return ai.refineLesson(l);
		} catch (IllegalStateException e) {
			check(false, testName + " (Groq unavailable: " + e.getMessage() + ")");
			return null;
		}
	}

	/** Test: Groq fixes spelling, abbreviations, capitals, and punctuation, and lists the changes it made. */
	private static void testGroqRefinesText() {
		String name = "Groq fixes spelling, abbreviations, capitals, and punctuation, and lists its changes";
		LessonsLearned l = newLesson("start   testing early.",
				"i didnt test untill the end b/c teh deadline was close.  we found alot of bugs!!!",
				0, "");
		RefinementSuggestion s = refineOrFail(l, name);
		if (s == null) {
			return;
		}
		String d = s.getDescription();
		check(LessonsLearned.validateTitle(s.getTitle()).isEmpty()
				&& LessonsLearned.validateDescription(d).isEmpty()
				&& !s.getTitle().endsWith(".") && Character.isUpperCase(s.getTitle().charAt(0))
				&& !d.contains("b/c") && !d.contains("teh") && !d.contains("untill") && !d.contains("alot")
				&& !d.contains("!!") && Character.isUpperCase(d.charAt(0)) && s.hasChanges(),
				name + ": " + s.getTitle() + " / " + d);
	}

	/** Test: Groq gives the Curator advice on what only the author can add. */
	private static void testGroqGivesAdvice() {
		String name = "Groq gives the Curator advice on what only the author can add";
		LessonsLearned l = newLesson("Tests", "We wrote the tests at the very end of the project.", 0, "");
		RefinementSuggestion s = refineOrFail(l, name);
		if (s == null) {
			return;
		}
		check(!s.getAdvice().isEmpty(), name + ": " + s.getAdvice());
	}

	/** Test: A missing or invalid API key gives the Curator a clear message instead of a crash. */
	private static void testAIErrorsAreClear() {
		LessonsLearned l = newLesson("Error messages", "Used to check the messages shown when the AI fails.", 0, "");
		String noKey = "";
		String badKey = "";
		try { new GroqCuratorAI("").suggestSearchTerms(l); } catch (IllegalStateException e) { noKey = e.getMessage(); }
		try { new GroqCuratorAI("gsk_not_a_real_key").refineLesson(l); } catch (IllegalStateException e) { badKey = e.getMessage(); }
		check(noKey.contains("No Groq API key") && badKey.contains("rejected the API key"),
				"A missing or invalid key gives the Curator a clear message");
	}

	/** Test: The Curator can save a refinement on a locked lesson, and the lock stays in place. */
	private static void testCuratorCanSaveRefinementOnLockedLesson() {
		String name = "The Curator can save a refinement on a locked lesson, and the lock stays";
		LessonsLearned l = newLesson("locked refine", "the curator should still be able to refine this lesson.", 0, "");
		db.setLessonLocks(l.getId(), true, "", CURATOR, LessonsLearned.ROLE_CURATOR);
		LessonsLearned stored = db.getLesson(l.getId());
		RefinementSuggestion s = refineOrFail(stored, name);
		if (s == null) {
			return;
		}
		stored.setTitle(s.getTitle());
		stored.setDescription(s.getDescription());
		String error = db.updateLesson(stored, CURATOR, LessonsLearned.ROLE_CURATOR);
		LessonsLearned after = db.getLesson(l.getId());
		check(error.isEmpty() && after.getTitle().equals(s.getTitle()) && after.isLessonLocked(), name);
	}

	// ----- Merge -----

	/** Test: Merging 2, 4, and 9 hours gives the expected count, mean, median, range, and standard deviation. */
	private static void testMergeStatistics() {
		LessonsLearned a = newLesson("Merge A", "First attempt at the same kind of lesson.", 2, "Ana 2h");
		LessonsLearned b = newLesson("Merge B", "Second attempt at the same kind of lesson.", 4, "Ben 4h");
		LessonsLearned c = newLesson("Merge C", "Third attempt at the same kind of lesson.", 9, "Cy 9h");
		EffortStatistics s = EffortStatistics.merge(Arrays.asList(a, b, c));
		check(s.getCount() == 3 && s.getMeanHours() == 5.0 && s.getMedianHours() == 4.0
				&& s.getMinHours() == 2.0 && s.getMaxHours() == 9.0 && s.getStdDevHours() == 3.61
				&& s.getEffortSummary().contains("Ben 4h"),
				"Merging 2, 4, and 9 hours gives n=3, mean 5, median 4, range 2-9, sd 3.61");
	}

	/** Test: Merging needs two different lessons that both have time and effort information. */
	private static void testMergeNeedsTwoLessonsWithExperience() {
		LessonsLearned a = newLesson("Merge one", "Only one lesson should not be enough to merge.", 3, "x");
		LessonsLearned none = newLesson("No experience", "This lesson has no time and effort data.", 0, "");
		String one = db.mergeEffortStatistics(Arrays.asList(a.getId()), true, CURATOR, LessonsLearned.ROLE_CURATOR);
		String missing = db.mergeEffortStatistics(Arrays.asList(a.getId(), none.getId()), true, CURATOR,
				LessonsLearned.ROLE_CURATOR);
		String dup = db.mergeEffortStatistics(Arrays.asList(a.getId(), a.getId()), true, CURATOR,
				LessonsLearned.ROLE_CURATOR);
		check(!one.isEmpty() && !missing.isEmpty() && !dup.isEmpty() && !db.getLesson(a.getId()).hasEffortStatistics(),
				"Merging needs two different lessons that both have experience information");
	}

	/** Test: Merged statistics are saved on every merged lesson and reload correctly. */
	private static void testMergeStoredOnEveryLesson() {
		LessonsLearned a = newLesson("Stored A", "Statistics should be stored on this lesson.", 1, "one");
		LessonsLearned b = newLesson("Stored B", "Statistics should be stored on this lesson too.", 3, "three");
		String error = db.mergeEffortStatistics(Arrays.asList(a.getId(), b.getId()), false, CURATOR,
				LessonsLearned.ROLE_CURATOR);
		LessonsLearned sa = db.getLesson(a.getId());
		LessonsLearned sb = db.getLesson(b.getId());
		check(error.isEmpty() && sa.hasEffortStatistics() && sb.hasEffortStatistics()
				&& sa.getEffortStatistics().getMeanHours() == 2.0
				&& sb.getEffortStatistics().getSourceIds().equals(a.getId() + "," + b.getId()),
				"Merged statistics are saved on every merged lesson and reload correctly");
	}

	// ----- Visibility -----

	/**
	 * Creates two lessons with experience and merges their statistics.
	 *
	 * @param visible	whether the merged statistics are visible to the Contributor
	 *
	 * @return the two lessons, read back from the database
	 */
	private static LessonsLearned[] mergedPair(boolean visible) {
		LessonsLearned a = newLesson("Visible A", "Lesson used for the visibility tests.", 2, "a");
		LessonsLearned b = newLesson("Visible B", "Lesson used for the visibility tests too.", 6, "b");
		db.mergeEffortStatistics(Arrays.asList(a.getId(), b.getId()), visible, CURATOR, LessonsLearned.ROLE_CURATOR);
		return new LessonsLearned[] { db.getLesson(a.getId()), db.getLesson(b.getId()) };
	}

	/** Test: Statistics merged as hidden are not visible to the Contributor. */
	private static void testStatisticsHiddenByDefault() {
		LessonsLearned fresh = newLesson("Never merged", "A lesson that has never been merged.", 2, "x");
		LessonsLearned[] hidden = mergedPair(false);
		check(!fresh.canContributorSeeStatistics() && hidden[0].hasEffortStatistics()
				&& !hidden[0].canContributorSeeStatistics(),
				"Statistics merged as hidden are not visible to the Contributor");
	}

	/** Test: The Curator can show and hide statistics; a lesson without statistics is refused. */
	private static void testStatisticsVisibilityToggle() {
		LessonsLearned[] pair = mergedPair(false);
		int id = pair[0].getId();
		String show = db.setStatisticsVisible(id, true, CURATOR, LessonsLearned.ROLE_CURATOR);
		boolean shown = db.getLesson(id).canContributorSeeStatistics();
		String hide = db.setStatisticsVisible(id, false, CURATOR, LessonsLearned.ROLE_CURATOR);
		boolean hiddenAgain = !db.getLesson(id).canContributorSeeStatistics();
		LessonsLearned none = newLesson("No stats to show", "This lesson has no merged statistics.", 2, "x");
		String noStats = db.setStatisticsVisible(none.getId(), true, CURATOR, LessonsLearned.ROLE_CURATOR);
		check(show.isEmpty() && shown && hide.isEmpty() && hiddenAgain && !noStats.isEmpty(),
				"The Curator can show and hide statistics; a lesson without statistics is refused");
	}

	/** Test: A Contributor cannot make statistics visible. */
	private static void testContributorCannotToggleVisibility() {
		LessonsLearned[] pair = mergedPair(false);
		String error = db.setStatisticsVisible(pair[0].getId(), true, CONTRIBUTOR, LessonsLearned.ROLE_CONTRIBUTOR);
		check(!error.isEmpty() && !db.getLesson(pair[0].getId()).isStatisticsVisible(),
				"A Contributor cannot make statistics visible");
	}

	// ----- Locking -----

	/** Test: A locked field cannot be changed by the Contributor, while unlocked fields can. */
	private static void testFieldLockBlocksContributorEdit() {
		LessonsLearned l = newLesson("Field lock", "Only the title of this lesson will be locked.", 0, "");
		db.setLessonLocks(l.getId(), false, "title", CURATOR, LessonsLearned.ROLE_CURATOR);
		LessonsLearned edit = db.getLesson(l.getId());
		edit.setTitle("Changed title");
		String titleError = db.updateLesson(edit, CONTRIBUTOR, LessonsLearned.ROLE_CONTRIBUTOR);
		LessonsLearned edit2 = db.getLesson(l.getId());
		edit2.setDescription("The description is not locked, so this change is allowed.");
		String descError = db.updateLesson(edit2, CONTRIBUTOR, LessonsLearned.ROLE_CONTRIBUTOR);
		check(!titleError.isEmpty() && descError.isEmpty()
				&& db.getLesson(l.getId()).getTitle().equals("Field lock"),
				"A locked field cannot be changed by the Contributor; unlocked fields can");
	}

	/** Test: A Contributor cannot delete a lesson that has a locked field. */
	private static void testFieldLockBlocksDelete() {
		LessonsLearned l = newLesson("Delete lock", "A lesson with one locked field cannot be deleted.", 0, "");
		db.setLessonLocks(l.getId(), false, "module", CURATOR, LessonsLearned.ROLE_CURATOR);
		String error = db.deleteLesson(l.getId(), CONTRIBUTOR, LessonsLearned.ROLE_CONTRIBUTOR);
		check(!error.isEmpty() && db.getLesson(l.getId()) != null,
				"A Contributor cannot delete a lesson with a locked field");
	}

	/** Test: An entirely locked lesson cannot be edited, given experience, or deleted by the Contributor. */
	private static void testEntireLockBlocksEverything() {
		LessonsLearned l = newLesson("Entire lock", "This whole lesson will be locked by the curator.", 0, "");
		db.setLessonLocks(l.getId(), true, "", CURATOR, LessonsLearned.ROLE_CURATOR);
		LessonsLearned edit = db.getLesson(l.getId());
		edit.setDescription("Trying to change a lesson that is locked as a whole.");
		String editError = db.updateLesson(edit, CONTRIBUTOR, LessonsLearned.ROLE_CONTRIBUTOR);
		String expError = db.addExperience(l.getId(), CONTRIBUTOR, LessonsLearned.ROLE_CONTRIBUTOR,
				"w", "h", 1, "e");
		String delError = db.deleteLesson(l.getId(), CONTRIBUTOR, LessonsLearned.ROLE_CONTRIBUTOR);
		LessonsLearned stored = db.getLesson(l.getId());
		check(!editError.isEmpty() && !expError.isEmpty() && !delError.isEmpty() && stored != null
				&& stored.isFieldLocked("category") && !stored.hasExperience(),
				"An entirely locked lesson cannot be edited, given experience, or deleted");
	}

	/** Test: After the Curator unlocks a lesson, the Contributor can delete it. */
	private static void testUnlock() {
		LessonsLearned l = newLesson("Unlock me", "This lesson is locked and then unlocked again.", 0, "");
		db.setLessonLocks(l.getId(), true, "title,description", CURATOR, LessonsLearned.ROLE_CURATOR);
		db.setLessonLocks(l.getId(), false, "", CURATOR, LessonsLearned.ROLE_CURATOR);
		String error = db.deleteLesson(l.getId(), CONTRIBUTOR, LessonsLearned.ROLE_CONTRIBUTOR);
		check(error.isEmpty() && db.getLesson(l.getId()) == null,
				"After the Curator unlocks a lesson, the Contributor can delete it");
	}

	/** Test: A Contributor cannot change locks, and only lockable fields can be locked. */
	private static void testContributorCannotChangeLocks() {
		LessonsLearned l = newLesson("Lock owner", "Only a curator can change the locks of a lesson.", 0, "");
		db.setLessonLocks(l.getId(), false, "title", CURATOR, LessonsLearned.ROLE_CURATOR);
		String error = db.setLessonLocks(l.getId(), false, "", CONTRIBUTOR, LessonsLearned.ROLE_CONTRIBUTOR);
		String badField = db.setLessonLocks(l.getId(), false, "author", CURATOR, LessonsLearned.ROLE_CURATOR);
		check(!error.isEmpty() && !badField.isEmpty() && db.getLesson(l.getId()).isFieldLocked("title"),
				"A Contributor cannot change locks, and only lockable fields can be locked");
	}

	// ----- Role -----

	/** Test: A Curator account logs in as Curator; a Contributor account does not. */
	private static void testCuratorRoleLogin() {
		User curator = new User(CURATOR, "Pass1!word", "", "", "", "", "", false, false, false);
		curator.setCuratorRole(true);
		User contributor = new User(CONTRIBUTOR, "Pass1!word", "", "", "", "", "", false, true, false);
		db.getUserAccountDetails(CURATOR);
		check(db.loginCurator(curator) && !db.loginCurator(contributor) && db.getCurrentCuratorRole()
				&& db.getNumberOfRoles(curator) == 1,
				"A Curator account logs in as Curator; a Contributor does not");
	}
}
