package guiCoachingPrompts;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import database.Database;
import entityClasses.CoachingPrompt;
import entityClasses.CoachingPrompt.LessonField;
import entityClasses.CoachingPrompt.Trigger;
import entityClasses.CoachingPromptList;

/*******
 * <p> Title: ModelCoachingPrompts Class. </p>
 *
 * <p> Description: The Model for the staff Coaching Prompts page (TP3 user stories S1-S6).  It
 * holds every decision the page makes, so the JUnit tests can check them without opening a
 * window: the View only collects what staff typed and the Controller only shows the results.
 * Every method takes the database and the acting user's role, and every change is refused for
 * anyone who is not staff (the Database checks that too).</p>
 *
 * <p> Copyright: Sean Anderson © 2026 </p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3 S1-S6
 */
public class ModelCoachingPrompts {

	/** S4: what Cancel on the delete confirmation returns. */
	public static final String DELETE_CANCELLED = "Delete cancelled. The prompt was not changed.";
	/** S6: what the list shows when there are no prompts. */
	public static final String NO_PROMPTS = "No prompts yet.";
	/** S5: what the preview says to anyone who is not staff. */
	public static final String STAFF_ONLY_PREVIEW = "Only staff can preview coaching prompts.";

	/** Not used: this class only has static methods. */
	private ModelCoachingPrompts() {}

	/*******
	 * <p> Method: String create(...) </p>
	 *
	 * <p> Description: S1.  Store a new prompt.  It starts enabled.</p>
	 *
	 * @param db is the database
	 * @param text is the advice
	 * @param field is the lesson field the prompt is about
	 * @param trigger is when it appears
	 * @param value is the trigger's setting
	 * @param actingUser is the staff member
	 * @param actingRole is the acting user's role
	 *
	 * @return "" on success, else the message to show
	 */
	public static String create(Database db, String text, LessonField field, Trigger trigger,
			String value, String actingUser, String actingRole) {
		if (!CoachingPrompt.isStaff(actingRole)) return db.createPrompt(null, actingUser, actingRole);
		String error = CoachingPrompt.validateText(text);
		if (error.isEmpty()) error = CoachingPrompt.validateRule(field, trigger, value);
		if (!error.isEmpty()) return error;
		CoachingPrompt p = new CoachingPrompt();
		p.setText(text);
		p.setRule(field, trigger, value);
		return db.createPrompt(p, actingUser, actingRole);
	}

	/*******
	 * <p> Method: String edit(...) </p>
	 *
	 * <p> Description: S2.  Replace a stored prompt's text and rule.  Its id and on/off state
	 * are kept.</p>
	 *
	 * @param db is the database
	 * @param id is the prompt being edited
	 * @param text is the new advice
	 * @param field is the new lesson field
	 * @param trigger is the new trigger
	 * @param value is the new setting
	 * @param actingUser is the staff member
	 * @param actingRole is the acting user's role
	 *
	 * @return "" on success, else the message to show
	 */
	public static String edit(Database db, int id, String text, LessonField field, Trigger trigger,
			String value, String actingUser, String actingRole) {
		if (!CoachingPrompt.isStaff(actingRole)) return db.updatePrompt(null, actingUser, actingRole);
		CoachingPrompt stored = db.getPrompt(id);
		if (stored == null) return "No prompt exists with id " + id + ".";
		String error = CoachingPrompt.validateText(text);
		if (error.isEmpty()) error = CoachingPrompt.validateRule(field, trigger, value);
		if (!error.isEmpty()) return error;
		CoachingPrompt changed = new CoachingPrompt();
		changed.setId(id);
		changed.setText(text);
		changed.setRule(field, trigger, value);
		changed.setEnabled(stored.isEnabled());
		return db.updatePrompt(changed, actingUser, actingRole);
	}

	/*******
	 * <p> Method: String toggle(Database db, int id, String actingUser, String actingRole) </p>
	 *
	 * <p> Description: S3.  Turn an enabled prompt off, or a disabled one on.</p>
	 *
	 * @param db is the database
	 * @param id is the prompt
	 * @param actingUser is the staff member
	 * @param actingRole is the acting user's role
	 *
	 * @return "" on success, else the message to show
	 */
	public static String toggle(Database db, int id, String actingUser, String actingRole) {
		CoachingPrompt stored = CoachingPrompt.isStaff(actingRole) ? db.getPrompt(id) : null;
		boolean turnOn = stored != null && !stored.isEnabled();
		return db.setPromptEnabled(id, turnOn, actingUser, actingRole);
	}

	/*******
	 * <p> Method: String delete(Database db, int id, boolean confirmed, String actingUser, String actingRole) </p>
	 *
	 * <p> Description: S4.  Delete a prompt once staff have confirmed.  Without the
	 * confirmation nothing changes.</p>
	 *
	 * @param db is the database
	 * @param id is the prompt
	 * @param confirmed is true if staff pressed OK on the confirmation
	 * @param actingUser is the staff member
	 * @param actingRole is the acting user's role
	 *
	 * @return "" on success, DELETE_CANCELLED, or another message to show
	 */
	public static String delete(Database db, int id, boolean confirmed, String actingUser,
			String actingRole) {
		if (!confirmed) return DELETE_CANCELLED;
		return db.deletePrompt(id, actingUser, actingRole);
	}

	/*******
	 * <p> Method: List&lt;String&gt; preview(...) </p>
	 *
	 * <p> Description: S5.  What a student would see for a sample draft.  It uses the same
	 * method as the student form (CoachingPromptList.tipTexts) and saves nothing.</p>
	 *
	 * @param db is the database
	 * @param title is the sample title
	 * @param description is the sample description
	 * @param category is the sample category
	 * @param module is the sample module
	 * @param actingRole is the acting user's role
	 *
	 * @return the lines to show
	 */
	public static List<String> preview(Database db, String title, String description,
			String category, String module, String actingRole) {
		if (!CoachingPrompt.isStaff(actingRole)) {
			List<String> refused = new ArrayList<>();
			refused.add(STAFF_ONLY_PREVIEW);
			return refused;
		}
		Map<LessonField, String> draft =
				CoachingPromptList.draft(title, description, category, module, null);
		return db.getAllPrompts().tipTexts(draft);
	}

	/*******
	 * <p> Method: List&lt;String&gt; notices(CoachingPromptList list) </p>
	 *
	 * <p> Description: S6.  The lines shown above the prompt list: NO_PROMPTS when it is empty,
	 * and how many stored prompts were skipped because they were damaged.</p>
	 *
	 * @param list is what getAllPrompts returned
	 *
	 * @return the notices, possibly none
	 */
	public static List<String> notices(CoachingPromptList list) {
		List<String> lines = new ArrayList<>();
		if (list.isEmpty()) lines.add(NO_PROMPTS);
		int skipped = list.getSkippedCount();
		if (skipped == 1) lines.add("1 prompt could not be read.");
		if (skipped > 1) lines.add(skipped + " prompts could not be read.");
		return lines;
	}

	/*******
	 * <p> Method: String describe(CoachingPrompt p) </p>
	 *
	 * <p> Description: S6.  One line of the prompt list: the text, the rule and whether it
	 * is on.</p>
	 *
	 * @param p is a prompt
	 *
	 * @return the line
	 */
	public static String describe(CoachingPrompt p) {
		String state = "Disabled";
		if (p.isEnabled()) state = "Enabled";
		String rule = p.getField() + " " + p.getTrigger();
		if (!p.getTriggerValue().isEmpty()) rule += " " + p.getTriggerValue();
		return "#" + p.getId() + "  [" + state + "]  " + rule + "  -  " + p.getText();
	}
}
