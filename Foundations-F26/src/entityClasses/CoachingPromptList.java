package entityClasses;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import entityClasses.CoachingPrompt.LessonField;

/*******
 * <p> Title: CoachingPromptList Class. </p>
 *
 * <p> Description: A collection of coaching prompts, and the place that decides which prompts a
 * student sees for the lesson they are writing.  It also counts the stored prompts that were
 * skipped because they were damaged, so staff can be told about them.</p>
 *
 * <p> Copyright: Sean Anderson © 2026 </p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-07 Initial version (HW3 Task 5 prototype)
 */
public class CoachingPromptList {

	/** What a student sees beside the lesson form when no prompt matches (TP3 S7). */
	public static final String NO_TIPS = "No tips right now - keep going!";

	/** The prompts in this list, in the order they were added. */
	private final List<CoachingPrompt> prompts = new ArrayList<>();

	/** How many damaged stored prompts were skipped while building this list. */
	private int skippedCount = 0;

	/*******
	 * <p> Method: Map&lt;LessonField, String&gt; draft(String title, String description, String category, String module, String experience) </p>
	 *
	 * <p> Description: A lesson draft the way the forms hold it: the raw text of each box.  The
	 * student form and the staff preview both build their draft here, so the two can never
	 * disagree about which box is which field.</p>
	 *
	 * @param title is the title box
	 * @param description is the description box
	 * @param category is the category box
	 * @param module is the module box
	 * @param experience is the experience text, or null if the form has no experience box
	 *
	 * @return the draft
	 */
	public static Map<LessonField, String> draft(String title, String description, String category,
			String module, String experience) {
		Map<LessonField, String> d = new HashMap<>();
		d.put(LessonField.TITLE, title);
		d.put(LessonField.DESCRIPTION, description);
		d.put(LessonField.CATEGORY, category);
		d.put(LessonField.MODULE, module);
		if (experience != null) d.put(LessonField.EXPERIENCE, experience);
		return d;
	}

	/*******
	 * <p> Method: List&lt;String&gt; tipTexts(Map&lt;LessonField, String&gt; draft) </p>
	 *
	 * <p> Description: TP3 S5 and S7.  The lines to show for a draft: the text of each enabled
	 * prompt that matches, or NO_TIPS alone when none does.  A prompt about a field the form has
	 * no box for (the draft has no entry for it) is left out, so the new-lesson form, which has no
	 * experience box, never shows an EXPERIENCE prompt the student cannot act on.</p>
	 *
	 * @param draft is the text of each box on the form
	 *
	 * @return the lines to show, never empty
	 */
	public List<String> tipTexts(Map<LessonField, String> draft) {
		List<String> lines = new ArrayList<>();
		for (CoachingPrompt p : promptsFor(draft).getAll())
			if (draft != null && draft.containsKey(p.getField())) lines.add(p.getText());
		if (lines.isEmpty()) lines.add(NO_TIPS);
		return lines;
	}

	/** Default constructor: an empty list. */
	public CoachingPromptList() {}

	/**
	 * Add a prompt.  Null is refused so the list never holds a null entry.
	 *
	 * @param prompt is the prompt to add
	 */
	public void add(CoachingPrompt prompt) {
		if (prompt == null) throw new IllegalArgumentException("Cannot add a null prompt.");
		prompts.add(prompt);
	}

	/** Count one stored prompt that could not be read because it was damaged. */
	public void addSkipped() { skippedCount++; }

	/**
	 * Returns how many damaged stored prompts were skipped while building this list.
	 * 
	 * @return how many damaged stored prompts were skipped while building this list
	 */
	public int getSkippedCount() { return skippedCount; }

	/**
	 * Find one prompt by id.
	 *
	 * @param id is the prompt's database id
	 * @return the prompt, or null if it is not in this list
	 */
	public CoachingPrompt getById(int id) {
		for (CoachingPrompt p : prompts) if (p.getId() == id) return p;
		return null;
	}

	/**
	 * Checks whether this exact prompt object is in the list.
	 *
	 * @param prompt is the prompt to look for
	 * @return true if this exact prompt object is in the list
	 */
	public boolean contains(CoachingPrompt prompt) { return prompts.contains(prompt); }

	/**
	 * Returns a read-only view of the prompts.
	 * 
	 * @return a read-only view of the prompts
	 */
	public List<CoachingPrompt> getAll() { return Collections.unmodifiableList(prompts); }

	/**
	 * Returns the number of prompts.
	 * 
	 * @return the number of prompts
	 */
	public int size() { return prompts.size(); }

	/**
	 * Returns true if there are no prompts.
	 * 
	 * @return true if there are no prompts
	 */
	public boolean isEmpty() { return prompts.isEmpty(); }

	/*******
	 * <p> Method: CoachingPromptList promptsFor(Map&lt;LessonField, String&gt; draft) </p>
	 *
	 * <p> Description: The prompts a student sees for a lesson being written: every prompt that
	 * is turned on and whose trigger matches the text of its field.  Staff preview uses the same
	 * method with a sample draft, so the preview always shows exactly what a student would see.</p>
	 *
	 * @param draft maps each lesson field to the text currently in its box; null, or a missing
	 * 		field, counts as empty
	 *
	 * @return a new list of the prompts to show, possibly empty, never null
	 */
	public CoachingPromptList promptsFor(Map<LessonField, String> draft) {
		CoachingPromptList shown = new CoachingPromptList();
		for (CoachingPrompt p : prompts) {
			if (!p.isEnabled()) continue;
			String text = draft == null ? null : draft.get(p.getField());
			// Prompts are advice only and must never stop a student from saving a lesson, so a
			// prompt that cannot be checked is left out rather than allowed to throw.
			try {
				if (p.matches(text)) shown.add(p);
			} catch (RuntimeException e) {
				continue;
			}
		}
		return shown;
	}
}
